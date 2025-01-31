package com.example.wecook.data

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.wecook.data.local.FavoriteRecipe
import com.example.wecook.data.local.RecipeDao
import com.example.wecook.data.model.RandomFoodJokeResponse
import com.example.wecook.data.model.Recipe
import com.example.wecook.data.model.RecipeInstructionsAndIngredients
import com.example.wecook.data.remote.SpoonacularApi

class Repository(private val recipeDao: RecipeDao) {  // Repository für Datenzugriff

    // LiveData für Rezepte (Beobachtung durch UI)
    private val _recipes = MutableLiveData<List<Recipe>>()
    val recipes: LiveData<List<Recipe>> = _recipes
    val favoriteRecipe: LiveData<List<FavoriteRecipe>> = recipeDao.getAllRecipes()

    // Suche nach Rezepten
    suspend fun searchRecipes(
        query: String,
        maxFat: Int,
        number: Int,
        dishTypes: List<String>?,
        cuisineTypes: List<String>?
    ): List<Recipe> {
        return SpoonacularApi.apiService.searchRecipes(query, maxFat, number, dishTypes, cuisineTypes).results
    }

    // Abrufen von Rezeptdetails (Anleitung & Zutaten)
    suspend fun fetchRecipeDetails(recipeId: String): RecipeInstructionsAndIngredients {
        return SpoonacularApi.apiService.fetchRecipeInstructionsAndIngredients(recipeId)
    }

    // Abrufen eines zufälligen Essenswitzes (mit Fehlerbehandlung)
    suspend fun fetchRandomFoodJoke(): RandomFoodJokeResponse? {
        return try {
            SpoonacularApi.apiService.fetchRandomFoodJoke()
        } catch (e: Exception) {
            Log.e("Repository Error", "Fehler beim Abrufen des Essenswitzes: ${e.message}")
            null // Rückgabe null bei Fehler
        }
    }

    // Alle Lieblingsrezepte aus der Datenbank abrufen
    fun getAllRecipes(): LiveData<List<FavoriteRecipe>> {
        return recipeDao.getAllRecipes()
    }
}