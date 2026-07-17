package com.cycleflow.ai

import com.cycleflow.data.model.*
import com.cycleflow.util.DateUtils
import java.util.*

class CyclePredictor {

    data class PredictionResult(
        val nextPeriodDate: String,
        val ovulationDate: String,
        val fertileWindowStart: String,
        val fertileWindowEnd: String,
        val currentPhase: CyclePhase,
        val cycleDay: Int,
        val daysUntilNextPeriod: Int,
        val confidence: Float
    )

    fun predict(
        lastPeriodDate: String,
        cycleLength: Int,
        periodLength: Int,
        lutealPhaseLength: Int,
        historicalPeriods: List<String>,
        symptoms: Map<String, List<SymptomType>>
    ): PredictionResult? {
        if (lastPeriodDate.isEmpty()) return null

        val adjustedCycleLength = calculateAdjustedCycleLength(cycleLength, historicalPeriods)
        val adjustedLutealPhase = calculateAdjustedLutealPhase(lutealPhaseLength, symptoms)
        val follicularPhase = adjustedCycleLength - adjustedLutealPhase

        val nextPeriod = DateUtils.addDays(lastPeriodDate, adjustedCycleLength)
        val ovulation = DateUtils.addDays(lastPeriodDate, follicularPhase)
        val fertileStart = DateUtils.addDays(ovulation, -5)
        val fertileEnd = DateUtils.addDays(ovulation, 1)

        val cycleDay = DateUtils.daysBetween(lastPeriodDate, DateUtils.today()) + 1
        val daysUntil = DateUtils.daysBetween(DateUtils.today(), nextPeriod)

        val phase = determinePhase(cycleDay, periodLength, follicularPhase, adjustedCycleLength, adjustedLutealPhase)
        val confidence = calculateConfidence(historicalPeriods.size, adjustedCycleLength, cycleLength)

        return PredictionResult(
            nextPeriodDate = nextPeriod,
            ovulationDate = ovulation,
            fertileWindowStart = fertileStart,
            fertileWindowEnd = fertileEnd,
            currentPhase = phase,
            cycleDay = if (cycleDay > 0) cycleDay else 1,
            daysUntilNextPeriod = if (daysUntil >= 0) daysUntil else 0,
            confidence = confidence
        )
    }

    private fun calculateAdjustedCycleLength(baseCycle: Int, historicalPeriods: List<String>): Int {
        if (historicalPeriods.size < 2) return baseCycle

        val sortedDates = historicalPeriods.sorted()
        val gaps = mutableListOf<Int>()
        for (i in 1 until sortedDates.size) {
            val gap = DateUtils.daysBetween(sortedDates[i - 1], sortedDates[i])
            if (gap in 20..45) gaps.add(gap)
        }

        if (gaps.isEmpty()) return baseCycle

        val avgGap = gaps.average().toInt()
        return if (avgGap in 20..45) avgGap else baseCycle
    }

    private fun calculateAdjustedLutealPhase(
        baseLuteal: Int,
        symptoms: Map<String, List<SymptomType>>
    ): Int {
        if (symptoms.isEmpty()) return baseLuteal

        var adjustedLuteal = baseLuteal
        var symptomCount = 0

        for ((_, symptomList) in symptoms) {
            if (symptomList.contains(SymptomType.BLOATING) ||
                symptomList.contains(SymptomType.BREAST_TENDERNESS) ||
                symptomList.contains(SymptomType.CRAVING)
            ) {
                symptomCount++
            }
        }

        val averageSymptomsPerCycle = if (symptoms.size > 0) symptomCount.toFloat() / symptoms.size else 0f

        if (averageSymptomsPerCycle > 3) {
            adjustedLuteal = minOf(adjustedLuteal + 1, 16)
        }

        return adjustedLuteal
    }

