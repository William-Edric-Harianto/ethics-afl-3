package com.edric.sakugizi.services

import com.edric.sakugizi.data.dtos.calculator.CalculateCustomRequestDto
import com.edric.sakugizi.data.dtos.calculator.CalculateRecipeRequestDto
import com.edric.sakugizi.data.dtos.calculator.CalculatorResultDto
import retrofit2.http.Body
import retrofit2.http.POST

interface CalculatorService {
    @POST("calculator/recipe")
    suspend fun calculateRecipe(@Body request: CalculateRecipeRequestDto): CalculatorResultDto

    @POST("calculator/custom")
    suspend fun calculateCustom(@Body request: CalculateCustomRequestDto): CalculatorResultDto
}
