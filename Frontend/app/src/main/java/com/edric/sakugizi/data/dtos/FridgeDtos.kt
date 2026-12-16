package com.edric.sakugizi.data.dtos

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

data class FridgeListDto(
    val items: List<FridgeEntryDto> = emptyList(),
    val totalItems: Int = 0,
    val totalEstimatedValue: Double = 0.0
)

data class AddFridgeItemRequestDto(
    val ingredientId: String,
    val unit: String,
    val quantity: Double
)

data class UpdateFridgeItemRequestDto(
    val quantity: Double? = null,
    val unit: String? = null
)

data class SubtractFridgeItemRequestDto(
    val amount: Double
)
