package com.edric.sakugizi.services

import com.edric.sakugizi.data.dtos.mealhistory.CreateCustomMealRequestDto
import com.edric.sakugizi.data.dtos.mealhistory.CreateMealHistoryRequestDto
import com.edric.sakugizi.data.dtos.mealhistory.CustomMealDto
import com.edric.sakugizi.data.dtos.mealhistory.MealHistoryDto
import com.edric.sakugizi.data.dtos.mealhistory.MealHistorySummaryDto
import com.edric.sakugizi.data.dtos.mealhistory.UpdateMealHistoryRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MealService {
    @GET("meal-history")
    suspend fun listHistory(
        @Header("Authorization") authorization: String,
        @Query("date") date: String? = null,
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("mealSlotId") mealSlotId: String? = null
    ): List<MealHistoryDto>

    @GET("meal-history/summary")
    suspend fun summary(
        @Header("Authorization") authorization: String,
        @Query("date") date: String? = null,
        @Query("period") period: String = "daily"
    ): MealHistorySummaryDto

    @GET("meal-history/{id}")
    suspend fun getHistory(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): MealHistoryDto

    @POST("meal-history")
    suspend fun createHistory(
        @Header("Authorization") authorization: String,
        @Body request: CreateMealHistoryRequestDto
    ): MealHistoryDto

    @PATCH("meal-history/{id}")
    suspend fun updateHistory(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body request: UpdateMealHistoryRequestDto
    ): MealHistoryDto

    @DELETE("meal-history/{id}")
    suspend fun deleteHistory(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    )

    @GET("custom-meals")
    suspend fun listCustomMeals(@Header("Authorization") authorization: String): List<CustomMealDto>

    @POST("custom-meals")
    suspend fun createCustomMeal(
        @Header("Authorization") authorization: String,
        @Body request: CreateCustomMealRequestDto
    ): CustomMealDto

    @DELETE("custom-meals/{id}")
    suspend fun deleteCustomMeal(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    )
}
