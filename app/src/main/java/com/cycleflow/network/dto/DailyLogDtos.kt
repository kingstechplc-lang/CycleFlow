package com.cycleflow.network.dto

data class DailyLogResponse(
    val id: Int,
    val date: String,
    val weight: Double?,
    val temperature: Double?,
    val sleep_hours: Double?,
    val notes: String,
    val is_pregnancy_mode: Boolean,
    val is_pregnancy_test_positive: Boolean,
    val pregnancy_weeks: Int?,
    val intercourse_logged: Boolean,
    val timestamp: Long?,
    val created_at: String?,
    val updated_at: String?
)

data class DailyLogListResponse(val data: List<DailyLogResponse>)

data class DailyLogRequest(
    val date: String,
    val weight: Double? = null,
    val temperature: Double? = null,
    val sleep_hours: Double? = null,
    val notes: String? = "",
    val is_pregnancy_mode: Boolean? = false,
    val is_pregnancy_test_positive: Boolean? = false,
    val pregnancy_weeks: Int? = null,
    val intercourse_logged: Boolean? = false,
    val timestamp: Long? = null
)
