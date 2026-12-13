package com.edric.sakugizi.repositories

import com.edric.sakugizi.models.CalculateCustomRequestDto
import com.edric.sakugizi.models.CalculateRecipeRequestDto
import com.edric.sakugizi.models.IngredientLineRequestDto
import com.edric.sakugizi.services.CalculatorService

class CalculatorRepository(private val api: CalculatorService) {
    suspend fun calculateRecipe(
        recipeId: String,
        portionScaling: Double? = null,
        targetQuantity: Double? = null
    ) = api.calculateRecipe(
        CalculateRecipeRequestDto(
            recipeId = recipeId,
            portionScaling = portionScaling,
            targetQuantity = targetQuantity
        )
    )

    suspend fun calculateCustom(
        name: String? = null,
        items: List<IngredientLineRequestDto>
    ) = api.calculateCustom(
        CalculateCustomRequestDto(
            name = name?.trim()?.ifEmpty { null },
            items = items
        )
    )
}
