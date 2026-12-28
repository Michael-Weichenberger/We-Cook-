package com.example.wecook.data

import com.example.wecook.data.local.FavoriteDao
import com.example.wecook.data.local.FavoriteEntity
import com.example.wecook.data.model.ErrorKind
import com.example.wecook.data.model.RecipeException
import com.example.wecook.data.remote.CategoriesResponse
import com.example.wecook.data.remote.CategoryDto
import com.example.wecook.data.remote.MealDbApi
import com.example.wecook.data.remote.MealsResponse
import com.example.wecook.sampleRecipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

private fun meal(id: Int, name: String) =
    JsonObject(mapOf("idMeal" to JsonPrimitive(id.toString()), "strMeal" to JsonPrimitive(name)))

class DefaultRecipeRepositoryTest {

    private class FakeApi : MealDbApi {
        var failure: Throwable? = null
        val calls = mutableListOf<String>()
        var meals: List<JsonObject>? = listOf(meal(1, "Eins"))

        private fun answer(call: String): MealsResponse {
            calls += call
            failure?.let { throw it }
            return MealsResponse(meals)
        }

        override suspend fun search(name: String) = answer("search:$name")
        override suspend fun byCategory(category: String) = answer("category:$category")
        override suspend fun lookup(id: Int) = answer("lookup:$id")
        override suspend fun random() = answer("random")
        override suspend fun categories(): CategoriesResponse {
            calls += "categories"
            failure?.let { throw it }
            return CategoriesResponse(listOf(CategoryDto("Beef", "https://example.org/b.png"), CategoryDto("")))
        }
    }

    private class FakeDao : FavoriteDao {
        val rows = MutableStateFlow<List<FavoriteEntity>>(emptyList())

        override fun observeAll(): Flow<List<FavoriteEntity>> = rows.map { list -> list.sortedByDescending { it.savedAt } }
        override fun observeIsFavorite(id: Int): Flow<Boolean> = rows.map { list -> list.any { it.id == id } }
        override suspend fun findById(id: Int): FavoriteEntity? = rows.value.firstOrNull { it.id == id }
        override suspend fun insert(favorite: FavoriteEntity) {
            rows.update { list -> list.filterNot { it.id == favorite.id } + favorite }
        }
        override suspend fun deleteById(id: Int) {
            rows.update { list -> list.filterNot { it.id == id } }
        }
    }

    private val api = FakeApi()
    private val dao = FakeDao()
    private var clock = 100L
    private fun repository() = DefaultRecipeRepository(api, dao) { clock++ }

    private fun httpError(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody(null)))

    private suspend fun errorKindOf(block: suspend () -> Unit): ErrorKind {
        try {
            block()
        } catch (e: RecipeException) {
            return e.kind
        }
        fail("RecipeException erwartet")
        error("unreachable")
    }

    @Test
    fun `search text wins over category, category over the mixed list`() = runTest {
        val repository = repository()

        repository.recipes("  curry ", "Dessert")
        repository.recipes("", "Dessert")
        repository.recipes(" ", null)

        assertEquals(listOf("search:curry", "category:Dessert", "search:"), api.calls)
    }

    @Test
    fun `category results get their category and duplicates are dropped`() = runTest {
        api.meals = listOf(meal(1, "Eins"), meal(1, "Eins"), meal(2, "Zwei"))

        val recipes = repository().recipes("", "Dessert")

        assertEquals(listOf(1, 2), recipes.map { it.id })
        assertTrue(recipes.all { it.category == "Dessert" })
    }

    @Test
    fun `no hits give an empty list, not an error`() = runTest {
        api.meals = null

        assertTrue(repository().recipes("zzz", null).isEmpty())
    }

    @Test
    fun `categories without a name are dropped`() = runTest {
        assertEquals(listOf("Beef"), repository().categories().map { it.name })
    }

    @Test
    fun `a missing recipe and an empty random answer are reported as not found`() = runTest {
        api.meals = null

        assertEquals(ErrorKind.NOT_FOUND, errorKindOf { repository().recipe(5) })
        assertEquals(ErrorKind.NOT_FOUND, errorKindOf { repository().randomRecipe() })
    }

    @Test
    fun `network and server failures map to error kinds`() = runTest {
        api.failure = IOException("offline")
        assertEquals(ErrorKind.NO_CONNECTION, errorKindOf { repository().recipes("", null) })
        api.failure = httpError(404)
        assertEquals(ErrorKind.NOT_FOUND, errorKindOf { repository().recipe(1) })
        api.failure = httpError(500)
        assertEquals(ErrorKind.UNKNOWN, errorKindOf { repository().categories() })
        api.failure = SerializationException("kaputt")
        assertEquals(ErrorKind.UNKNOWN, errorKindOf { repository().randomRecipe() })
    }

    @Test
    fun `a stored favorite is served without the network`() = runTest {
        val repository = repository()
        repository.addFavorite(sampleRecipe(7, "Gespeichert"))
        api.failure = IOException("offline")

        assertEquals("Gespeichert", repository.recipe(7).title)
        assertTrue(api.calls.isEmpty())
    }

    @Test
    fun `favorites are listed newest first and can be removed`() = runTest {
        val repository = repository()
        repository.addFavorite(sampleRecipe(1))
        repository.addFavorite(sampleRecipe(2))

        assertEquals(listOf(2, 1), repository.favorites.first().map { it.id })
        assertTrue(repository.isFavorite(1).first())

        repository.removeFavorite(1)

        assertEquals(listOf(2), repository.favorites.first().map { it.id })
        assertFalse(repository.isFavorite(1).first())
    }
}
