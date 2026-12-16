package com.edric.sakugizi.services

import com.edric.sakugizi.dtos.AuthResponseDto
import com.edric.sakugizi.dtos.CredentialsDto
import com.edric.sakugizi.dtos.RegisterRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("auth/login")
    suspend fun login(@Body credentials: CredentialsDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto
}
