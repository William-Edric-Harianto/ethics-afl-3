package com.edric.sakugizi.data.dtos.calculator

import com.edric.sakugizi.data.dtos.reference.IngredientLineRequestDto

data class CalculateCustomRequestDto(
    val name: String? = null,
    val items: List<IngredientLineRequestDto>
)
