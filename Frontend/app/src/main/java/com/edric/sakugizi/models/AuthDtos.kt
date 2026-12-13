package com.edric.sakugizi.models

data class CredentialsDto(
    val username: String,
    val password: String
)

data class RegisterRequestDto(
    val username: String,
    val password: String,
    val budget: Double? = null
)

data class AuthResponseDto(
    val accessToken: String
)

data class ErrorDto(
    val error: String? = null
)
