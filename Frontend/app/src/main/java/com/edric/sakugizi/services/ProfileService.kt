package com.edric.sakugizi.services

import com.edric.sakugizi.data.dtos.user.BodyCalibrationDto
import com.edric.sakugizi.data.dtos.user.CreateBodyCalibrationRequestDto
import com.edric.sakugizi.data.dtos.user.UpdateBodyCalibrationRequestDto
import com.edric.sakugizi.data.dtos.user.UpdateUserRequestDto
import com.edric.sakugizi.data.dtos.user.UserProfileDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ProfileService {
    @GET("users/me")
    suspend fun me(@Header("Authorization") authorization: String): UserProfileDto

    @PATCH("users/me")
    suspend fun updateMe(
        @Header("Authorization") authorization: String,
        @Body request: UpdateUserRequestDto
    ): UserProfileDto

    @GET("body-calibrations")
    suspend fun bodyCalibrations(@Header("Authorization") authorization: String): List<BodyCalibrationDto>

    @GET("body-calibrations/latest")
    suspend fun latestBodyCalibration(@Header("Authorization") authorization: String): BodyCalibrationDto

    @POST("body-calibrations")
    suspend fun createBodyCalibration(
        @Header("Authorization") authorization: String,
        @Body request: CreateBodyCalibrationRequestDto
    ): BodyCalibrationDto

    @PATCH("body-calibrations/{id}")
    suspend fun updateBodyCalibration(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body request: UpdateBodyCalibrationRequestDto
    ): BodyCalibrationDto

    @DELETE("body-calibrations/{id}")
    suspend fun deleteBodyCalibration(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    )

    @DELETE("body-calibrations")
    suspend fun clearBodyCalibrations(@Header("Authorization") authorization: String)
}
