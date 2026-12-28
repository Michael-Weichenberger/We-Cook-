package com.example.wecook.data

import com.example.wecook.data.local.FavoriteDao
import com.example.wecook.data.local.FavoriteEntity
import com.example.wecook.data.model.Cuisine
import com.example.wecook.data.model.ErrorKind
import com.example.wecook.data.model.RecipeException
import com.example.wecook.data.model.SearchFilters
import com.example.wecook.data.remote.JokeDto
import com.example.wecook.data.remote.RecipeInformationDto
import com.example.wecook.data.remote.RecipeSummaryDto
import com.example.wecook.data.remote.SearchResponseDto
import com.example.wecook.data.remote.SpoonacularApi
import com.example.wecook.sampleRecipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class DefaultRecipeRepositoryTest {

    private class FakeApi : SpoonacularApi {
        var failure: Throwable? = null
        var calls = 0
        var lastQuery: String? = null
        var lastCuisine: String? = null
        var lastMaxReadyTime: Int? = null
        var lastSort: String? = null
        var searchResults = listOf(RecipeSummaryDto(id = 1, title = "Eins"))

        override suspend fun searchRecipes(
            query: String?,
            cuisine: String?,
            diet: String?,
            maxReadyTime: Int?,
            sort: String?,
            number: Int,
            addRecipeInformation: Boolean,
        ): SearchResponseDto {
            calls++
            failure?.let { throw it }
            lastQuery = query
            lastCuisine = cuisine
            lastMaxReadyTime = maxReadyTime
            lastSort = sort
            return SearchResponseDto(searchResults)
        }

        override suspend fun recipeInformation(id: Int, includeNutrition: Boolean): RecipeInformationDto {
            calls++
            failure?.let { throw it }
            return RecipeInformationDto(id = id, title = "Aus dem Netz")
        }

        override suspend fun randomJoke(): JokeDto {
            calls++
            failure?.let { throw it }
            return JokeDto("  Witz  ")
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
    private fun repository(hasApiKey: Boolean = true) = DefaultRecipeRepository(api, dao, hasApiKey) { clock++ }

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
    fun `without a key nothing is sent`() = runTest {
        assertEquals(ErrorKind.API_KEY, errorKindOf { repository(hasApiKey = false).search("pasta", SearchFilters()) })
        assertEquals(0, api.calls)
    }

    @Test
    fun `http and network failures are translated`() = runTest {
        val repository = repository()
        api.failure = httpError(401)
        assertEquals(ErrorKind.API_KEY, errorKindOf { repository.randomJoke() })
        api.failure = httpError(402)
        assertEquals(ErrorKind.QUOTA_EXCEEDED, errorKindOf { repository.search("", SearchFilters()) })
        api.failure = httpError(404)
        assertEquals(ErrorKind.NOT_FOUND, errorKindOf { repository.recipe(5) })
        api.failure = httpError(500)
        assertEquals(ErrorKind.UNKNOWN, errorKindOf { repository.recipe(5) })
        api.failure = IOException("offline")
        assertEquals(ErrorKind.NO_CONNECTION, errorKindOf { repository.recipe(5) })
    }

    @Test
    fun `an empty search asks for random suggestions`() = runTest {
        repository().search("   ", SearchFilters())

        assertNull(api.lastQuery)
        assertEquals("random", api.lastSort)
    }

    @Test
    fun `text and filters reach the api and duplicates are dropped`() = runTest {
        api.searchResults = listOf(RecipeSummaryDto(id = 1), RecipeSummaryDto(id = 2), RecipeSummaryDto(id = 1))

        val results = repository().search(" curry ", SearchFilters(cuisine = Cuisine.INDIAN, quickOnly = true))

        assertEquals("curry", api.lastQuery)
        assertEquals("indian", api.lastCuisine)
        assertEquals(30, api.lastMaxReadyTime)
        assertNull(api.lastSort)
        assertEquals(listOf(1, 2), results.map { it.id })
    }

    @Test
    fun `a stored favorite is read without the network`() = runTest {
        val repository = repository()
        repository.addFavorite(sampleRecipe(8))
        api.failure = IOException("offline")

        assertEquals(sampleRecipe(8), repository.recipe(8))
        assertEquals(0, api.calls)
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

    @Test
    fun `joke text is trimmed`() = runTest {
        assertEquals("Witz", repository().randomJoke())
    }
}
