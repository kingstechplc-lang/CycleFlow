package com.cycleflow.network.dto

data class UserProfileResponse(
    val id: Int,
    val cycle_length: Int,
    val period_length: Int,
    val luteal_phase_length: Int,
    val last_period_date: String?,
    val app_mode: String,
    val pregnancy_due_date: String?,
    val pregnancy_start_date: String?,
    val notification_enabled: Boolean,
    val reminder_time: String,
    val dark_mode: Boolean,
    val name: String,
    val date_of_birth: String?,
    val onboarding_complete: Boolean,
    val last_tool_used: String,
    val pin_enabled: Boolean,
    val sound_enabled: Boolean,
    val created_at: String?,
    val updated_at: String?
)

data class UserProfileRequest(
    val cycle_length: Int? = null,
    val period_length: Int? = null,
    val luteal_phase_length: Int? = null,
    val last_period_date: String? = null,
    val app_mode: String? = null,
    val pregnancy_due_date: String? = null,
    val pregnancy_start_date: String? = null,
    val notification_enabled: Boolean? = null,
    val reminder_time: String? = null,
    val dark_mode: Boolean? = null,
    val name: String? = null,
    val date_of_birth: String? = null,
    val onboarding_complete: Boolean? = null,
    val last_tool_used: String? = null,
    val pin_enabled: Boolean? = null,
    val pin_hash: String? = null,
    val sound_enabled: Boolean? = null
)
