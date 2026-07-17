package com.cycleflow.network.dto

data class DashboardResponse(
    val profile: UserProfileResponse?,
    val gamification: GamificationResponse?,
    val unread_notifications: Int
)
