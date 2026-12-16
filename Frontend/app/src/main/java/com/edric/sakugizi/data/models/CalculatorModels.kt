package com.edric.sakugizi.data.models

data class CalculatorItem(
    val ingredientId: String,
    val ingredientName: String,
    val unit: String,
    val quantity: Double,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val estimatedPrice: Double
)

data class CalculatorResult(
    val name: String,
    val portionScaling: Double,
    val items: List<CalculatorItem>,
    val nutrition: NutritionSummary
)
