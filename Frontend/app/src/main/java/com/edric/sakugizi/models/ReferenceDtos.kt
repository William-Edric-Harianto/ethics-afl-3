package com.edric.sakugizi.models

data class UnitDto(
    val id: String,
    val name: String,
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class MealSlotDto(
    val id: String,
    val name: String,
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class MacroEnergyShareDto(
    val carbsPercent: Int = 0,
    val proteinPercent: Int = 0,
    val fatPercent: Int = 0
)

data class NutritionSummaryDto(
    val calories: Int = 0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val estimatedPrice: Double = 0.0,
    val macroEnergyShare: MacroEnergyShareDto = MacroEnergyShareDto()
)

data class IngredientDto(
    val id: String,
    val name: String,
    val price: Double,
    val protein: Double,
    val calorie: Double,
    val fat: Double,
    val carbs: Double,
    val grams: Double = 0.0,
    val milliliters: Double = 0.0,
    val imagePath: String? = null,
    val createdAt: String = "",
    val updatedAt: String = ""
)

data class IngredientLineRequestDto(
    val ingredientId: String,
    val unitId: String,
    val quantity: Double
)

data class RecipeIngredientDto(
    val id: String,
    val quantity: Double,
    val unitId: String,
    val ingredientId: String,
    val unit: UnitDto,
    val ingredient: IngredientDto,
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val estimatedPrice: Double = 0.0
)

data class RecipeDto(
    val id: String,
    val name: String,
    val imagePath: String? = null,
    val ingredients: List<RecipeIngredientDto> = emptyList(),
    val nutrition: NutritionSummaryDto = NutritionSummaryDto(),
    val createdAt: String = "",
    val updatedAt: String = ""
)
