package com.edric.sakugizi.services

import com.edric.sakugizi.models.IngredientDto
import com.edric.sakugizi.models.MealSlotDto
import com.edric.sakugizi.models.RecipeDto
import com.edric.sakugizi.models.UnitDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ReferenceService {
    @GET("units")
    suspend fun units(): List<UnitDto>

    @GET("meal-slots")
    suspend fun mealSlots(): List<MealSlotDto>

    @GET("ingredients")
    suspend fun ingredients(@Query("search") search: String? = null): List<IngredientDto>

    @GET("ingredients/{id}")
    suspend fun ingredient(@Path("id") id: String): IngredientDto

    @GET("recipes")
    suspend fun recipes(@Query("search") search: String? = null): List<RecipeDto>

    @GET("recipes/{id}")
    suspend fun recipe(@Path("id") id: String): RecipeDto
}
