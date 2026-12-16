package com.edric.sakugizi.data.dtos.reference

data class RecipeIngredientDto(
    val id: String,
    val quantity: Double,
    val unit: String,
    val ingredientId: String,
    val ingredient: IngredientDto,
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val estimatedPrice: Double = 0.0
)
