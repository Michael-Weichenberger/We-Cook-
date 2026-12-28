package com.example.wecook

import com.example.wecook.data.RecipeRepository
import com.example.wecook.data.model.ErrorKind
import com.example.wecook.data.model.RecipeDetail
import com.example.wecook.data.model.RecipeException
import com.example.wecook.data.model.RecipeSummary
import com.example.wecook.data.model.SearchFilters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

fun sampleRecipe(id: Int, title: String = "Rezept $id") = RecipeDetail(
    id = id,
    title = title,
    imageUrl = "https://example.org/$id.jpg",
    readyInMinutes = 25,
    servings = 4,
    ingredients = listOf("200 g Nudeln", "1 Zwiebel"),
    steps = listOf("Wasser kochen.", "Nudeln garen."),
    sourceUrl = null,
)

/** Repository im Speicher. Protokolliert Suchen und lässt sich auf Fehler stellen. */
class FakeRecipeRepository : RecipeRepository {

    data class Search(val query: String, val filters: SearchFilters)

    val searches = mutableListOf<Search>()
    var searchResult: List<RecipeSummary> = listOf(sampleRecipe(1).toSummary())
    var searchError: ErrorKind? = null
    var joke: String = "Witz"
    var jokeError: ErrorKind? = null

    /** Rezepte, die "das Netz" kennt. */
    val remoteRecipes = mutableMapOf<Int, RecipeDetail>()
    private val stored = MutableStateFlow<List<RecipeDetail>>(emptyList())

    override val favorites: Flow<List<RecipeSummary>> = stored.map { list -> list.map { it.toSummary() } }

    override fun isFavorite(id: Int): Flow<Boolean> = stored.map { list -> list.any { it.id == id } }

    override suspend fun search(query: String, filters: SearchFilters): List<RecipeSummary> {
        searches += Search(query, filters)
        searchError?.let { throw RecipeException(it) }
        return searchResult
    }

    override suspend fun recipe(id: Int): RecipeDetail =
        stored.value.firstOrNull { it.id == id }
            ?: remoteRecipes[id]
            ?: throw RecipeException(ErrorKind.NOT_FOUND)

    override suspend fun randomJoke(): String {
        jokeError?.let { throw RecipeException(it) }
        return joke
    }

    override suspend fun addFavorite(recipe: RecipeDetail) {
        stored.update { list -> listOf(recipe) + list.filterNot { it.id == recipe.id } }
    }

    override suspend fun removeFavorite(id: Int) {
        stored.update { list -> list.filterNot { it.id == id } }
    }
}
