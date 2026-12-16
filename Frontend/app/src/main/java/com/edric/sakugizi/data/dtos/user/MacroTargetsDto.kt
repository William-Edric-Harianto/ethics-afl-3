package com.edric.sakugizi.data.dtos.user

data class MacroTargetsDto(
    val goalKcal: Int = 1800,
    val carbsGrams: Int = 225,
    val proteinGrams: Int = 113,
    val fatGrams: Int = 50
)
