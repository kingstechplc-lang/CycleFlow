package com.cycleflow.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
import java.util.UUID

enum class CyclePhase {
    MENSTRUAL, FOLLICULAR, OVULATORY, LUTEAL
}

enum class SymptomType {
    CRAMP, HEADACHE, BLOATING, FATIGUE, NAUSEA,
    BACK_PAIN, BREAST_TENDERNESS, ACNE, INSOMNIA,
    CRAVING, DIZZINESS, SPOTTING, OTHER
}

enum class MoodType {
    HAPPY, SAD, ANXIOUS, IRRITABLE, CALM,
    ENERGETIC, TIRED, EMOTIONAL, FOCUSED, CONFIDENT
}

enum class FlowLevel {
    NONE, LIGHT, MEDIUM, HEAVY, VERY_HEAVY
}

enum class AppMode {
    TRACKING, PREGNANCY, TRYING_TO_CONCEIVE
}

@Entity(tableName = "period_logs")
data class PeriodLog(
    @PrimaryKey val date: String,
    val flowLevel: FlowLevel = FlowLevel.MEDIUM,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "symptom_logs")
data class SymptomLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val type: SymptomType,
    val severity: Int = 3,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "mood_logs")
data class MoodLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val mood: MoodType,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey val date: String,
    val weight: Float? = null,
    val temperature: Float? = null,
    val sleepHours: Float? = null,
    val notes: String = "",
    val isPregnancyMode: Boolean = false,
    val isPregnancyTestPositive: Boolean = false,
    val pregnancyWeeks: Int? = null,
    val intercourseLogged: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val cycleLength: Int = 28,
    val periodLength: Int = 5,
    val lutealPhaseLength: Int = 14,
    val lastPeriodDate: String = "",
    val appMode: AppMode = AppMode.TRACKING,
    val pregnancyDueDate: String = "",
    val pregnancyStartDate: String = "",
    val notificationEnabled: Boolean = true,
    val reminderTime: String = "09:00",
    val darkMode: Boolean = false,
    val name: String = "",
    val dateOfBirth: String = "",
    val onboardingComplete: Boolean = false,
    val lastToolUsed: String = "",
    val pinEnabled: Boolean = false,
    val pinHash: String = "",
    val soundEnabled: Boolean = true,
    val pinAttempts: Int = 0,
    val pinLockedUntil: Long = 0L,
)

data class CyclePrediction(
    val nextPeriodDate: String,
    val ovulationDate: String,
    val fertileWindowStart: String,
    val fertileWindowEnd: String,
    val currentPhase: CyclePhase,
    val cycleDay: Int,
    val daysUntilNextPeriod: Int,
    val predictionConfidence: Float
)

data class CycleStats(
    val averageCycleLength: Float,
    val averagePeriodLength: Float,
    val shortestCycle: Int,
    val longestCycle: Int,
    val totalCyclesTracked: Int,
    val averageCycleVariation: Float
)

data class HealthInsight(
    val title: String,
    val description: String,
    val type: InsightType,
    val priority: InsightPriority
)

enum class InsightType {
    CYCLE_REGULARITY, SYMPTOM_PATTERN, MOOD_TREND,
    FERTILITY, HEALTH_TIP, PREGNANCY_MILESTONE
}

enum class InsightPriority { LOW, MEDIUM, HIGH }

@Entity(tableName = "gamification")
data class GamificationState(
    @PrimaryKey val id: Int = 1,
    val totalPoints: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastLogDate: String = "",
    val level: Int = 1,
    val earnedBadges: String = "",
    val toolsUsedCount: Int = 0,
    val totalLogsCount: Int = 0,
    val cyclesTracked: Int = 0,
)

@Entity(tableName = "app_notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val relatedId: String = "",
)

enum class NotificationType(val displayName: String) {
    STREAK("Streak"), BADGE("Badge"), LEVEL_UP("Level Up"),
    PREDICTION("Prediction"), REMINDER("Reminder"), TIP("Health Tip"),
    ACHIEVEMENT("Achievement"), SYSTEM("System")
}

data class Badge(
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val pointsRequired: Int = 0,
    val requirement: String = ""
)

data class LevelInfo(
    val level: Int,
    val title: String,
    val pointsRequired: Int,
    val color: Long = 0xFFF43F5E
)
