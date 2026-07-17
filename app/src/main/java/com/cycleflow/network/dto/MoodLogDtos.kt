package com.cycleflow.network.dto

data class MoodLogResponse(
    val id: Int,
    val date: String,
    val mood: String,
    val note: String,
    val timestamp: Long?,
    val created_at: String?,
    val updated_at: String?
)

data class MoodLogListResponse(val data: List<MoodLogResponse>)

data class MoodLogRequest(
    val date: String,
    val mood: String,
    val note: String? = "",
    val timestamp: Long? = null
)