    private fun determinePhase(
        cycleDay: Int,
        periodLength: Int,
        follicularPhase: Int,
        totalCycle: Int,
        lutealPhase: Int
    ): CyclePhase {
        if (cycleDay <= 0) return CyclePhase.LUTEAL
        if (cycleDay <= periodLength) return CyclePhase.MENSTRUAL
        if (cycleDay <= follicularPhase) return CyclePhase.FOLLICULAR
        if (cycleDay <= follicularPhase + 1) return CyclePhase.OVULATORY
        if (cycleDay <= totalCycle) return CyclePhase.LUTEAL
        return CyclePhase.LUTEAL
    }

    private fun calculateConfidence(
        historyCount: Int,
        adjustedLength: Int,
        baseLength: Int
    ): Float {
        if (historyCount == 0) return 0.3f
        if (historyCount == 1) return 0.4f

        val baseConfidence = minOf(historyCount.toFloat() / 12, 1f)
        val variationPenalty = if (kotlin.math.abs(adjustedLength - baseLength) > 3) 0.15f else 0f

        return (baseConfidence * 0.9f - variationPenalty).coerceIn(0.1f, 0.98f)
    }

    fun detectIrregularities(cycleLengths: List<Int>): List<HealthInsight> {
        val insights = mutableListOf<HealthInsight>()
        if (cycleLengths.size < 3) return insights

        val avg = cycleLengths.average()
        val variance = cycleLengths.map { kotlin.math.abs(it - avg) }.average()

        if (variance > 5) {
            insights.add(
                HealthInsight(
                    title = "Irregular Cycle Detected",
                    description = "Your cycle length varies significantly. Consider consulting a healthcare provider.",
                    type = InsightType.CYCLE_REGULARITY,
                    priority = InsightPriority.HIGH
                )
            )
        }

        if (cycleLengths.any { it > 35 }) {
            insights.add(
                HealthInsight(
                    title = "Long Cycles",
                    description = "You have cycles longer than 35 days. This may affect fertility predictions.",
                    type = InsightType.CYCLE_REGULARITY,
                    priority = InsightPriority.MEDIUM
                )
            )
        }

        return insights
    }

    fun analyzeSymptoms(
        symptomLogs: Map<String, List<SymptomType>>,
        cyclePhase: CyclePhase
    ): List<HealthInsight> {
        val insights = mutableListOf<HealthInsight>()

        val symptomFrequency = mutableMapOf<SymptomType, Int>()
        symptomLogs.values.flatten().forEach { symptom ->
            symptomFrequency[symptom] = symptomFrequency.getOrDefault(symptom, 0) + 1
        }

        val dominantSymptoms = symptomFrequency.filter { it.value >= symptomLogs.size / 2 }

        for ((symptom, count) in dominantSymptoms) {
            val phaseSpecific = when (symptom) {
                SymptomType.CRAMP -> when (cyclePhase) {
                    CyclePhase.MENSTRUAL -> "Common during menstruation. Rest and heat therapy can help."
                    else -> "Unexpected cramping outside your period. Monitor this pattern."
                }
                SymptomType.HEADACHE -> "Headaches may be hormone-related. Stay hydrated and track triggers."
                SymptomType.BLOATING -> when (cyclePhase) {
                    CyclePhase.LUTEAL -> "Bloating is common in the luteal phase. Try reducing sodium."
                    else -> "Track when bloating occurs to identify patterns."
                }
                SymptomType.FATIGUE -> "Fatigue can be linked to hormonal changes. Ensure adequate rest."
                SymptomType.BREAST_TENDERNESS -> when (cyclePhase) {
                    CyclePhase.LUTEAL, CyclePhase.OVULATORY -> "Common hormonal symptom. Usually subsides after period starts."
                    else -> "Monitor if this persists outside expected phases."
                }
                SymptomType.ACNE -> "Hormonal acne is common. Consistent skincare routine may help."
                SymptomType.INSOMNIA -> "Sleep disturbances can be cycle-related. Try relaxation techniques."
                SymptomType.CRAVING -> when (cyclePhase) {
                    CyclePhase.LUTEAL -> "Luteal phase cravings are normal. Opt for healthy alternatives."
                    else -> "Track cravings to see if they follow a pattern."
                }
                else -> "This symptom appears frequently in your logs. Track its pattern."
            }

            insights.add(
                HealthInsight(
                    title = "${symptom.name} Pattern Detected",
                    description = phaseSpecific,
                    type = InsightType.SYMPTOM_PATTERN,
                    priority = InsightPriority.MEDIUM
                )
            )
        }

        return insights
    }

