package com.edric.sakugizi.data.models.fridge

import com.edric.sakugizi.data.models.reference.Ingredient

data class FridgeEntry(
    val id: String,
    val userId: String,
    val quantity: Double,
    val unit: String,
    val ingredientId: String,
    val ingredient: Ingredient,
    val estimatedPrice: Double = 0.0
)
