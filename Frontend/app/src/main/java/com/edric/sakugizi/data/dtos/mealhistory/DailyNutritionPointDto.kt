package com.edric.sakugizi.data.dtos.mealhistory

data class DailyNutritionPointDto(
    val date: String,
    val calories: Int = 0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val mealCount: Int = 0
)
