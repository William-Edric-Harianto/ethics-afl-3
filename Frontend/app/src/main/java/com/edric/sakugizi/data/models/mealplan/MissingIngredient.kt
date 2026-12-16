package com.edric.sakugizi.data.models.mealplan

data class MissingIngredient(
    val ingredientId: String,
    val ingredientName: String,
    val unit: String,
    val requiredQuantity: Double,
    val availableQuantity: Double,
    val missingQuantity: Double
)
