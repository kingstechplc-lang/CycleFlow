package com.cycleflow.network.dto

data class PredictionResponse(
    val prediction: PredictionData?,
    val fertility: FertilityData?,
    val pregnancy: PregnancyData?,
    val insights: List<InsightData>
)

data class PredictionData(
    val next_period_date: String,
    val ovulation_date: String,
    val fertile_window_start: String,
    val fertile_window_end: String,
    val current_phase: String,
    val cycle_day: Int,
    val days_until_next_period: Int,
    val confidence: Double
)

data class FertilityData(
    val ovulation_date: String,
    val fertile_window_start: String,
    val fertile_window_end: String,
    val is_fertile_now: Boolean,
    val days_until_ovulation: Int
)

data class PregnancyData(
    val current_week: Int,
    val current_trimester: Int,
    val days_elapsed: Int,
    val days_remaining: Int,
    val due_date: String,
    val progress_percent: Double,
    val start_date: String?
)

data class InsightData(
    val title: String,
    val description: String,
    val type: String,
    val priority: String
)
