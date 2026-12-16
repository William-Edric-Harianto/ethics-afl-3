package com.edric.sakugizi.data.dtos.user

data class UpdateBodyCalibrationRequestDto(
    val height: Double? = null,
    val weight: Double? = null,
    val activityLevel: Double? = null,
    val targetGoal: String? = null,
    val tdeeCalibration: Int? = null,
    val tdeeActual: Double? = null
)
