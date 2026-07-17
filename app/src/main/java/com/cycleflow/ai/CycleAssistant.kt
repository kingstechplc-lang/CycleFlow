package com.cycleflow.ai

import com.cycleflow.data.model.*
import com.cycleflow.util.DateUtils
import kotlin.math.abs
import kotlin.random.Random

class CycleAssistant(
    private val predictor: CyclePredictor
) {
    private val markovChains by lazy { buildMarkovChains() }
    private var lastTopic = ""
    private var conversationCount = 0

    private fun buildMarkovChains(): Map<String, MarkovChain> {
        val categories = listOf(
            "period", "ovulation", "fertility", "symptom", "mood", "tip", "general",
            "nutrition", "exercise", "sleep", "stress", "pcos", "endometriosis",
            "pregnancy", "menopause", "contraception"
        )
        val chains = mutableMapOf<String, MarkovChain>()
        val fullText = CycleCorpus.trainingText

        val mainChain = MarkovChain(order = 5)
        mainChain.train(fullText)
        chains["main"] = mainChain

        for (cat in categories) {
            val chain = MarkovChain(order = 4)
            val catText = when (cat) {
                "period" -> extractSentences(fullText, listOf("period", "menstrual", "menstruation", "bleeding", "cramp", "flow", "blood"))
                "ovulation" -> extractSentences(fullText, listOf("ovulat", "egg", "released", "mucus"))
                "fertility" -> extractSentences(fullText, listOf("fertile", "fertility", "conceive", "pregnant", "pregnancy", "sperm"))
                "symptom" -> extractSentences(fullText, listOf("symptom", "cramp", "bloat", "headache", "fatigue", "pain", "nausea", "acne"))
                "mood" -> extractSentences(fullText, listOf("mood", "emotion", "feel", "anxious", "sad", "energy", "irritable", "pmdd"))
                "tip" -> extractSentences(fullText, listOf("tip", "healthy", "exercise", "eat", "sleep", "water", "self care", "stress"))
                "general" -> extractSentences(fullText, listOf("great", "normal", "track", "body", "health", "journey", "power", "understand"))
                "nutrition" -> extractSentences(fullText, listOf("nutrition", "food", "eat", "diet", "vitamin", "mineral", "iron", "magnesium", "calcium"))
                "exercise" -> extractSentences(fullText, listOf("exercise", "yoga", "workout", "stretch", "movement", "cardio", "strength"))
                "sleep" -> extractSentences(fullText, listOf("sleep", "insomnia", "rest", "bed", "fatigue", "tired", "night"))
                "stress" -> extractSentences(fullText, listOf("stress", "cortisol", "relax", "meditat", "breathe", "anxiety", "calm"))
                "pcos" -> extractSentences(fullText, listOf("pcos", "polycystic", "androgen", "insulin", "cyst"))
                "endometriosis" -> extractSentences(fullText, listOf("endometriosis", "endometri", "lesion", "laparoscop"))
                "pregnancy" -> extractSentences(fullText, listOf("pregnant", "pregnancy", "conception", "implant", "hcg", "miscarriage", "postpartum"))
                "menopause" -> extractSentences(fullText, listOf("menopause", "perimenopause", "hot flash", "estrogen", "bone"))
                "contraception" -> extractSentences(fullText, listOf("contracept", "birth control", "iud", "condom", "pill", "hormonal"))
                else -> fullText
            }
            chain.train(catText)
            chains[cat] = chain
        }
        return chains
    }

    private fun extractSentences(text: String, keywords: List<String>): String {
        val sentences = text.split(". ")
        val filtered = sentences.filter { s ->
            keywords.any { s.lowercase().contains(it) }
        }
        return filtered.joinToString(". ")
    }

    fun generateResponse(
        query: String,
        profile: UserProfile?,
        periodLogs: List<PeriodLog>,
        symptomLogs: List<SymptomLog>,
        moodLogs: List<MoodLog>,
        prediction: CyclePredictor.PredictionResult?,
        fertilityPrediction: CyclePredictor.FertilityPrediction?
    ): String {
        conversationCount++
        val q = query.lowercase().trim()

        if (isGreeting(q)) return greet(profile)
        if (isThanks(q)) return generateThanks()
        if (isGoodbye(q)) return generateGoodbye()

        val intent = detectIntent(q)
        lastTopic = intent.name

        return when (intent) {
            Intent.NEXT_PERIOD -> answerNextPeriod(profile, prediction)
            Intent.FERTILE_WINDOW -> answerFertileWindow(profile, fertilityPrediction, prediction)
            Intent.CURRENT_PHASE -> answerCurrentPhase(prediction)
            Intent.CYCLE_LENGTH -> answerCycleLength(profile, periodLogs)
            Intent.LAST_PERIOD -> answerLastPeriod(profile, periodLogs)
            Intent.PREDICT_SYMPTOMS -> answerPredictedSymptoms(prediction, symptomLogs, q)
            Intent.HEALTH_TIP -> answerHealthTip(prediction, profile, periodLogs)
            Intent.DAYS_UNTIL_PERIOD -> answerDaysUntil(prediction)
            Intent.OVULATION -> answerOvulation(prediction, fertilityPrediction)
            Intent.MOOD_INSIGHT -> answerMoodInsight(prediction, moodLogs, q)
            Intent.STATS -> answerStats(profile, periodLogs)
            Intent.LEARN -> answerLearn(q)
            Intent.NUTRITION -> answerNutrition(q)
            Intent.EXERCISE -> answerExercise(prediction)
            Intent.SLEEP -> answerSleep(prediction)
            Intent.STRESS -> answerStress()
            Intent.PCOS -> answerPCOS()
            Intent.ENDOMETRIOSIS -> answerEndometriosis()
            Intent.PREGNANCY -> answerPregnancy()
            Intent.MENOPAUSE -> answerMenopause()
            Intent.CONTRACEPTION -> answerContraception()
            Intent.PERIOD_PAIN -> answerPeriodPain(prediction)
            Intent.LIBIDO -> answerLibido(prediction)
            Intent.UNKNOWN -> answerGeneric(profile, q)
        }
    }

    private fun detectIntent(query: String): Intent {
        val words = query.split(Regex("\\s+")).toSet()

        if (words.any { it in greets }) return Intent.UNKNOWN

        // ===== PERIOD & CYCLE =====
        if (query.contains("next period") || query.contains("when.*period".toRegex()) ||
            (words.contains("period") && words.contains("when")))
            return Intent.NEXT_PERIOD

        if ((words.any { it in setOf("day", "days") } &&
                (query.contains("until") || query.contains("left") || query.contains("due") || query.contains("remaining"))) &&
                (query.contains("period") || query.contains("next")))
            return Intent.DAYS_UNTIL_PERIOD

        if (query.contains("last period") || query.contains("last start") ||
            query.contains("when did.*period".toRegex()) || query.contains("period start"))
            return Intent.LAST_PERIOD

        if (query.contains("cycle length") || query.contains("how long.*cycle".toRegex()) ||
            query.contains("average.*cycle".toRegex()) || query.contains("cycle duration") ||
            query.contains("my cycle") && query.contains("long"))
            return Intent.CYCLE_LENGTH

        // ===== FERTILITY & OVULATION =====
        if (words.any { it in setOf("fertile", "fertility", "pregnant", "conceive", "pregnancy") } ||
            query.contains("fertile window") || query.contains("get pregnant") || query.contains("can i get") ||
            query.contains("trying") || query.contains("ttc") ||
            query.contains("best time") || query.contains("trying to conceive"))
            return Intent.FERTILE_WINDOW

        if (words.any { it in setOf("ovulation", "ovulate", "ovulating", "ovulatory", "ovulated") })
            return Intent.OVULATION

        // ===== PHASE =====
        if ((words.any { it in setOf("phase", "day") } && query.contains("current")) ||
            query.contains("what phase") || query.contains("cycle day") || query.contains("where am i") ||
            query.contains("which phase"))
            return Intent.CURRENT_PHASE

        // ===== SYMPTOMS =====
        if (words.any { it in setOf("symptom", "symptoms", "cramp", "cramps", "bloating", "headache") } ||
            query.contains("predict symptom") || query.contains("what symptom") ||
            query.contains("will i") && query.contains("symptom") ||
            query.contains("common symptom"))
            return Intent.PREDICT_SYMPTOMS

        // ===== PERIOD PAIN =====
        if (words.any { it in setOf("cramp", "cramps", "pain", "hurt", "aching") } &&
            (query.contains("period") || query.contains("menstrual") || query.contains("cycle")) &&
            (query.contains("relieve") || query.contains("stop") || query.contains("help") || query.contains("reduce") || query.contains("manage") || query.contains("ease")))
            return Intent.PERIOD_PAIN

        if (query.contains("period pain") || query.contains("menstrual pain") ||
            query.contains("painful period") || query.contains("dysmenorrhea") ||
            (query.contains("cramp") && (query.contains("bad") || query.contains("severe") || query.contains("terrible") || query.contains("hurt"))))
            return Intent.PERIOD_PAIN

        // ===== MOOD =====
        if (words.any { it in setOf("mood", "moods", "emotion", "emotions", "feel", "feeling", "feelings") } ||
            query.contains("mood pattern") || query.contains("how.*feel".toRegex()) ||
            query.contains("emotional") || query.contains("pms") || query.contains("pmdd"))
            return Intent.MOOD_INSIGHT

        // ===== HEALTH TIPS =====
        if (words.any { it in setOf("tip", "advice", "suggest", "recommend", "help") } ||
            query.contains("health tip") || query.contains("what should") || query.contains("how can i"))
            return Intent.HEALTH_TIP

        // ===== NUTRITION =====
        if (words.any { it in setOf("nutrition", "diet", "food", "foods", "eat", "eating", "meal", "meals") } ||
            query.contains("what to eat") || query.contains("what should i eat") ||
            query.contains("diet for") || query.contains("foods for") ||
            query.contains("nutrition") || query.contains("healthy eating"))
            return Intent.NUTRITION

        // ===== EXERCISE =====
        if (words.any { it in setOf("exercise", "workout", "yoga", "fitness", "gym", "running", "cardio", "swimming") } ||
            query.contains("what exercise") || query.contains("should i exercise") ||
            query.contains("can i work out") || query.contains("exercise during") ||
            query.contains("physical activity"))
            return Intent.EXERCISE

        // ===== SLEEP =====
        if (words.any { it in setOf("sleep", "insomnia", "tired", "fatigue", "rest", "nap") } ||
            query.contains("can.*sleep".toRegex()) || query.contains("sleep.*cycle".toRegex()) ||
            query.contains("difficulty sleeping") || query.contains("cant sleep") ||
            query.contains("trouble sleeping"))
            return Intent.SLEEP

        // ===== STRESS =====
        if (words.any { it in setOf("stress", "stressed", "anxiety", "anxious", "cortisol") } ||
            query.contains("stress.*cycle".toRegex()) || query.contains("stress.*period".toRegex()) ||
            query.contains("reduce stress") || query.contains("manage stress") ||
            query.contains("relaxation") || query.contains("calm"))
            return Intent.STRESS

        // ===== PCOS =====
        if (query.contains("pcos") || query.contains("polycystic") ||
            (words.contains("cyst") && query.contains("ovary")))
            return Intent.PCOS

        // ===== ENDOMETRIOSIS =====
        if (query.contains("endometriosis") || query.contains("endometrioma") ||
            query.contains("endo") && query.contains("pain"))
            return Intent.ENDOMETRIOSIS

        // ===== PREGNANCY =====
        if (query.contains("pregnancy") || query.contains("pregnant")) {
            if (query.contains("prevent") || query.contains("avoid")) return Intent.CONTRACEPTION
            return Intent.PREGNANCY
        }
        if (query.contains("implantation") || query.contains("morning sickness") ||
            query.contains("missed period") && query.contains("pregnant"))
            return Intent.PREGNANCY

        // ===== MENOPAUSE =====
        if (query.contains("menopause") || query.contains("perimenopause") ||
            query.contains("change of life") || query.contains("hot flash") ||
            query.contains("night sweat") && query.contains("age"))
            return Intent.MENOPAUSE

        // ===== CONTRACEPTION =====
        if (words.any { it in setOf("contraception", "contraceptive", "birth control", "iud", "condom") } ||
            query.contains("birth control") || query.contains("get pregnant") && query.contains("prevent") ||
            query.contains("contraception") || query.contains("plan b") ||
            query.contains("emergency contracep") || query.contains("pill") && query.contains("birth") ||
            query.contains("how to prevent") || query.contains("safe sex"))
            return Intent.CONTRACEPTION

        // ===== LIBIDO =====
        if (words.any { it in setOf("libido", "sex", "sexual", "desire", "horny", "arousal") } ||
            query.contains("low libido") || query.contains("sex drive") ||
            query.contains("not in the mood") && query.contains("cycle"))
            return Intent.LIBIDO

        // ===== STATS =====
        if (words.any { it in setOf("stats", "statistics", "summary", "overview", "dashboard", "progress") } ||
            query.contains("how many cycle") || query.contains("tracked total") ||
            query.contains("show me"))
            return Intent.STATS

        // ===== LEARN =====
        if (words.any { it in setOf("what is", "what are", "explain", "tell me about", "define", "mean") } ||
            query.contains("what does") || query.contains("how does") || query.contains("why do") ||
            query.contains("what causes") || query.contains("what happens"))
            return Intent.LEARN

        return Intent.UNKNOWN
    }

    // ===== RESPONSE GENERATORS =====

    private fun greet(profile: UserProfile?): String {
        val name = if (profile?.name.isNullOrBlank()) "" else " ${profile!!.name}"
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val timeGreeting = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }

        val opener = "$timeGreeting$name! "
        val body = markovGenerate("general", "great", 80)
        val closer = " What would you like to know about your cycle today?"

        return opener + body.replaceFirstChar { it.lowercase() } + closer
    }

    private fun generateThanks(): String {
        val phrases = listOf(
            "You're welcome! I'm glad I could help with your cycle questions.",
            "Happy to help! That's what I'm here for.",
            "Anytime! Remember to keep tracking for the most accurate insights.",
            "Glad it was useful! Is there anything else about your cycle you'd like to know?",
            "You bet! I love answering questions about reproductive health.",
            "Of course! Your cycle questions are always welcome here.",
            "My pleasure! Keep those great questions coming.",
            "I'm here for you anytime. What else would you like to explore?"
        )
        return phrases[Random.nextInt(phrases.size)]
    }

    private fun generateGoodbye(): String {
        val phrases = listOf(
            "Take care! Keep tracking and stay in tune with your body.",
            "Goodbye! I'll be here whenever you have cycle questions.",
            "See you next time! Track well and listen to your body.",
            "Bye for now! Remember every cycle phase has purpose.",
            "Talk later! Your body is amazing and tracking helps you understand it better.",
            "Until next time! Stay curious about your amazing body.",
            "Catch you later! Keep listening to what your body is telling you."
        )
        return phrases[Random.nextInt(phrases.size)]
    }

    private fun answerNextPeriod(profile: UserProfile?, prediction: CyclePredictor.PredictionResult?): String {
        if (prediction == null) return startTrackingPrompt("next period date")

        val dateStr = formatDate(prediction.nextPeriodDate)
        val days = prediction.daysUntilNextPeriod
        val confidence = (prediction.confidence * 100).toInt()
        val filler = markovGenerate("period", "next", 60)

        return buildString {
            append("Your next period is expected to start on **$dateStr**.")
            if (days in 1..30) append(" That's in **$days days**.")
            append("\n\n$filler")
            append("\n\nPrediction confidence: **$confidence%**")
            if (confidence < 50) append("\n\nTrack a few more cycles and I'll get even more accurate!")
            if (days <= 3 && days > 0) append("\n\nYou might want to have some supplies ready.")
        }
    }

    private fun answerFertileWindow(
        profile: UserProfile?,
        fertilityPrediction: CyclePredictor.FertilityPrediction?,
        prediction: CyclePredictor.PredictionResult?
    ): String {
        if (profile?.appMode == AppMode.PREGNANCY) {
            return "You're in pregnancy mode! Fertility tracking isn't needed right now. Would you like to hear about pregnancy milestones instead?"
        }
        if (fertilityPrediction == null) return startTrackingPrompt("fertility window")

        val start = formatDate(fertilityPrediction.fertileWindowStart)
        val end = formatDate(fertilityPrediction.fertileWindowEnd)
        val ov = formatDate(fertilityPrediction.ovulationDate)
        val prob = (fertilityPrediction.conceptionProbability * 100).toInt()
        val filler = markovGenerate("fertility", "fertile", 70)

        return buildString {
            append("Your fertile window is **$start** through **$end**.")
            append("\nOvulation is expected around **$ov**.")
            if (fertilityPrediction.inFertileWindow) {
                append("\n\n🔴 **You are in your fertile window!**")
                if (fertilityPrediction.daysLeftInWindow > 0) {
                    append(" ${fertilityPrediction.daysLeftInWindow} days remaining.")
                }
            } else if (fertilityPrediction.daysUntilFertileWindow > 0) {
                append("\n\nYour fertile window opens in **${fertilityPrediction.daysUntilFertileWindow} days**.")
            }
            append("\n\n$filler")
            append("\n\nConception probability this cycle: **$prob%**")
        }
    }

    private fun answerCurrentPhase(prediction: CyclePredictor.PredictionResult?): String {
        if (prediction == null) return startTrackingPrompt("cycle phase")

        val phase = prediction.currentPhase
        val day = prediction.cycleDay
        val filler = markovGenerate(phase.name.lowercase(), phase.name.lowercase(), 80)

        val phaseIntro = when (phase) {
            CyclePhase.MENSTRUAL -> "You're in the **Menstrual Phase** (Cycle Day $day). Your body is shedding the uterine lining."
            CyclePhase.FOLLICULAR -> "You're in the **Follicular Phase** (Cycle Day $day). Your energy is building and estrogen is rising."
            CyclePhase.OVULATORY -> "You're in the **Ovulatory Phase** (Cycle Day $day). This is your most fertile time!"
            CyclePhase.LUTEAL -> "You're in the **Luteal Phase** (Cycle Day $day). Progesterone is rising to prepare for a possible pregnancy."
        }

        return "$phaseIntro\n\n$filler"
    }

    private fun answerCycleLength(profile: UserProfile?, periodLogs: List<PeriodLog>): String {
        if (profile == null) return startTrackingPrompt("cycle length")

        val sorted = periodLogs.map { it.date }.sorted()
        val gaps = mutableListOf<Int>()
        for (i in 1 until sorted.size) {
            val gap = DateUtils.daysBetween(sorted[i - 1], sorted[i])
            if (gap in 20..45) gaps.add(gap)
        }

        return buildString {
            append("Your typical cycle length is **${profile.cycleLength} days**.")
            if (gaps.isNotEmpty()) {
                val avg = gaps.average().toInt()
                append("\n\nBased on **${gaps.size} tracked cycles**, the actual average is **$avg days**.")
                if (abs(avg - profile.cycleLength) > 2) {
                    append("\n\nYour settings differ from the tracked average. Want to update them?")
                }
            }
            if (gaps.size < 3) {
                append("\n\n${markovGenerate("tip", "track", 50)}")
            }
        }
    }

    private fun answerLastPeriod(profile: UserProfile?, periodLogs: List<PeriodLog>): String {
        val sorted = periodLogs.map { it.date }.sorted()
        if (sorted.isEmpty()) return startTrackingPrompt("last period")

        val lastDate = sorted.last()
        val daysSince = DateUtils.daysBetween(lastDate, DateUtils.today())
        val filler = markovGenerate("period", "period", 60)

        return buildString {
            append("Your last period started on **${formatDate(lastDate)}**, which was **$daysSince days ago**.")
            if (profile != null && daysSince > profile.cycleLength + 7) {
                append("\n\n⚠️ Your period is later than expected based on your typical ${
                    profile.cycleLength
                } day cycle.")
            }
            append("\n\n$filler")
        }
    }

    private fun answerPredictedSymptoms(
        prediction: CyclePredictor.PredictionResult?,
        symptomLogs: List<SymptomLog>,
        query: String
    ): String {
        if (prediction == null) return startTrackingPrompt("symptoms")

        val phase = prediction.currentPhase
        val phaseCommon = when (phase) {
            CyclePhase.MENSTRUAL -> listOf("cramping", "fatigue", "back pain", "headaches")
            CyclePhase.FOLLICULAR -> listOf("increased energy", "clearer skin", "mood improvement")
            CyclePhase.OVULATORY -> listOf("mild bloating", "increased libido", "possible spotting")
            CyclePhase.LUTEAL -> listOf("bloating", "breast tenderness", "mood changes", "cravings", "fatigue")
        }

        val frequent = symptomLogs.groupBy { it.type.name.lowercase() }
            .mapValues { it.value.size }
            .entries.sortedByDescending { it.value }.take(3)

        val filler = markovGenerate("symptom", phase.name.lowercase(), 65)

        return buildString {
            append("During the **${phase.name} phase**, common symptoms are: ${phaseCommon.joinToString(", ")}.")

            if (frequent.isNotEmpty()) {
                append("\n\nYour most logged symptoms: ${frequent.joinToString(", ") { (s, c) -> "$s ($c times)" }}.")
            }

            if (query.contains("will i") || query.contains("can i")) {
                append("\n\n$filler")
            } else {
                append("\n\n$filler")
            }
        }
    }

    private fun answerHealthTip(
        prediction: CyclePredictor.PredictionResult?,
        profile: UserProfile?,
        periodLogs: List<PeriodLog>
    ): String {
        val allTips = listOf(
            "Stay hydrated to reduce bloating and headaches throughout your cycle.",
            "Light exercise like walking or yoga can boost your mood and ease cramps.",
            "Eating iron-rich foods like spinach, beans, and lean red meat helps during your period.",
            "Getting 7 to 9 hours of sleep helps regulate hormones and mood.",
            "Reducing salt before your period can minimize bloating and water retention.",
            "Omega-3 fatty acids found in fish and flaxseeds may reduce period pain.",
            "Deep breathing and meditation can help manage stress and balance hormones.",
            "Warm baths and heat packs are natural remedies for period cramps.",
            "Tracking your cycle helps you predict symptoms and plan ahead.",
            "A balanced diet with plenty of fruits and vegetables supports hormonal health.",
            "Magnesium-rich foods like dark chocolate and almonds can help reduce cramps.",
            "Limiting caffeine and alcohol can ease PMS symptoms like anxiety and breast tenderness.",
            "Pelvic floor exercises support reproductive organ health and bladder control.",
            "Taking time for yourself and resting when needed is essential self care.",
            "Consistent sleep and wake times help regulate your entire hormonal system."
        )

        val base = if (profile != null && periodLogs.isNotEmpty()) {
            val phaseSpecific = when (prediction?.currentPhase) {
                CyclePhase.MENSTRUAL -> allTips.filter { it.contains("cramp") || it.contains("iron") || it.contains("heat") || it.contains("rest") }
                CyclePhase.FOLLICULAR -> allTips.filter { it.contains("exercise") || it.contains("energy") }
                CyclePhase.OVULATORY -> allTips.filter { it.contains("communicat") || it.contains("confid") }
                CyclePhase.LUTEAL -> allTips.filter { it.contains("salt") || it.contains("bloat") || it.contains("omega") || it.contains("mood") || it.contains("sleep") }
                else -> allTips
            }.ifEmpty { allTips }

            phaseSpecific.random()
        } else {
            allTips.random()
        }

        val filler = markovGenerate("tip", "healthy", 50)

        return "$base\n\n$filler"
    }

    private fun answerDaysUntil(prediction: CyclePredictor.PredictionResult?): String {
        if (prediction == null) return startTrackingPrompt("next period")
        val days = prediction.daysUntilNextPeriod
        val date = formatDate(prediction.nextPeriodDate)
        val filler = markovGenerate("period", "days", 50)

        return when {
            days == 0 -> "Your period is due **today**! $filler"
            days == 1 -> "Your period is expected **tomorrow** ($date). $filler"
            days <= 7 -> "Your period is in **$days days** (around $date). $filler"
            else -> "Your next period is in **$days days**, expected around $date. $filler"
        }
    }

    private fun answerOvulation(
        prediction: CyclePredictor.PredictionResult?,
        fertilityPrediction: CyclePredictor.FertilityPrediction?
    ): String {
        if (prediction == null) return startTrackingPrompt("ovulation")

        val ovDate = prediction.ovulationDate
        val daysTo = DateUtils.daysBetween(DateUtils.today(), ovDate)
        val filler = markovGenerate("ovulation", "ovulat", 60)

        return buildString {
            append("Ovulation is predicted around **${formatDate(ovDate)}**.")
            when {
                daysTo == 0 -> append(" That's **today**!")
                daysTo in 1..5 -> append(" Coming up in **$daysTo days**!")
                daysTo < 0 -> append(" This cycle's ovulation has passed.")
                else -> append(" That's in **$daysTo days**.")
            }
            if (fertilityPrediction?.inFertileWindow == true) {
                append("\n\nYou are currently in your fertile window!")
            }
            append("\n\n$filler")
        }
    }

    private fun answerMoodInsight(
        prediction: CyclePredictor.PredictionResult?,
        moodLogs: List<MoodLog>,
        query: String
    ): String {
        if (moodLogs.isEmpty()) {
            return "You haven't logged any moods yet. Start tracking to discover patterns! " +
                    markovGenerate("mood", "mood", 60)
        }

        val recent = moodLogs.sortedByDescending { it.timestamp }.take(5)
        val phase = prediction?.currentPhase

        val moodSummary = recent.joinToString("\n") { m ->
            "• ${m.mood.name} on ${formatDate(m.date)}" + if (m.note.isNotBlank()) ": ${m.note}" else ""
        }

        val filler = markovGenerate("mood", "mood", 70)

        return buildString {
            append("Here are your recent moods:\n$moodSummary")

            if (phase != null) {
                val phaseNote = when (phase) {
                    CyclePhase.MENSTRUAL -> "during your period many people feel more introspective or tired"
                    CyclePhase.FOLLICULAR -> "energy and optimism typically rise in this phase"
                    CyclePhase.OVULATORY -> "confidence and sociability often peak around ovulation"
                    CyclePhase.LUTEAL -> "mood changes are common in the luteal phase"
                }
                append("\n\n$phaseNote.")
            }
            append("\n\n$filler")
        }
    }

    private fun answerStats(profile: UserProfile?, periodLogs: List<PeriodLog>): String {
        val sorted = periodLogs.map { it.date }.sorted()
        val total = sorted.size

        return buildString {
            append("📊 **Your Cycle Stats**\n\n")
            append("Periods tracked: **$total**\n")
            if (profile != null) {
                append("• Average cycle: **${profile.cycleLength} days**\n")
                append("• Period length: **${profile.periodLength} days**\n")
                append("• Mode: **${profile.appMode.name}**\n")
            }
            if (sorted.isNotEmpty()) {
                val months = DateUtils.daysBetween(sorted.first(), DateUtils.today()) / 30
                append("• Tracking for: **$months months**\n")
                append("• Last period: **${formatDate(sorted.last())}**")
            }
            append("\n\n${markovGenerate("general", "track", 60)}")
        }
    }

    private fun answerLearn(query: String): String {
        val topic = when {
            query.contains("period") || query.contains("menstrual") -> "period"
            query.contains("ovulat") || query.contains("egg") -> "ovulation"
            query.contains("fertile") || query.contains("fertility") || query.contains("conceive") -> "fertility"
            query.contains("symptom") || query.contains("cramp") || query.contains("pms") -> "symptom"
            query.contains("mood") || query.contains("emotion") || query.contains("pmdd") -> "mood"
            query.contains("phase") -> "period"
            query.contains("nutrition") || query.contains("diet") || query.contains("food") || query.contains("eat") -> "nutrition"
            query.contains("exercise") || query.contains("yoga") || query.contains("workout") -> "exercise"
            query.contains("sleep") || query.contains("insomnia") || query.contains("tired") -> "sleep"
            query.contains("stress") || query.contains("anxiety") || query.contains("cortisol") -> "stress"
            query.contains("pcos") || query.contains("polycystic") -> "pcos"
            query.contains("endometriosis") -> "endometriosis"
            query.contains("pregnancy") || query.contains("pregnant") || query.contains("conception") -> "pregnancy"
            query.contains("menopause") || query.contains("perimenopause") -> "menopause"
            query.contains("contracept") || query.contains("birth control") || query.contains("iud") || query.contains("condom") -> "contraception"
            else -> "general"
        }

        val seed = when (topic) {
            "period" -> "menstrual"
            "ovulation" -> "ovulation"
            "fertility" -> "fertility"
            "symptom" -> "symptom"
            "mood" -> "hormonal"
            "nutrition" -> "nutrition"
            "exercise" -> "exercise"
            "sleep" -> "sleep"
            "stress" -> "stress"
            "pcos" -> "pcos"
            "endometriosis" -> "endometriosis"
            "pregnancy" -> "pregnant"
            "menopause" -> "menopause"
            "contraception" -> "contracept"
            else -> "cycle"
        }

        val generated = markovGenerate(topic, seed, 100)
        val intro = when (topic) {
            "period" -> "Great question! The menstrual cycle is fascinating. Here's what you should know:"
            "ovulation" -> "Ovulation is a key part of your cycle. Here's how it works:"
            "fertility" -> "Fertility is all about understanding your body's signals. Here's the overview:"
            "symptom" -> "Cycle symptoms vary from person to person. Here's what's typical:"
            "mood" -> "Your mood naturally shifts with your hormones throughout your cycle:"
            "nutrition" -> "What you eat has a big impact on your cycle health. Here's the scoop:"
            "exercise" -> "Movement and your cycle go hand in hand. Here's what to know:"
            "sleep" -> "Sleep and your cycle are deeply connected. Here's how:"
            "stress" -> "Stress affects your cycle in many ways. Here's the connection:"
            "pcos" -> "PCOS is a common hormonal condition. Here's what you should know:"
            "endometriosis" -> "Endometriosis is a condition that affects many people. Here's an overview:"
            "pregnancy" -> "Pregnancy is an incredible journey. Here's what to expect:"
            "menopause" -> "Menopause is a natural transition. Here's what happens:"
            "contraception" -> "There are many birth control options available. Here's an overview:"
            else -> "Here's what I can share about that:"
        }

        return "$intro\n\n$generated"
    }

    private fun answerNutrition(query: String): String {
        val phaseKeywords = listOf("period", "menstrual", "luteal", "ovulat", "follicular")
        val phase = phaseKeywords.firstOrNull { query.contains(it) }

        val intro = if (phase != null) {
            "Nutrition during your ${phase} phase matters a lot. "
        } else {
            "Nutrition plays a huge role in cycle health. "
        }

        val seed = when {
            query.contains("iron") || query.contains("anemia") -> "iron"
            query.contains("magnesium") || query.contains("cramp") -> "magnesium"
            query.contains("omega") || query.contains("fish") -> "omega"
            query.contains("calcium") || query.contains("dairy") -> "calcium"
            query.contains("vitamin b") || query.contains("b6") -> "B6"
            query.contains("sugar") || query.contains("sweet") || query.contains("craving") -> "cravings"
            else -> "nutrition"
        }

        val body = markovGenerate("nutrition", seed, 100)
        return "$intro$body"
    }

    private fun answerExercise(prediction: CyclePredictor.PredictionResult?): String {
        val phase = prediction?.currentPhase ?: return markovGenerate("exercise", "exercise", 100)
        val phaseName = phase.name.lowercase()

        val intro = when (phase) {
            CyclePhase.MENSTRUAL -> "During your menstrual phase, gentle movement like walking, stretching, or light yoga can help ease cramps and boost your mood. "
            CyclePhase.FOLLICULAR -> "Your energy is rising in the follicular phase. This is a great time for cardio, strength training, and higher intensity workouts. "
            CyclePhase.OVULATORY -> "You're at your peak energy during ovulation. HIIT, running, and heavy lifting feel great right now. "
            CyclePhase.LUTEAL -> "In the luteal phase, moderate exercise like pilates, hiking, and lighter strength training is ideal. Listen to your body. "
        }

        val body = markovGenerate("exercise", phaseName, 80)
        return "$intro$body"
    }

    private fun answerSleep(prediction: CyclePredictor.PredictionResult?): String {
        val phase = prediction?.currentPhase
        val phaseNote = when (phase) {
            CyclePhase.MENSTRUAL -> "Many people feel extra tired during their period and need more rest. "
            CyclePhase.LUTEAL -> "Sleep can be harder in the luteal phase due to temperature changes and discomfort. "
            else -> ""
        }

        val body = markovGenerate("sleep", if (phase != null) phase.name.lowercase() else "sleep", 100)
        return "$phaseNote$body"
    }

    private fun answerStress(): String {
        val body = markovGenerate("stress", "stress", 120)
        return buildString {
            append("Stress can really impact your cycle. ")
            append(body)
        }
    }

    private fun answerPCOS(): String {
        val body = markovGenerate("pcos", "pcos", 120)
        return buildString {
            append("PCOS is a common condition that affects how your ovaries work. ")
            append(body)
        }
    }

    private fun answerEndometriosis(): String {
        val body = markovGenerate("endometriosis", "endometriosis", 120)
        return buildString {
            append("Endometriosis is a condition where tissue similar to the uterine lining grows outside the uterus. ")
            append(body)
        }
    }

    private fun answerPregnancy(): String {
        val body = markovGenerate("pregnancy", "pregnant", 120)
        return buildString {
            append("Pregnancy is an amazing journey! ")
            append(body)
        }
    }

    private fun answerMenopause(): String {
        val body = markovGenerate("menopause", "menopause", 120)
        return buildString {
            append("Menopause is a natural transition that every body goes through differently. ")
            append(body)
        }
    }

    private fun answerContraception(): String {
        val body = markovGenerate("contraception", "contracept", 120)
        return buildString {
            append("There are many birth control options and the right one depends on your needs. ")
            append(body)
        }
    }

    private fun answerPeriodPain(prediction: CyclePredictor.PredictionResult?): String {
        val phase = prediction?.currentPhase
        val intro = when {
            phase == CyclePhase.MENSTRUAL -> "Period cramps are caused by your uterus contracting to shed its lining. Here are some tips: "
            else -> "Period pain can be really tough. Here are some ways to find relief: "
        }

        val tips = listOf(
            "Applying a heating pad or warm compress to your lower abdomen can soothe cramps.",
            "Over the counter pain relievers like ibuprofen can reduce both pain and inflammation.",
            "Gentle stretching and yoga poses like child's pose can ease pelvic tension.",
            "Taking a warm bath with epsom salts helps relax your muscles.",
            "Light exercise releases endorphins which are natural pain relievers.",
            "Massaging your lower belly in circular motions can improve blood flow and reduce pain.",
            "Staying hydrated helps reduce cramp severity.",
            "Avoiding caffeine and salty foods may help reduce pain and bloating."
        )

        val tip = tips.random()
        val filler = markovGenerate("symptom", "cramp", 60)

        return "$intro$tip\n\n$filler"
    }

    private fun answerLibido(prediction: CyclePredictor.PredictionResult?): String {
        val phase = prediction?.currentPhase
        val phaseNote = when (phase) {
            CyclePhase.OVULATORY -> "Your libido naturally peaks around ovulation — this is your body's way of encouraging conception! "
            CyclePhase.FOLLICULAR -> "As estrogen rises in your follicular phase, you may notice your desire increasing. "
            CyclePhase.LUTEAL -> "Libido often dips in the luteal phase due to rising progesterone. This is completely normal. "
            CyclePhase.MENSTRUAL -> "Some people feel less interested in sex during their period while others feel more. Both are normal. "
            else -> ""
        }

        val body = markovGenerate("general", "body", 80)
        return "$phaseNote$body"
    }

    private fun answerGeneric(profile: UserProfile?, query: String): String {
        if (query.contains("how are you") || query.contains("how are u")) {
            val responses = listOf(
                "I'm doing great! Thanks for asking. How are you feeling today?",
                "I'm running smoothly! More importantly, how are you doing?",
                "Doing well! I'm here and ready to help with your cycle questions.",
                "I'm fantastic! Always happy to chat about reproductive health."
            )
            return responses[Random.nextInt(responses.size)]
        }

        if (query.contains("your name") || query.contains("who are you")) {
            return "I'm your Cycle Assistant, an on-device AI that helps you understand your cycle. " +
                    "I'm running right here on your device, so your data stays private. " +
                    "Ask me about your cycle, fertility, symptoms, or anything else!"
        }

        if (query.contains("where are you") || query.contains("how do you work")) {
            return "I live right inside your phone! I'm an on-device AI, which means everything stays private. " +
                    "I use a smart language model trained on cycle health information to answer your questions. " +
                    "No data leaves your device when you talk to me."
        }

        if (query.contains("fun fact") || query.contains("interesting") || query.contains("did you know")) {
            val facts = listOf(
                "Did you know that your menstrual cycle is sometimes called your 'fifth vital sign' because it reflects your overall health?",
                "Here's a fascinating fact: sperm can live inside your body for up to five days, but an egg only survives 12 to 24 hours after ovulation!",
                "Interesting: your sense of smell may be more sensitive around ovulation!",
                "Fun fact: the menstrual cycle is not just about reproduction — it affects your metabolism, immune system, and even your brain function.",
                "Did you know that the average person has about 450 periods in their lifetime?",
                "Here's something cool: your basal body temperature rises about 0.5 to 1 degree Fahrenheit after ovulation.",
                "Interesting fact: the word 'period' comes from the Greek word 'periodos' meaning 'cycle' or 'going around'."
            )
            return facts[Random.nextInt(facts.size)]
        }

        if (query.contains("help") || query == "menu" || query == "commands" || query == "what can you do") {
            return buildString {
                append("I can help with lots of things! Try asking:\n\n")
                append("🌸 Period: \"When is my next period?\", \"How long until my period?\"\n")
                append("🌸 Fertility: \"Am I fertile?\", \"When do I ovulate?\"\n")
                append("🌸 Cycle: \"What phase am I in?\", \"Show my stats\"\n")
                append("🌸 Symptoms: \"What symptoms might I have?\", \"Help with cramps\"\n")
                append("🌸 Mood: \"How do I feel this cycle?\", \"Mood insights\"\n")
                append("🌸 Health: \"Give me a tip\", \"What should I eat?\"\n")
                append("🌸 Lifestyle: \"What exercise is best?\", \"Sleep tips\"\n")
                append("🌸 Conditions: \"Tell me about PCOS\", \"What is endometriosis?\"\n")
                append("🌸 Life stages: \"Tell me about pregnancy\", \"What is menopause?\"\n")
                append("🌸 General: \"What does ovulation mean?\", \"Fun fact\"")
            }
        }

        val seed = when {
            query.contains("cycle") || query.contains("period") -> "cycle"
            query.contains("body") || query.contains("health") -> "health"
            query.contains("track") -> "track"
            query.contains("normal") || query.contains("okay") || query.contains("fine") -> "normal"
            query.contains("amazing") || query.contains("incredible") || query.contains("wonderful") -> "amazing"
            else -> null
        }

        val response = if (seed != null && markovChains["general"]?.isTrained() == true) {
            markovGenerate("general", seed, 100)
        } else {
            "I'm not sure I understand. Try asking \"help\" to see what I can do!"
        }

        return response
    }

    // ===== HELPERS =====

    private fun markovGenerate(category: String, seed: String, maxLen: Int): String {
        val chain = markovChains[category] ?: markovChains["main"] ?: return ""
        if (!chain.isTrained()) return ""

        val raw = chain.generate(seed, maxLen, temperature = 0.6f)
        if (raw.length < 15) {
            val mainChain = markovChains["main"] ?: return raw
            return mainChain.generate(seed, maxLen, temperature = 0.5f)
        }

        val clean = raw
            .replace(Regex("\\s+"), " ")
            .trim()
            .replaceFirstChar { it.uppercase() }

        return if (clean.endsWith(",") || clean.endsWith("-")) {
            clean.dropLast(1).trimEnd() + "."
        } else if (!clean.endsWith(".") && !clean.endsWith("!") && !clean.endsWith("?")) {
            "$clean."
        } else clean
    }

    private fun startTrackingPrompt(topic: String): String {
        val prompts = listOf(
            "I need more cycle data to predict your $topic. Start logging your period in the Track tab!",
            "Not enough data yet for $topic. Log a few periods and I'll have you covered!",
            "For insights on $topic, I need at least one logged period. Head to Track to get started."
        )
        return prompts[Random.nextInt(prompts.size)]
    }

    private fun formatDate(date: String): String {
        return try {
            val parts = date.split("-")
            if (parts.size == 3) {
                val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                val month = parts[1].toIntOrNull()?.let { months.getOrNull(it - 1) } ?: parts[1]
                "${parts[2].toInt()} $month ${parts[0]}"
            } else date
        } catch (_: Exception) { date }
    }

    private fun isGreeting(q: String): Boolean = greets.any { q.startsWith(it) || q.contains(it) }
    private fun isThanks(q: String): Boolean = thanks.any { q.contains(it) }
    private fun isGoodbye(q: String): Boolean = goodbyes.any { q.contains(it) }

    companion object {
        private val greets = setOf(
            "hi", "hello", "hey", "good morning", "good afternoon", "good evening",
            "sup", "yo", "howdy", "greetings", "whatsup", "what's up", "howdy",
            "hey there", "hi there", "hellooo"
        )
        private val thanks = setOf(
            "thanks", "thank you", "thx", "appreciate", "helpful", "got it",
            "thankyou", "ty", "thanks a lot", "thanks so much", "much appreciated",
            "that helps", "that helped", "perfect", "awesome", "great thanks"
        )
        private val goodbyes = setOf(
            "bye", "goodbye", "see you", "talk later", "cya", "farewell",
            "see ya", "later", "catch you", "gotta go", "bye bye", "peace",
            "until next time", "talk soon"
        )
    }

    private enum class Intent {
        NEXT_PERIOD, FERTILE_WINDOW, CURRENT_PHASE, CYCLE_LENGTH,
        LAST_PERIOD, PREDICT_SYMPTOMS, HEALTH_TIP, DAYS_UNTIL_PERIOD,
        OVULATION, MOOD_INSIGHT, STATS, LEARN, UNKNOWN,
        NUTRITION, EXERCISE, SLEEP, STRESS, PCOS, ENDOMETRIOSIS,
        PREGNANCY, MENOPAUSE, CONTRACEPTION, PERIOD_PAIN, LIBIDO
    }
}
