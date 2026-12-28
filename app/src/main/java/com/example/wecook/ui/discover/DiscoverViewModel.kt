package com.example.wecook.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wecook.data.RecipeRepository
import com.example.wecook.data.model.Cuisine
import com.example.wecook.data.model.Diet
import com.example.wecook.data.model.ErrorKind
import com.example.wecook.data.model.RecipeException
import com.example.wecook.data.model.RecipeSummary
import com.example.wecook.data.model.SearchFilters
import com.example.wecook.ui.recipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DiscoverResults {
    data object Loading : DiscoverResults
    data class Loaded(val recipes: List<RecipeSummary>) : DiscoverResults
    data class Failed(val kind: ErrorKind) : DiscoverResults
}

data class DiscoverUiState(
    val query: String = "",
    val filters: SearchFilters = SearchFilters(),
    val results: DiscoverResults = DiscoverResults.Loading,
    val joke: String? = null,
) {
    /** Ohne Suchtext und Filter zeigt die Liste Vorschläge statt Treffer. */
    val showsSuggestions: Boolean get() = query.isBlank() && !filters.isActive
}

class DiscoverViewModel(private val repository: RecipeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        search(afterTyping = false)
        loadJoke()
    }

    fun onQueryChange(query: String) {
        if (query == _uiState.value.query) return
        _uiState.update { it.copy(query = query) }
        search(afterTyping = true)
    }

    fun onCuisineClick(cuisine: Cuisine) = changeFilters {
        it.copy(cuisine = if (it.cuisine == cuisine) null else cuisine)
    }

    fun onDietClick(diet: Diet) = changeFilters {
        it.copy(diet = if (it.diet == diet) null else diet)
    }

    fun onQuickOnlyClick() = changeFilters { it.copy(quickOnly = !it.quickOnly) }

    fun retry() = search(afterTyping = false)

    fun loadJoke() {
        viewModelScope.launch {
            // Der Witz ist Beiwerk. Schlägt er fehl, bleibt die Karte einfach weg.
            val joke = try {
                repository.randomJoke().ifBlank { null }
            } catch (e: RecipeException) {
                null
            }
            _uiState.update { it.copy(joke = joke) }
        }
    }

    private fun changeFilters(change: (SearchFilters) -> SearchFilters) {
        _uiState.update { it.copy(filters = change(it.filters)) }
        search(afterTyping = false)
    }

    /**
     * Startet eine Suche und bricht die vorige ab. Nach Tastatureingaben wartet sie kurz,
     * damit nicht jeder Buchstabe eine Anfrage vom Tageskontingent abzieht.
     */
    private fun search(afterTyping: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (afterTyping) delay(TYPING_PAUSE_MS)
            _uiState.update { it.copy(results = DiscoverResults.Loading) }
            val state = _uiState.value
            val results = try {
                DiscoverResults.Loaded(repository.search(state.query, state.filters))
            } catch (e: RecipeException) {
                DiscoverResults.Failed(e.kind)
            }
            _uiState.update { it.copy(results = results) }
        }
    }

    companion object {
        const val TYPING_PAUSE_MS = 400L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { DiscoverViewModel(recipeRepository()) }
        }
    }
}
