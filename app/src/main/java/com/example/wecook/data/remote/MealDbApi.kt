package com.example.wecook.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface MealDbApi {

    /** Sucht Gerichte nach Namen. Ein leerer Name liefert eine gemischte Auswahl. */
    @GET("search.php")
    suspend fun search(@Query("s") name: String): MealsResponse

    /** Gerichte einer Kategorie, ohne Zutaten und Anleitung. */
    @GET("filter.php")
    suspend fun byCategory(@Query("c") category: String): MealsResponse

    @GET("lookup.php")
    suspend fun lookup(@Query("i") id: Int): MealsResponse

    @GET("random.php")
    suspend fun random(): MealsResponse

    @GET("categories.php")
    suspend fun categories(): CategoriesResponse
}
