package com.edric.sakugizi.services

import com.edric.sakugizi.data.dtos.fridge.AddFridgeItemRequestDto
import com.edric.sakugizi.data.dtos.fridge.FridgeEntryDto
import com.edric.sakugizi.data.dtos.fridge.FridgeListDto
import com.edric.sakugizi.data.dtos.fridge.SubtractFridgeItemRequestDto
import com.edric.sakugizi.data.dtos.fridge.UpdateFridgeItemRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FridgeService {
    @GET("fridge")
    suspend fun listFridge(
        @Header("Authorization") authorization: String,
        @Query("search") search: String? = null
    ): FridgeListDto

    @GET("fridge/{id}")
    suspend fun getFridgeItem(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): FridgeEntryDto

    @POST("fridge")
    suspend fun add(
        @Header("Authorization") authorization: String,
        @Body request: AddFridgeItemRequestDto
    ): FridgeEntryDto

    @PATCH("fridge/{id}")
    suspend fun update(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body request: UpdateFridgeItemRequestDto
    ): FridgeEntryDto

    @POST("fridge/{id}/subtract")
    suspend fun subtract(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body request: SubtractFridgeItemRequestDto
    ): Response<FridgeEntryDto>

    @DELETE("fridge/{id}")
    suspend fun deleteFridgeItem(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    )

    @DELETE("fridge")
    suspend fun clearAll(@Header("Authorization") authorization: String)
}
