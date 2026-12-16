package com.edric.sakugizi.data.dtos.fridge

data class FridgeListDto(
    val items: List<FridgeEntryDto> = emptyList(),
    val totalItems: Int = 0,
    val totalEstimatedValue: Double = 0.0
)
