package com.cycleflow.data

import com.cycleflow.data.model.*
import com.cycleflow.util.DateUtils

object GamificationManager {

    val allBadges = listOf(
        Badge("first_log", "First Steps", "Log your first period or symptom", "🌱", 0, "log_first"),
        Badge("streak_7", "On Fire", "Maintain a 7-day logging streak", "🔥", 0, "streak_7"),
        Badge("streak_30", "Unstoppable", "Maintain a 30-day logging streak", "⚡", 0, "streak_30"),
        Badge("streak_90", "Legend", "Maintain a 90-day logging streak", "💎", 0, "streak_90"),
        Badge("streak_365", "Cycle Warrior", "One full year of tracking!", "🌟", 0, "streak_365"),
        Badge("symptom_10", "Symptom Tracker", "Log 10+ different symptoms", "🩺", 0, "symptom_10"),
        Badge("mood_30", "Mood Explorer", "Log your mood 30 times", "🎭", 0, "mood_30"),
        Badge("tools_5", "Tool User", "Use 5 different health tools", "🛠️", 0, "tools_5"),
        Badge("tools_20", "Tool Master", "Use 20 different health tools", "🏆", 0, "tools_20"),
        Badge("tools_all", "Completionist", "Try all 42 health tools", "👑", 0, "tools_all"),
        Badge("cycles_3", "Cycle Expert", "Track 3 complete cycles", "📊", 0, "cycles_3"),
        Badge("cycles_6", "Cycle Veteran", "Track 6 complete cycles", "🎯", 0, "cycles_6"),
        Badge("pregnancy", "Bun in the Oven", "Enter pregnancy tracking mode", "🤰", 0, "pregnancy"),
        Badge("fertility", "Fertility Focus", "Track your fertile window", "🌸", 0, "fertility"),
        Badge("logs_100", "Century Club", "Log 100 total entries", "💯", 0, "logs_100"),
        Badge("logs_365", "Year of Data", "Log 365 total entries", "📅", 0, "logs_365"),
        Badge("points_1000", "Point Collector", "Earn 1,000 total points", "⭐", 0, "points_1000"),
        Badge("points_5000", "High Scorer", "Earn 5,000 total points", "🌟", 0, "points_5000"),
        Badge("level_5", "Rising Star", "Reach Level 5", "⭐", 0, "level_5"),
        Badge("level_10", "Health Guru", "Reach Level 10", "🧠", 0, "level_10"),
        Badge("level_25", "Master Tracker", "Reach Level 25", "👑", 0, "level_25"),
        Badge("perfect_week", "Perfect Week", "Log something 7 days in a row", "📆", 0, "perfect_week"),
        Badge("early_bird", "Early Bird", "Log before 8 AM", "☀️", 0, "early_bird"),
        Badge("night_owl", "Night Owl", "Log after 10 PM", "🌙", 0, "night_owl"),
        Badge("weight_log", "Weight Watcher", "Log your weight", "⚖️", 0, "weight_log"),
        Badge("temp_log", "Temperature Tracker", "Log your BBT", "🌡️", 0, "temp_log"),
    )

    val levels = listOf(
        LevelInfo(1, "Beginner", 0, 0xFFF43F5E),
        LevelInfo(2, "Learner", 50, 0xFFE11D48),
        LevelInfo(3, "Observer", 150, 0xFFBE123C),
        LevelInfo(4, "Tracker", 300, 0xFF9F1239),
        LevelInfo(5, "Rising Star", 500, 0xFF881337),
        LevelInfo(6, "Dedicated", 800, 0xFF6B21A8),
        LevelInfo(7, "Committed", 1200, 0xFF7E22CE),
        LevelInfo(8, "Health Seeker", 1700, 0xFF9333EA),
        LevelInfo(9, "Wellness Pro", 2300, 0xFFA855F7),
        LevelInfo(10, "Health Guru", 3000, 0xFFC084FC),
        LevelInfo(11, "Cycle Scholar", 4000, 0xFF2563EB),
        LevelInfo(12, "Body Expert", 5200, 0xFF3B82F6),
        LevelInfo(13, "Wellness Master", 6600, 0xFF60A5FA),
        LevelInfo(14, "Mindful Tracker", 8200, 0xFF93C5FD),
        LevelInfo(15, "Hormone Hero", 10000, 0xFF14B8A6),
        LevelInfo(16, "Cycle Sage", 12500, 0xFF0D9488),
        LevelInfo(17, "Health Champion", 15500, 0xFF0F766E),
        LevelInfo(18, "Vitality Icon", 19000, 0xFF115E59),
        LevelInfo(19, "Wellness Legend", 23000, 0xFF134E4A),
        LevelInfo(20, "Grand Master", 28000, 0xFF022C22),
    )

