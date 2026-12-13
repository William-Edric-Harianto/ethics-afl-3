package com.edric.sakugizi.models

data class FridgeEntryDto(
    val id: String,
    val fridgeItemId: String,
    val userId: String,
    val quantity: Double,
    val unitId: String,
    val ingredientId: String,
    val unit: UnitDto,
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
    val unitId: String,
    val quantity: Double
)

data class UpdateFridgeItemRequestDto(
    val quantity: Double? = null,
    val unitId: String? = null
)

data class SubtractFridgeItemRequestDto(
    val amount: Double
)
