package com.edric.sakugizi.data.models.fridge

data class FridgeList(
    val items: List<FridgeEntry> = emptyList(),
    val totalItems: Int = 0,
    val totalEstimatedValue: Double = 0.0
)
