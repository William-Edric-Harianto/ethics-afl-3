package com.edric.sakugizi.services

import com.edric.sakugizi.data.dtos.CalculateCustomRequestDto
import com.edric.sakugizi.data.dtos.CalculateRecipeRequestDto
import com.edric.sakugizi.data.dtos.CalculatorResultDto
import retrofit2.http.Body
import retrofit2.http.POST

interface CalculatorService {
    @POST("calculator/recipe")
    suspend fun calculateRecipe(@Body request: CalculateRecipeRequestDto): CalculatorResultDto

    @POST("calculator/custom")
    suspend fun calculateCustom(@Body request: CalculateCustomRequestDto): CalculatorResultDto
}
