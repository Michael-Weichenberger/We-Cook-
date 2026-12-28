package com.example.wecook.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wecook.data.RecipeRepository
import com.example.wecook.data.model.RecipeDetail
import com.example.wecook.data.model.RecipeException
import com.example.wecook.data.model.RecipeSummary
import com.example.wecook.ui.recipeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(private val repository: RecipeRepository) : ViewModel() {

    /** null, solange die Datenbank noch nicht geantwortet hat. */
    val favorites: StateFlow<List<RecipeSummary>?> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Entfernte Rezepte bleiben bis zum Ende des ViewModels im Speicher, damit
    // "Rückgängig" sie ohne Netz zurückholen kann.
    private val removed = mutableMapOf<Int, RecipeDetail>()

    fun remove(id: Int) {
        viewModelScope.launch {
            try {
                removed[id] = repository.recipe(id)
            } catch (e: RecipeException) {
                removed.remove(id)
            }
            repository.removeFavorite(id)
        }
    }

    fun undoRemove(id: Int) {
        val recipe = removed.remove(id) ?: return
        viewModelScope.launch { repository.addFavorite(recipe) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { FavoritesViewModel(recipeRepository()) }
        }
    }
}
