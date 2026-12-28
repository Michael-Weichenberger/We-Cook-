package com.example.wecook.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wecook.data.RecipeRepository
import com.example.wecook.data.model.Category
import com.example.wecook.data.model.ErrorKind
import com.example.wecook.data.model.RecipeException
import com.example.wecook.data.model.RecipeSummary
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
    val categories: List<Category> = emptyList(),
    val selectedCategory: String? = null,
    val results: DiscoverResults = DiscoverResults.Loading,
    val highlight: RecipeSummary? = null,
) {
    /** Die Startansicht ohne Suchtext und Kategorie zeigt oben einen Zufallsfund. */
    val isStartView: Boolean get() = query.isBlank() && selectedCategory == null
}

class DiscoverViewModel(private val repository: RecipeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    private var resultsJob: Job? = null
    private var highlightJob: Job? = null

    init {
        loadResults(afterTyping = false)
        loadCategories()
        shuffleHighlight()
    }

    /** Suchtext und Kategorie schließen sich aus, weil TheMealDB sie nicht verbinden kann. */
    fun onQueryChange(query: String) {
        if (query == _uiState.value.query) return
        _uiState.update {
            it.copy(query = query, selectedCategory = if (query.isBlank()) it.selectedCategory else null)
        }
        loadResults(afterTyping = true)
    }

    fun onCategoryClick(name: String) {
        _uiState.update {
            it.copy(query = "", selectedCategory = if (it.selectedCategory == name) null else name)
        }
        loadResults(afterTyping = false)
    }

    fun retry() {
        loadResults(afterTyping = false)
        if (_uiState.value.categories.isEmpty()) loadCategories()
        if (_uiState.value.highlight == null) shuffleHighlight()
    }

    /** Holt einen neuen Zufallsfund. Schlägt das fehl, bleibt der alte stehen. */
    fun shuffleHighlight() {
        highlightJob?.cancel()
        highlightJob = viewModelScope.launch {
            try {
                val recipe = repository.randomRecipe()
                _uiState.update { it.copy(highlight = recipe) }
            } catch (e: RecipeException) {
                // Der Zufallsfund ist Beiwerk, die Liste darunter meldet Netzfehler selbst.
            }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                val categories = repository.categories()
                _uiState.update { it.copy(categories = categories) }
            } catch (e: RecipeException) {
                // Ohne Kategorien bleibt die Suche benutzbar, "Noch einmal versuchen" lädt sie nach.
            }
        }
    }

    /**
     * Lädt die Liste neu und bricht den vorigen Abruf ab. Nach Tastatureingaben wartet
     * sie kurz, damit nicht jeder Buchstabe eine Anfrage auslöst.
     */
    private fun loadResults(afterTyping: Boolean) {
        resultsJob?.cancel()
        resultsJob = viewModelScope.launch {
            if (afterTyping) delay(TYPING_PAUSE_MS)
            _uiState.update { it.copy(results = DiscoverResults.Loading) }
            val state = _uiState.value
            val results = try {
                DiscoverResults.Loaded(repository.recipes(state.query, state.selectedCategory))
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
