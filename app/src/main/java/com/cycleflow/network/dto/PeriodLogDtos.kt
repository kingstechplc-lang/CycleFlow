package com.cycleflow.network.dto

data class PeriodLogResponse(
    val id: Int,
    val date: String,
    val flow_level: String,
    val notes: String,
    val timestamp: Long?,
    val created_at: String?,
    val updated_at: String?
)

data class PeriodLogListResponse(val data: List<PeriodLogResponse>)

data class PeriodLogRequest(
    val date: String,
    val flow_level: String,
    val notes: String? = "",
    val timestamp: Long? = null
)