    fun analyzeMoodTrends(
        moodLogs: Map<String, MoodType>,
        currentPhase: CyclePhase
    ): List<HealthInsight> {
        val insights = mutableListOf<HealthInsight>()

        val phaseMoods = mutableMapOf<CyclePhase, List<MoodType>>()

        if (moodLogs.isEmpty()) return insights

        val sortedEntries = moodLogs.entries.sortedBy { it.key }

        for ((date, mood) in sortedEntries) {
            val day = calculateCycleDay(date, sortedEntries.firstOrNull()?.key ?: return insights)
            val phase = determinePhaseByDay(day, 5, 13, 28, 14)
            phaseMoods[phase] = (phaseMoods[phase] ?: emptyList()) + mood
        }

        for ((phase, moods) in phaseMoods) {
            if (moods.size >= 3) {
                val negativeMoods = setOf(MoodType.SAD, MoodType.ANXIOUS, MoodType.IRRITABLE, MoodType.EMOTIONAL)
                val negativeCount = moods.count { it in negativeMoods }
                val ratio = negativeCount.toFloat() / moods.size

                if (ratio > 0.6f) {
                    insights.add(
                        HealthInsight(
                            title = "Mood Pattern in $phase Phase",
                            description = "You tend to experience more negative moods during this phase. This is common with PMS. Self-care and tracking can help.",
                            type = InsightType.MOOD_TREND,
                            priority = InsightPriority.MEDIUM
                        )
                    )
                }
            }
        }

        return insights
    }

    fun predictFertility(
        lastPeriodDate: String,
        cycleLength: Int,
        lutealPhaseLength: Int,
        age: Int
    ): FertilityPrediction {
        val follicularPhase = cycleLength - lutealPhaseLength
        val ovulation = DateUtils.addDays(lastPeriodDate, follicularPhase)
        val fertileStart = DateUtils.addDays(ovulation, -5)
        val fertileEnd = DateUtils.addDays(ovulation, 1)

        val today = DateUtils.today()
        val inFertileWindow = today >= fertileStart && today <= fertileEnd

        val daysToOvulation = DateUtils.daysBetween(today, fertileStart)
        val daysLeftInWindow = if (inFertileWindow) DateUtils.daysBetween(today, fertileEnd) else 0

        val ageFactor = when {
            age < 30 -> 1.0f
            age < 35 -> 0.9f
            age < 38 -> 0.75f
            age < 40 -> 0.6f
            else -> 0.4f
        }

        val regularityFactor = 0.8f
        val overallChance = (if (inFertileWindow) 0.7f else 0.15f) * ageFactor * regularityFactor

        return FertilityPrediction(
            fertileWindowStart = fertileStart,
            fertileWindowEnd = fertileEnd,
            ovulationDate = ovulation,
            inFertileWindow = inFertileWindow,
            daysUntilFertileWindow = if (daysToOvulation > 0) daysToOvulation else 0,
            daysLeftInWindow = daysLeftInWindow,
            conceptionProbability = overallChance
        )
    }

