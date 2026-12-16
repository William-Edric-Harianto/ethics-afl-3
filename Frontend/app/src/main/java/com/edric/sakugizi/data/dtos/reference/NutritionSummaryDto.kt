package com.edric.sakugizi.data.dtos.reference

data class NutritionSummaryDto(
    val calories: Int = 0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val estimatedPrice: Double = 0.0,
    val macroEnergyShare: MacroEnergyShareDto = MacroEnergyShareDto()
)
