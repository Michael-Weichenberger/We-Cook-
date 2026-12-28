package com.example.wecook.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Die Endpunkte von Spoonacular, die WeCook nutzt. Parameter mit null lässt Retrofit weg. */
interface SpoonacularApi {

    @GET("recipes/complexSearch")
    suspend fun searchRecipes(
        @Query("query") query: String?,
        @Query("cuisine") cuisine: String?,
        @Query("diet") diet: String?,
        @Query("maxReadyTime") maxReadyTime: Int?,
        @Query("sort") sort: String?,
        @Query("number") number: Int,
        @Query("addRecipeInformation") addRecipeInformation: Boolean,
    ): SearchResponseDto

    @GET("recipes/{id}/information")
    suspend fun recipeInformation(
        @Path("id") id: Int,
        @Query("includeNutrition") includeNutrition: Boolean,
    ): RecipeInformationDto

    @GET("food/jokes/random")
    suspend fun randomJoke(): JokeDto
}
