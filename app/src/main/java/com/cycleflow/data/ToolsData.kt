package com.cycleflow.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.cycleflow.ui.theme.*

enum class ToolCategory(val displayName: String) {
    CYCLE("Cycle & Period"),
    PREGNANCY("Pregnancy"),
    CALCULATORS("Health Calculators"),
    WELLNESS("Wellness"),
    SYMPTOMS("Symptom Checkers"),
    EDUCATION("Education & Guides")
}

enum class ToolType {
    CALCULATOR, TIMER, COUNTER, CHECKLIST, QUIZ, INFO, GUIDE, JOURNAL
}

data class HealthTool(
    val id: Int,
    val name: String,
    val description: String,
    val icon: ImageVector,
    val category: ToolCategory,
    val type: ToolType,
    val color: Color,
    val isPro: Boolean = false
)

object ToolsData {
    val allTools = listOf(
        // ===== CYCLE TOOLS =====
        HealthTool(1, "Period Predictor",
            "Predict your next 3 periods with AI accuracy",
            Icons.Filled.CalendarMonth, ToolCategory.CYCLE, ToolType.CALCULATOR, Rose500),
        HealthTool(2, "Ovulation Calculator",
            "Find your exact ovulation date",
            Icons.Filled.Eco, ToolCategory.CYCLE, ToolType.CALCULATOR, Purple500),
        HealthTool(3, "Fertility Window",
            "Calculate your most fertile days",
            Icons.Filled.Favorite, ToolCategory.CYCLE, ToolType.CALCULATOR, Pink400),
        HealthTool(4, "Cycle Length Analyzer",
            "Analyze your cycle patterns & regularity",
            Icons.Filled.Analytics, ToolCategory.CYCLE, ToolType.CALCULATOR, Blue400),
        HealthTool(5, "PMS Relief Guide",
            "Natural remedies for PMS symptoms",
            Icons.Filled.Spa, ToolCategory.CYCLE, ToolType.GUIDE, Rose400),
        HealthTool(6, "Period Pain Relief",
            "Exercises & tips for cramp relief",
            Icons.Filled.Healing, ToolCategory.CYCLE, ToolType.GUIDE, Rose600),
        HealthTool(7, "Irregular Cycle Check",
            "Assess your cycle regularity score",
            Icons.Filled.Assignment, ToolCategory.CYCLE, ToolType.QUIZ, Orange400),
        HealthTool(8, "Cycle Health Quiz",
            "Test your menstrual health knowledge",
            Icons.Filled.Quiz, ToolCategory.CYCLE, ToolType.QUIZ, Pink500),

        // ===== PREGNANCY TOOLS =====
        HealthTool(9, "Due Date Calculator",
            "Calculate your due date from conception or LMP",
            Icons.Filled.CalendarToday, ToolCategory.PREGNANCY, ToolType.CALCULATOR, Pink500),
        HealthTool(10, "Conception Date Calculator",
            "Find when conception likely occurred",
            Icons.Filled.Schedule, ToolCategory.PREGNANCY, ToolType.CALCULATOR, Purple400),
        HealthTool(11, "Pregnancy Week Guide",
            "Week-by-week baby development guide",
            Icons.Filled.MenuBook, ToolCategory.PREGNANCY, ToolType.GUIDE, Pink400),
        HealthTool(12, "Baby Size Comparison",
            "Compare baby size to fruits & veggies",
            Icons.Filled.Straighten, ToolCategory.PREGNANCY, ToolType.INFO, Green400),
        HealthTool(13, "Contraction Timer",
            "Time your contractions during labor",
            Icons.Filled.Timer, ToolCategory.PREGNANCY, ToolType.TIMER, Orange400),
        HealthTool(14, "Kick Counter",
            "Track fetal movement counts",
            Icons.Filled.DirectionsWalk, ToolCategory.PREGNANCY, ToolType.COUNTER, Blue400),
        HealthTool(15, "Weight Gain Tracker",
            "Track pregnancy weight gain against guidelines",
            Icons.Filled.MonitorWeight, ToolCategory.PREGNANCY, ToolType.CALCULATOR, Teal500),
        HealthTool(16, "Gestational Age",
            "Calculate current gestational age",
            Icons.Filled.DateRange, ToolCategory.PREGNANCY, ToolType.CALCULATOR, Purple600),

        // ===== HEALTH CALCULATORS =====
        HealthTool(17, "BMI Calculator",
            "Calculate your Body Mass Index",
            Icons.Filled.Calculate, ToolCategory.CALCULATORS, ToolType.CALCULATOR, Blue500),
        HealthTool(18, "BMR Calculator",
            "Calculate your Basal Metabolic Rate",
            Icons.Filled.LocalFireDepartment, ToolCategory.CALCULATORS, ToolType.CALCULATOR, Orange500),
        HealthTool(19, "Daily Calorie Needs",
            "Calculate your daily calorie requirements",
            Icons.Filled.Restaurant, ToolCategory.CALCULATORS, ToolType.CALCULATOR, Green500),
        HealthTool(20, "Water Intake Calculator",
            "Calculate your optimal daily water intake",
            Icons.Filled.WaterDrop, ToolCategory.CALCULATORS, ToolType.CALCULATOR, Blue400),
        HealthTool(21, "Sleep Needs Calculator",
            "Find your optimal sleep duration",
            Icons.Filled.Bedtime, ToolCategory.CALCULATORS, ToolType.CALCULATOR, Purple400),
        HealthTool(22, "Iron Intake Guide",
            "Daily iron requirements by age & condition",
            Icons.Filled.Bloodtype, ToolCategory.CALCULATORS, ToolType.CALCULATOR, Rose400),
        HealthTool(23, "Macro Nutrient Calculator",
            "Calculate your protein, carbs & fat needs",
            Icons.Filled.PieChart, ToolCategory.CALCULATORS, ToolType.CALCULATOR, Teal500),

        // ===== WELLNESS TOOLS =====
        HealthTool(24, "Stress Level Checker",
            "Assess your current stress level",
            Icons.Filled.Psychology, ToolCategory.WELLNESS, ToolType.QUIZ, Blue500),
        HealthTool(25, "Mood Journal",
            "Daily mood reflection with guided prompts",
            Icons.Filled.MenuBook, ToolCategory.WELLNESS, ToolType.JOURNAL, Pink400),
        HealthTool(26, "Yoga Pose Guide",
            "Yoga poses recommended for each cycle phase",
            Icons.Filled.SelfImprovement, ToolCategory.WELLNESS, ToolType.GUIDE, Purple400),
        HealthTool(27, "Exercise Guide",
            "Exercise recommendations by cycle phase",
            Icons.Filled.FitnessCenter, ToolCategory.WELLNESS, ToolType.GUIDE, Green500),
        HealthTool(28, "Meditation Timer",
            "Guided meditation with timer",
            Icons.Filled.SelfImprovement, ToolCategory.WELLNESS, ToolType.TIMER, Indigo500),
        HealthTool(29, "Daily Affirmations",
            "Positive affirmations for hormonal balance",
            Icons.Filled.AutoAwesome, ToolCategory.WELLNESS, ToolType.INFO, Pink500),
        HealthTool(30, "Self-Care Checklist",
            "Daily self-care tasks for well-being",
            Icons.Filled.CheckCircle, ToolCategory.WELLNESS, ToolType.CHECKLIST, Teal400),

        // ===== SYMPTOM CHECKERS =====
        HealthTool(31, "PCOS Symptom Checker",
            "Assess potential PCOS symptoms",
            Icons.Filled.MedicalServices, ToolCategory.SYMPTOMS, ToolType.QUIZ, Blue500),
        HealthTool(32, "Endometriosis Checker",
            "Check for endometriosis symptoms",
            Icons.Filled.LocalHospital, ToolCategory.SYMPTOMS, ToolType.QUIZ, Rose500),
        HealthTool(33, "Menopause Symptom Checker",
            "Assess perimenopause & menopause symptoms",
            Icons.Filled.Thermostat, ToolCategory.SYMPTOMS, ToolType.QUIZ, Orange400),
        HealthTool(34, "PMS Symptom Tracker",
            "Track and rate your PMS symptoms",
            Icons.Filled.Assignment, ToolCategory.SYMPTOMS, ToolType.CHECKLIST, Purple400),
        HealthTool(35, "Cervical Mucus Guide",
            "Learn about cervical mucus patterns",
            Icons.Filled.Biotech, ToolCategory.SYMPTOMS, ToolType.INFO, Green400),

        // ===== EDUCATION & GUIDES =====
        HealthTool(36, "Cycle Phase Guide",
            "Complete guide to all 4 cycle phases",
            Icons.Filled.Info, ToolCategory.EDUCATION, ToolType.GUIDE, Rose500),
        HealthTool(37, "Fertility Awareness",
            "Learn Fertility Awareness Methods (FAM)",
            Icons.Filled.School, ToolCategory.EDUCATION, ToolType.GUIDE, Purple500),
        HealthTool(38, "Contraception Guide",
            "Compare birth control options",
            Icons.Filled.Shield, ToolCategory.EDUCATION, ToolType.GUIDE, Blue500),
        HealthTool(39, "Supplement Guide",
            "Vitamins & supplements for each phase",
            Icons.Filled.Medication, ToolCategory.EDUCATION, ToolType.GUIDE, Green500),
        HealthTool(40, "Nutrition by Phase",
            "Foods to eat in each cycle phase",
            Icons.Filled.FoodBank, ToolCategory.EDUCATION, ToolType.GUIDE, Orange400),
        HealthTool(41, "Sleep & Hormones",
            "How sleep affects your hormonal health",
            Icons.Filled.NightsStay, ToolCategory.EDUCATION, ToolType.GUIDE, Indigo500),
        HealthTool(42, "Exercise in Pregnancy",
            "Safe exercise guidelines during pregnancy",
            Icons.Filled.PregnantWoman, ToolCategory.EDUCATION, ToolType.GUIDE, Pink400),
    )

    val categories = ToolCategory.entries.map { cat ->
        cat to allTools.filter { it.category == cat }
    }.toMap()

    fun getToolsByCategory(category: ToolCategory): List<HealthTool> =
        categories[category] ?: emptyList()

    val categoryIcons = mapOf(
        ToolCategory.CYCLE to Icons.Filled.CalendarMonth,
        ToolCategory.PREGNANCY to Icons.Filled.Favorite,
        ToolCategory.CALCULATORS to Icons.Filled.Calculate,
        ToolCategory.WELLNESS to Icons.Filled.SelfImprovement,
        ToolCategory.SYMPTOMS to Icons.Filled.MedicalServices,
        ToolCategory.EDUCATION to Icons.Filled.School,
    )
}

val Indigo500 = Color(0xFF6366F1)
val Indigo400 = Color(0xFF818CF8)
