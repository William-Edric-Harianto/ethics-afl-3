package com.edric.sakugizi.data.dtos.fridge

data class AddFridgeItemRequestDto(
    val ingredientId: String,
    val unit: String,
    val quantity: Double
)
