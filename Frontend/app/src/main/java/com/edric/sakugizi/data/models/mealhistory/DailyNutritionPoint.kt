package com.edric.sakugizi.data.models.mealhistory

data class DailyNutritionPoint(
    val date: String,
    val calories: Int = 0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val mealCount: Int = 0
)
