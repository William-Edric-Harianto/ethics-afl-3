package com.edric.sakugizi.services

import com.edric.sakugizi.data.dtos.AuthResponseDto
import com.edric.sakugizi.data.dtos.CredentialsDto
import com.edric.sakugizi.data.dtos.RegisterRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("auth/login")
    suspend fun login(@Body credentials: CredentialsDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto
}
