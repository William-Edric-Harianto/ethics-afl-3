package com.edric.sakugizi.data.dtos.fridge

data class UpdateFridgeItemRequestDto(
    val quantity: Double? = null,
    val unit: String? = null
)
