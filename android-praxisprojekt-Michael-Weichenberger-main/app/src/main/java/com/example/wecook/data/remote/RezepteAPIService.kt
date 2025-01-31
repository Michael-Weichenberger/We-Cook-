package com.example.wecook.data.remote






import android.util.Log
import com.example.wecook.BuildConfig
import com.example.wecook.data.model.RandomFoodJokeResponse
import com.example.wecook.data.model.RecipeInstructionsAndIngredients
import com.example.wecook.data.model.RecipeSearchResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query



// Basis-URL der Spoonacular API
private const val BASE_URL = "https://api.spoonacular.com/"


private const val groupNumber = 1
private const val ApiKey = BuildConfig.apiKey

// Interceptor zum Loggen von HTTP-Anfragen und -Antworten
val loggingInterceptor = HttpLoggingInterceptor().apply {
    level = HttpLoggingInterceptor.Level.BODY
}

// Konfiguration des HTTP-Clients
val client = OkHttpClient.Builder()
    .addInterceptor { chain ->
        val originalRequest = chain.request()
        val originalUrl = originalRequest.url

        // Hinzufügen von Api Key als Query Parameter
        val newUrl = originalUrl.newBuilder()
            .addQueryParameter("apiKey", ApiKey)
            .build()

        // Neue Anfrage mit geänderter URL
        val newRequest = originalRequest.newBuilder()
            .url(newUrl)
            .build()
        chain.proceed(newRequest) // Weiterleiten der Anfrage

    }
    .addInterceptor(loggingInterceptor) // Logging-Interceptor hinzufügen
    .build()

// Konfiguration von Moshi (JSON-Bibliothek)
val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()

// Konfiguration von Retrofit (API-Bibliothek)
val retrofit = Retrofit.Builder()
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .baseUrl(BASE_URL)
    .client(client)
    .build()


// Schnittstelle für die Spoonacular API

interface SpoonacularApiService {


    @GET("recipes/complexSearch")
    suspend fun searchRecipes(
        @Query("query") query: String,
        @Query("maxFat") maxFat: Int,
        @Query("number") number: Int,
        @Query("dishTypes") dishTypes: List<String>?,
        @Query("cuisines") cuisines: List<String>?,
    ): RecipeSearchResponse {
        try {
            // Vor dem API-Aufruf
            val response = retrofit.create(SpoonacularApiService::class.java)
                .searchRecipes(query, maxFat, number, dishTypes, cuisines)
            return response
        } catch (e: Exception) {
            // Fehlerbehandlung hier
            Log.e("API Error", "Fehler beim API-Aufruf: ${e.message}")
            throw e

        }
    }

    @GET("recipes/{id}/information")
    suspend fun fetchRecipeInstructionsAndIngredients(@Path("id") recipeId: String): RecipeInstructionsAndIngredients

    @GET("food/jokes/random")
    suspend fun fetchRandomFoodJoke(): RandomFoodJokeResponse

}

    // Objekt zum Zugriff auf den API-Service
    object SpoonacularApi {
        val apiService: SpoonacularApiService by lazy {
            retrofit.create(SpoonacularApiService::class.java)
        }
    }