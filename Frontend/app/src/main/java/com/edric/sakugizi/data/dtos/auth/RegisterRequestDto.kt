package com.edric.sakugizi.data.dtos.auth

data class RegisterRequestDto(
    val username: String,
    val password: String,
    val birthday: String,
    val sex: String,
    val budget: Long? = null
)
