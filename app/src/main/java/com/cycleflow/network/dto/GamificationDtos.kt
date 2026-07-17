package com.cycleflow.network.dto

data class GamificationResponse(
    val id: Int,
    val total_points: Int,
    val current_streak: Int,
    val longest_streak: Int,
    val last_log_date: String?,
    val level: Int,
    val earned_badges: String,
    val tools_used_count: Int,
    val total_logs_count: Int,
    val cycles_tracked: Int,
    val created_at: String?,
    val updated_at: String?
)

data class BadgesResponse(
    val all_badges: List<BadgeItem>,
    val levels: List<LevelItem>
)

data class BadgeItem(
    val id: String,
    val name: String,
    val description: String,
    val icon: String
)

data class LevelItem(
    val level: Int,
    val title: String,
    val points_required: Int
)

data class CheckBadgesResponse(val badges: List<BadgeItem>)
