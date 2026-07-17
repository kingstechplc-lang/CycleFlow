package com.cycleflow.network.dto

data class SymptomLogResponse(
    val id: Int,
    val date: String,
    val type: String,
    val severity: Int,
    val notes: String,
    val timestamp: Long?,
    val created_at: String?,
    val updated_at: String?
)

data class SymptomLogListResponse(val data: List<SymptomLogResponse>)

data class SymptomLogRequest(
    val date: String,
    val type: String,
    val severity: Int? = 3,
    val notes: String? = "",
    val timestamp: Long? = null
)