    private val pointValues = mapOf(
        "period_log" to 10,
        "symptom_log" to 5,
        "mood_log" to 5,
        "daily_log" to 8,
        "tool_use" to 15,
        "streak_bonus" to 20,
        "daily_first_log" to 3,
        "perfect_week_bonus" to 50,
    )

    fun getPointsFor(action: String): Int = pointValues[action] ?: 5

    fun getLevelForPoints(points: Int): LevelInfo {
        return levels.lastOrNull { points >= it.pointsRequired } ?: levels.first()
    }

    fun checkNewBadges(
        currentBadges: Set<String>,
        state: GamificationState,
        todayDate: String,
        hourOfDay: Int
    ): List<Badge> {
        val newBadges = mutableListOf<Badge>()
        val earned = currentBadges

        // Streak badges
        if (state.currentStreak >= 7 && "streak_7" !in earned) newBadges.add(allBadges[1])
        if (state.currentStreak >= 30 && "streak_30" !in earned) newBadges.add(allBadges[2])
        if (state.currentStreak >= 90 && "streak_90" !in earned) newBadges.add(allBadges[3])
        if (state.currentStreak >= 365 && "streak_365" !in earned) newBadges.add(allBadges[4])

        // Tool badges
        if (state.toolsUsedCount >= 5 && "tools_5" !in earned) newBadges.add(allBadges[8])
        if (state.toolsUsedCount >= 20 && "tools_20" !in earned) newBadges.add(allBadges[9])
        if (state.toolsUsedCount >= 42 && "tools_all" !in earned) newBadges.add(allBadges[10])

        // Cycle badges
        if (state.cyclesTracked >= 3 && "cycles_3" !in earned) newBadges.add(allBadges[11])
        if (state.cyclesTracked >= 6 && "cycles_6" !in earned) newBadges.add(allBadges[12])

        // Log count badges
        if (state.totalLogsCount >= 100 && "logs_100" !in earned) newBadges.add(allBadges[14])
        if (state.totalLogsCount >= 365 && "logs_365" !in earned) newBadges.add(allBadges[15])

        // Points badges
        if (state.totalPoints >= 1000 && "points_1000" !in earned) newBadges.add(allBadges[16])
        if (state.totalPoints >= 5000 && "points_5000" !in earned) newBadges.add(allBadges[17])

        // Level badges
        if (state.level >= 5 && "level_5" !in earned) newBadges.add(allBadges[18])
        if (state.level >= 10 && "level_10" !in earned) newBadges.add(allBadges[19])
        if (state.level >= 25 && "level_25" !in earned) newBadges.add(allBadges[20])

        // Time-based
        if (hourOfDay < 8 && "early_bird" !in earned) newBadges.add(allBadges[22])
        if (hourOfDay >= 22 && "night_owl" !in earned) newBadges.add(allBadges[23])

        return newBadges
    }

    fun calculateStreak(
        currentStreak: Int,
        lastLogDate: String,
        todayDate: String
    ): Pair<Int, Int> {
        val daysSinceLastLog = DateUtils.daysBetween(lastLogDate, todayDate)

        return when {
            lastLogDate.isEmpty() -> 1 to 1
            lastLogDate == todayDate -> currentStreak to maxOf(currentStreak, currentStreak)
            daysSinceLastLog == 1 -> (currentStreak + 1) to maxOf(currentStreak + 1, currentStreak)
            else -> 1 to currentStreak
        }
    }

    fun parseBadges(json: String): Set<String> {
        if (json.isBlank()) return emptySet()
        return json.split(",").filter { it.isNotBlank() }.toSet()
    }

    fun serializeBadges(badges: Set<String>): String = badges.joinToString(",")

    fun identifyLogHour(): Int = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
}
