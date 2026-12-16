package com.edric.sakugizi.data.dtos.calculator

data class CalculatorItemDto(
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
