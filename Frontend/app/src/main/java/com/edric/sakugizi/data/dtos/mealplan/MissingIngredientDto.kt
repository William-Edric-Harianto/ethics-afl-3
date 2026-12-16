package com.edric.sakugizi.data.dtos.mealplan

data class MissingIngredientDto(
    val ingredientId: String,
    val ingredientName: String,
    val unit: String,
    val requiredQuantity: Double,
    val availableQuantity: Double,
    val missingQuantity: Double
)
