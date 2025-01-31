package com.example.wecook

import android.app.Application
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.wecook.data.Repository
import com.example.wecook.data.local.FavoriteRecipe
import com.example.wecook.data.local.RecipeDao
import com.example.wecook.data.local.getDatabase
import com.example.wecook.data.model.Recipe
import com.example.wecook.data.model.RecipeInstructionsAndIngredients
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MainViewModel(application: Application) : AndroidViewModel(application) {
    // Repository-Instanz für den Datenzugriff
    private val repository: Repository = Repository(getDatabase(application).dao)
    // DAO für den direkten Datenbankzugriff
    val recipeDao: RecipeDao = getDatabase(application).dao

    // LiveData zur Überwachung der ausgewählten Rezept-ID
    private val _selectedRecipeId = MutableLiveData<String>()

    // LiveData zur Speicherung der geladenen Rezeptdetails
    private val _recipeDetails = MutableLiveData<RecipeInstructionsAndIngredients>()
    val recipeDetails: LiveData<RecipeInstructionsAndIngredients> = _recipeDetails

    // LiveData für die Liste der geladenen Rezepte
    private val _recipes = MutableLiveData<List<Recipe>>()
    val recipes: LiveData<List<Recipe>> = _recipes

    // LiveData für den zufälligen Essenswitz (FoodJoke)
    private val _randomFoodJoke = MutableLiveData<String>()
    val randomFoodJoke: LiveData<String> = _randomFoodJoke

    // LiveData für die Liste der Lieblingsrezepte (aus dem Repository)
    val favoriteRecipes: LiveData<List<FavoriteRecipe>> = repository.favoriteRecipe

    // Funktion zum Laden von Rezepten
    fun loadRecipes(query: String, maxFat: Int, number: Int, dishTypes: List<String>, cuisines: List<String>) {
        viewModelScope.launch {
            try {
                _recipes.value = repository.searchRecipes(query, maxFat, number, dishTypes, cuisines)
            } catch (e: Exception) {
                Log.e("MainViewModel", "Fehler beim Laden der Rezepte: ${e.message}", e) // Fehlerdetails loggen
                _recipes.value = emptyList() // Leere Liste anzeigen, um UI-Probleme zu vermeiden
                // Optionale Fehlermeldung im UI
                withContext(Dispatchers.Main) {
                    Toast.makeText(getApplication(), "Fehler beim Laden der Rezepte. Bitte überprüfe deine Internetverbindung.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Funktion zum Laden von Rezeptdetails für eine gegebene Rezept-ID
    fun loadRecipeDetails(recipeId: String) {
        _selectedRecipeId.value = recipeId  // Setzen der aktuellen Rezept-ID
        viewModelScope.launch {
            try {
                _recipeDetails.value = repository.fetchRecipeDetails(recipeId)
            } catch (e: Exception) {
                Log.e("MainViewModel", "Fehler beim Laden der Rezeptdetails: ${e.message}", e) // Fehlerdetails loggen
                _recipeDetails.value = null // Details auf null setzen, um UI-Probleme zu vermeiden
                // Optionale Fehlermeldung im UI (z.B. mit Snackbar oder Toast)
                withContext(Dispatchers.Main) {
                    Toast.makeText(getApplication(), "Fehler beim Laden der Rezeptdetails. Bitte versuche es erneut.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Funktion zum Abrufen eines zufälligen Essenswitzes vom Repository
    fun fetchRandomFoodJoke() {
        viewModelScope.launch {
            val jokeResponse = repository.fetchRandomFoodJoke()
            _randomFoodJoke.postValue(jokeResponse?.text ?: "Kein Witz verfügbar") // Posten des Witzes (oder Standardtext) im Hauptthread
        }
    }

    // Funktion zum Speichern eines Lieblingsrezepts in der Datenbank
    fun saveFavoriteRecipe(favoriteRecipe: FavoriteRecipe) {
        viewModelScope.launch(Dispatchers.IO) {  // Ausführung im Hintergrundthread (IO-Dispatcher)
            recipeDao.insertFavoriteRecipe(favoriteRecipe)
        }
    }
}