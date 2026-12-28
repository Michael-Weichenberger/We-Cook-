package com.example.wecook.data.remote

import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

// Die "1" im Pfad ist der öffentliche Entwicklerzugang von TheMealDB, kein Geheimnis.
private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

/** Unbekannte Felder überliest der Parser, bei null greift der Standardwert des Feldes. */
val MealDbJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

fun createMealDbApi(logRequests: Boolean): MealDbApi {
    val logging = HttpLoggingInterceptor().apply {
        level = if (logRequests) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
    }
    return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(
            OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .callTimeout(25, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build(),
        )
        .addConverterFactory(MealDbJson.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(MealDbApi::class.java)
}
