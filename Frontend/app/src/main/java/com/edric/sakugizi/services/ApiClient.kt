package com.edric.sakugizi.services

import com.edric.sakugizi.data.dtos.auth.ErrorDto
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private val sharedGson: Gson = GsonBuilder().create()

fun createRetrofit(baseUrl: String): Retrofit = Retrofit.Builder()
    .baseUrl(baseUrl)
    .addConverterFactory(GsonConverterFactory.create(sharedGson))
    .build()

fun parseApiErrorMessage(errorBody: String?): String? = try {
    if (errorBody.isNullOrBlank()) null
    else sharedGson.fromJson(errorBody, ErrorDto::class.java)?.error
} catch (_: Exception) {
    null
}
