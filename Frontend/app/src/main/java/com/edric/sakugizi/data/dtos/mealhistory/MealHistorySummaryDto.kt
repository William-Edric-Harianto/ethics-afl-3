package com.edric.sakugizi.data.dtos.mealhistory

import com.edric.sakugizi.data.dtos.user.MacroTargetsDto

data class MealHistorySummaryDto(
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
    val targets: MacroTargetsDto = MacroTargetsDto(),
    val dailyBreakdown: List<DailyNutritionPointDto> = emptyList()
)
