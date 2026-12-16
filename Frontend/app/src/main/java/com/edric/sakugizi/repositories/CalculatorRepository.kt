package com.edric.sakugizi.repositories

import com.edric.sakugizi.dtos.CalculateCustomRequestDto
import com.edric.sakugizi.dtos.CalculateRecipeRequestDto
import com.edric.sakugizi.models.CalculatorResult
import com.edric.sakugizi.models.IngredientLine
import com.edric.sakugizi.services.CalculatorService

class CalculatorRepository(private val api: CalculatorService) {
    suspend fun calculateRecipe(
        recipeId: String,
        portionScaling: Double? = null,
        targetQuantity: Double? = null
    ): CalculatorResult = api.calculateRecipe(
        CalculateRecipeRequestDto(
            recipeId = recipeId,
            portionScaling = portionScaling,
            targetQuantity = targetQuantity
        )
    ).toModel()

    suspend fun calculateCustom(
        name: String? = null,
        items: List<IngredientLine>
    ): CalculatorResult = api.calculateCustom(
        CalculateCustomRequestDto(
            name = name?.trim()?.ifEmpty { null },
            items = items.map { it.toDto() }
        )
    ).toModel()
}
