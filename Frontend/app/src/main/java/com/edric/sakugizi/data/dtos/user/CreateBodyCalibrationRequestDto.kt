package com.edric.sakugizi.data.dtos.user

data class CreateBodyCalibrationRequestDto(
    val height: Double,
    val weight: Double,
    val activityLevel: Double,
    val targetGoal: String,
    val tdeeCalibration: Int? = null,
    val tdeeActual: Double? = null
)
