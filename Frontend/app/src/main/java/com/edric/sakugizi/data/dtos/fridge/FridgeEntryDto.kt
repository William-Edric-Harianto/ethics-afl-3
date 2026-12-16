package com.edric.sakugizi.data.dtos.fridge

import com.edric.sakugizi.data.dtos.reference.IngredientDto

data class FridgeEntryDto(
    val id: String,
    val userId: String,
    val quantity: Double,
    val unit: String,
    val ingredientId: String,
    val ingredient: IngredientDto,
    val estimatedPrice: Double = 0.0,
    val createdAt: String = "",
    val updatedAt: String = ""
)