    fun calculatePregnancyProgress(dueDate: String): PregnancyProgress {
        val today = DateUtils.today()
        val due = DateUtils.parseDate(dueDate) ?: return PregnancyProgress(0, 0, 0, "", "", "", "")

        val conception = DateUtils.addDays(dueDate, -266)
        val gestDays = 280 - DateUtils.daysBetween(today, dueDate)
        val weeks = gestDays / 7
        val days = gestDays % 7
        val trimester = when {
            weeks <= 12 -> 1
            weeks <= 27 -> 2
            else -> 3
        }
        val remainingDays = DateUtils.daysBetween(today, dueDate)

        val babySize = getBabySize(weeks)
        val babyComparison = getBabyComparison(weeks)
        val milestone = getMilestone(weeks)

        return PregnancyProgress(
            currentWeek = weeks.coerceAtLeast(0),
            currentDay = days,
            trimester = trimester,
            babySize = babySize,
            babyComparison = babyComparison,
            milestone = milestone,
            weeksRemaining = remainingDays / 7
        )
    }

    private fun calculateCycleDay(date: String, firstDate: String): Int {
        return DateUtils.daysBetween(firstDate, date) + 1
    }

    private fun determinePhaseByDay(day: Int, periodLen: Int, follicular: Int, total: Int, luteal: Int): CyclePhase {
        if (day <= periodLen) return CyclePhase.MENSTRUAL
        if (day <= follicular) return CyclePhase.FOLLICULAR
        if (day <= follicular + 1) return CyclePhase.OVULATORY
        if (day <= total) return CyclePhase.LUTEAL
        return CyclePhase.LUTEAL
    }

    private fun getBabySize(weeks: Int): String {
        return when {
            weeks <= 4 -> "Poppy seed"
            weeks <= 8 -> "Raspberry"
            weeks <= 12 -> "Plum"
            weeks <= 16 -> "Avocado"
            weeks <= 20 -> "Banana"
            weeks <= 24 -> "Corn"
            weeks <= 28 -> "Eggplant"
            weeks <= 32 -> "Squash"
            weeks <= 36 -> "Pineapple"
            weeks <= 40 -> "Watermelon"
            else -> "Watermelon"
        }
    }

    private fun getBabyComparison(weeks: Int): String {
        return when {
            weeks <= 4 -> "Tiny but growing fast!"
            weeks <= 8 -> "Developing major organs"
            weeks <= 12 -> "Fingers and toes forming"
            weeks <= 16 -> "Growing hair and eyelashes"
            weeks <= 20 -> "You may feel the first kicks"
            weeks <= 24 -> "Responding to sounds"
            weeks <= 28 -> "Eyes opening and closing"
            weeks <= 32 -> "Getting into position"
            weeks <= 36 -> "Fully developed, growing stronger"
            weeks <= 40 -> "Ready to meet the world!"
            else -> "Welcome, little one!"
        }
    }

    private fun getMilestone(weeks: Int): String {
        return when {
            weeks == 0 -> "Conception!"
            weeks == 4 -> "Positive pregnancy test"
            weeks == 8 -> "First heartbeat"
            weeks == 12 -> "End of first trimester"
            weeks == 16 -> "Gender may be visible"
            weeks == 20 -> "Halfway there!"
            weeks == 24 -> "Viability milestone"
            weeks == 28 -> "Third trimester begins"
            weeks == 32 -> "Baby's position matters"
            weeks == 36 -> "Full term approaching"
            weeks == 40 -> "Due date!"
            weeks in 37..42 -> "Baby is full term"
            else -> ""
        }
    }

    data class FertilityPrediction(
        val fertileWindowStart: String,
        val fertileWindowEnd: String,
        val ovulationDate: String,
        val inFertileWindow: Boolean,
        val daysUntilFertileWindow: Int,
        val daysLeftInWindow: Int,
        val conceptionProbability: Float
    )

    data class PregnancyProgress(
        val currentWeek: Int,
        val currentDay: Int,
        val trimester: Int,
        val babySize: String,
        val babyComparison: String,
        val milestone: String,
        val weeksRemaining: Int
    )
}
