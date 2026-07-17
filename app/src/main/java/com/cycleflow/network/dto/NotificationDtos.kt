package com.cycleflow.network.dto

data class NotificationResponse(
    val id: Int,
    val title: String,
    val message: String,
    val type: String,
    val timestamp: Long?,
    val is_read: Boolean,
    val related_id: String,
    val created_at: String?,
    val updated_at: String?
)

data class NotificationListResponse(val data: List<NotificationResponse>)

data class NotificationRequest(
    val title: String,
    val message: String,
    val type: String,
    val timestamp: Long? = null,
    val related_id: String? = ""
)

data class UnreadCountResponse(val count: Int)
