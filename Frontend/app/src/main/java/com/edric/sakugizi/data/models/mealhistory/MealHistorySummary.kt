package com.edric.sakugizi.data.models.mealhistory

import com.edric.sakugizi.data.models.user.MacroTargets

data class MealHistorySummary(
    val period: String = "daily",
    val startDate: String = "",
    val endDate: String = "",
    val daysCount: Int = 1,
    val averageCalories: Int = 0,
    val averageProtein: Double = 0.0,
    val averageCarbs: Double = 0.0,
    val averageFat: Double = 0.0,
    val totalCalories: Int = 0,
    val totalProtein: Double = 0.0,
    val totalCarbs: Double = 0.0,
    val totalFat: Double = 0.0,
    val targets: MacroTargets = MacroTargets(),
    val dailyBreakdown: List<DailyNutritionPoint> = emptyList()
)
