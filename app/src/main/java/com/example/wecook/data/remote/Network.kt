package com.example.wecook.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private const val BASE_URL = "https://api.spoonacular.com/"
private const val API_KEY_HEADER = "x-api-key"

/** Unbekannte Felder überliest der Parser, bei null greift der Standardwert des Feldes. */
val SpoonacularJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

/**
 * Baut den API-Zugang. Der Schlüssel reist als Header mit, damit er weder in der URL
 * noch im Log auftaucht.
 */
fun createSpoonacularApi(apiKey: String, logRequests: Boolean): SpoonacularApi {
    val logging = HttpLoggingInterceptor().apply {
        level = if (logRequests) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        redactHeader(API_KEY_HEADER)
    }
    val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().header(API_KEY_HEADER, apiKey).build())
        }
        .addInterceptor(logging)
        .build()

    return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(SpoonacularJson.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(SpoonacularApi::class.java)
}
