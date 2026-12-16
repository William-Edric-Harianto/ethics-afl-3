package com.edric.sakugizi.data.models.reference

data class NutritionSummary(
    val calories: Int = 0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val estimatedPrice: Double = 0.0,
    val macroEnergyShare: MacroEnergyShare = MacroEnergyShare()
)
