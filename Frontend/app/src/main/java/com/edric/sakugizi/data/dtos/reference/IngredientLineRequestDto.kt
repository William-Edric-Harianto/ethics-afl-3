package com.edric.sakugizi.data.dtos.reference

data class IngredientLineRequestDto(
    val ingredientId: String,
    val unit: String,
    val quantity: Double
)
