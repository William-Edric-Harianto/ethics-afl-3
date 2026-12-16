package com.edric.sakugizi.services

import com.edric.sakugizi.data.dtos.mealplan.CreateMealPlanRequestDto
import com.edric.sakugizi.data.dtos.mealplan.EatPlannedMealRequestDto
import com.edric.sakugizi.data.dtos.mealplan.EatPlannedMealResponseDto
import com.edric.sakugizi.data.dtos.mealplan.GenerateMealPlanRequestDto
import com.edric.sakugizi.data.dtos.mealplan.MealPlanDto
import com.edric.sakugizi.data.dtos.mealplan.PlannedMealDto
import com.edric.sakugizi.data.dtos.mealplan.UpdatePlannedMealRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface PlannerService {
    @GET("meal-plans")
    suspend fun listMealPlans(@Header("Authorization") authorization: String): List<MealPlanDto>

    @GET("meal-plans/{id}")
    suspend fun getMealPlan(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    ): MealPlanDto

    @POST("meal-plans")
    suspend fun create(
        @Header("Authorization") authorization: String,
        @Body request: CreateMealPlanRequestDto
    ): MealPlanDto

    @POST("meal-plans/generate")
    suspend fun generate(
        @Header("Authorization") authorization: String,
        @Body request: GenerateMealPlanRequestDto
    ): MealPlanDto

    @DELETE("meal-plans/{id}")
    suspend fun deleteMealPlan(
        @Header("Authorization") authorization: String,
        @Path("id") id: String
    )

    @PATCH("meal-plans/{id}/meals/{plannedMealId}")
    suspend fun updatePlannedMeal(
        @Header("Authorization") authorization: String,
        @Path("id") planId: String,
        @Path("plannedMealId") plannedMealId: String,
        @Body request: UpdatePlannedMealRequestDto
    ): PlannedMealDto

    @POST("meal-plans/{id}/meals/{plannedMealId}/eat")
    suspend fun eatPlannedMeal(
        @Header("Authorization") authorization: String,
        @Path("id") planId: String,
        @Path("plannedMealId") plannedMealId: String,
        @Body request: EatPlannedMealRequestDto = EatPlannedMealRequestDto()
    ): EatPlannedMealResponseDto
}
