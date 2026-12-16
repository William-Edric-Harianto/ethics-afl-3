package com.edric.sakugizi.data.models

data class FridgeEntry(
    val id: String,
    val userId: String,
    val quantity: Double,
    val unit: String,
    val ingredientId: String,
    val ingredient: Ingredient,
    val estimatedPrice: Double = 0.0
)

data class FridgeList(
    val items: List<FridgeEntry> = emptyList(),
    val totalItems: Int = 0,
    val totalEstimatedValue: Double = 0.0
)

data class FridgeEntryUpdate(
    val quantity: Double? = null,
    val unit: String? = null
)
