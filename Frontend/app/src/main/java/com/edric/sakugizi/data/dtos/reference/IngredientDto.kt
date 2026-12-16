package com.edric.sakugizi.data.dtos.reference

data class IngredientDto(
    val id: String,
    val name: String,
    val price: Long,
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
