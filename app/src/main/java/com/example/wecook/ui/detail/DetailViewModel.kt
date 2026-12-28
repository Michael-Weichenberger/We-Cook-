package com.example.wecook.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wecook.data.RecipeRepository
import com.example.wecook.data.model.ErrorKind
import com.example.wecook.data.model.RecipeDetail
import com.example.wecook.data.model.RecipeException
import com.example.wecook.ui.recipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DetailContent {
    data object Loading : DetailContent
    data class Loaded(val recipe: RecipeDetail) : DetailContent
    data class Failed(val kind: ErrorKind) : DetailContent
}

data class DetailUiState(
    val content: DetailContent = DetailContent.Loading,
    val isFavorite: Boolean = false,
)

class DetailViewModel(
    private val recipeId: Int,
    private val repository: RecipeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            repository.isFavorite(recipeId).collect { favorite ->
                _uiState.update { it.copy(isFavorite = favorite) }
            }
        }
    }

    fun retry() = load()

    /** Speichert das geladene Rezept als Favorit oder entfernt es wieder. */
    fun toggleFavorite() {
        val state = _uiState.value
        val recipe = (state.content as? DetailContent.Loaded)?.recipe ?: return
        viewModelScope.launch {
            if (state.isFavorite) repository.removeFavorite(recipe.id) else repository.addFavorite(recipe)
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(content = DetailContent.Loading) }
            val content = try {
                DetailContent.Loaded(repository.recipe(recipeId))
            } catch (e: RecipeException) {
                DetailContent.Failed(e.kind)
            }
            _uiState.update { it.copy(content = content) }
        }
    }

    companion object {
        /** Name des Navigationsarguments mit der Rezept-ID. */
        const val RECIPE_ID_ARG = "recipeId"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val recipeId = checkNotNull(createSavedStateHandle().get<Int>(RECIPE_ID_ARG))
                DetailViewModel(recipeId, recipeRepository())
            }
        }
    }
}
