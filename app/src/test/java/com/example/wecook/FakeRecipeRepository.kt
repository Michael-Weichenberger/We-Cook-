package com.example.wecook

import com.example.wecook.data.RecipeRepository
import com.example.wecook.data.model.Category
import com.example.wecook.data.model.ErrorKind
import com.example.wecook.data.model.Ingredient
import com.example.wecook.data.model.RecipeDetail
import com.example.wecook.data.model.RecipeException
import com.example.wecook.data.model.RecipeSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

fun sampleRecipe(id: Int, title: String = "Rezept $id") = RecipeDetail(
    id = id,
    title = title,
    imageUrl = "https://example.org/$id.jpg",
    category = "Pasta",
    area = "Italian",
    ingredients = listOf(Ingredient("Nudeln", "200 g"), Ingredient("Zwiebel", "1")),
    steps = listOf("Wasser kochen.", "Nudeln garen."),
    sourceUrl = null,
    videoUrl = null,
)

/** Repository im Speicher. Protokolliert Abrufe und lässt sich auf Fehler stellen. */
class FakeRecipeRepository : RecipeRepository {

    data class Request(val query: String, val category: String?)

    val requests = mutableListOf<Request>()
    var recipesResult: List<RecipeSummary> = listOf(sampleRecipe(1).toSummary())
    var recipesError: ErrorKind? = null
    var categoriesResult: List<Category> = listOf(Category("Pasta", null), Category("Dessert", null))
    var categoriesError: ErrorKind? = null
    var randomResults = ArrayDeque(listOf(sampleRecipe(90).toSummary(), sampleRecipe(91).toSummary()))
    var randomError: ErrorKind? = null

    /** Rezepte, die "das Netz" kennt. */
    val remoteRecipes = mutableMapOf<Int, RecipeDetail>()
    private val stored = MutableStateFlow<List<RecipeDetail>>(emptyList())

    override val favorites: Flow<List<RecipeSummary>> = stored.map { list -> list.map { it.toSummary() } }

    override fun isFavorite(id: Int): Flow<Boolean> = stored.map { list -> list.any { it.id == id } }

    override suspend fun categories(): List<Category> {
        categoriesError?.let { throw RecipeException(it) }
        return categoriesResult
    }

    override suspend fun recipes(query: String, category: String?): List<RecipeSummary> {
        requests += Request(query, category)
        recipesError?.let { throw RecipeException(it) }
        return recipesResult
    }

    override suspend fun randomRecipe(): RecipeSummary {
        randomError?.let { throw RecipeException(it) }
        return randomResults.removeFirstOrNull() ?: throw RecipeException(ErrorKind.NOT_FOUND)
    }

    override suspend fun recipe(id: Int): RecipeDetail =
        stored.value.firstOrNull { it.id == id }
            ?: remoteRecipes[id]
            ?: throw RecipeException(ErrorKind.NOT_FOUND)

    override suspend fun addFavorite(recipe: RecipeDetail) {
        stored.update { list -> listOf(recipe) + list.filterNot { it.id == recipe.id } }
    }

    override suspend fun removeFavorite(id: Int) {
        stored.update { list -> list.filterNot { it.id == id } }
    }
}
