package com.edric.sakugizi.data.dtos

data class CredentialsDto(
    val username: String,
    val password: String
)

data class RegisterRequestDto(
    val username: String,
    val password: String,
    val birthday: String,
    val sex: String,
    val budget: Long? = null
)

data class AuthResponseDto(
    val accessToken: String
)

data class ErrorDto(
    val error: String? = null
)
