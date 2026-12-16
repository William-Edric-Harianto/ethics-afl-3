package com.edric.sakugizi.data.dtos.user

data class UserProfileDto(
    val id: String,
    val username: String,
    val budget: Long = 50000L,
    val birthday: String = "",
    val sex: String = "MALE",
    val age: Int = 0,
    val latestCalibration: BodyCalibrationDto? = null,
    val createdAt: String = "",
    val updatedAt: String = ""
)
