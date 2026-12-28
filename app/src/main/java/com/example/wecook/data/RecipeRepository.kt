package com.example.wecook.data

import com.example.wecook.data.local.FavoriteDao
import com.example.wecook.data.model.ErrorKind
import com.example.wecook.data.model.RecipeDetail
import com.example.wecook.data.model.RecipeException
import com.example.wecook.data.model.RecipeSummary
import com.example.wecook.data.model.SearchFilters
import com.example.wecook.data.remote.SpoonacularApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/** Einziger Zugang der Oberfläche zu Rezepten. Netzfehler kommen als [RecipeException] an. */
interface RecipeRepository {
    val favorites: Flow<List<RecipeSummary>>

    fun isFavorite(id: Int): Flow<Boolean>

    /** Sucht Rezepte. Ohne Suchtext und ohne Filter kommen zufällige Vorschläge. */
    suspend fun search(query: String, filters: SearchFilters): List<RecipeSummary>

    /** Lädt ein Rezept. Gespeicherte Favoriten kommen ohne Netz vom Gerät. */
    suspend fun recipe(id: Int): RecipeDetail

    suspend fun randomJoke(): String

    suspend fun addFavorite(recipe: RecipeDetail)

    suspend fun removeFavorite(id: Int)
}

class DefaultRecipeRepository(
    private val api: SpoonacularApi,
    private val favoriteDao: FavoriteDao,
    private val hasApiKey: Boolean,
    private val now: () -> Long = System::currentTimeMillis,
) : RecipeRepository {

    override val favorites: Flow<List<RecipeSummary>> =
        favoriteDao.observeAll().map { entities -> entities.map { it.toSummary() } }

    override fun isFavorite(id: Int): Flow<Boolean> = favoriteDao.observeIsFavorite(id)

    override suspend fun search(query: String, filters: SearchFilters): List<RecipeSummary> {
        val text = query.trim()
        val wantsSuggestions = text.isEmpty() && !filters.isActive
        return remote {
            api.searchRecipes(
                query = text.ifEmpty { null },
                cuisine = filters.cuisine?.apiValue,
                diet = filters.diet?.apiValue,
                maxReadyTime = filters.maxReadyMinutes,
                sort = if (wantsSuggestions) "random" else null,
                number = PAGE_SIZE,
                addRecipeInformation = true,
            )
        }.results.map { it.toDomain() }.distinctBy { it.id }
    }

    override suspend fun recipe(id: Int): RecipeDetail {
        favoriteDao.findById(id)?.let { return it.toDetail() }
        return remote { api.recipeInformation(id, includeNutrition = false) }.toDomain()
    }

    override suspend fun randomJoke(): String = remote { api.randomJoke() }.text.trim()

    override suspend fun addFavorite(recipe: RecipeDetail) {
        favoriteDao.insert(recipe.toEntity(savedAt = now()))
    }

    override suspend fun removeFavorite(id: Int) {
        favoriteDao.deleteById(id)
    }

    private suspend fun <T> remote(call: suspend () -> T): T {
        if (!hasApiKey) throw RecipeException(ErrorKind.API_KEY)
        return try {
            call()
        } catch (e: HttpException) {
            val kind = when (e.code()) {
                401, 403 -> ErrorKind.API_KEY
                402, 429 -> ErrorKind.QUOTA_EXCEEDED
                404 -> ErrorKind.NOT_FOUND
                else -> ErrorKind.UNKNOWN
            }
            throw RecipeException(kind, e)
        } catch (e: IOException) {
            throw RecipeException(ErrorKind.NO_CONNECTION, e)
        } catch (e: SerializationException) {
            throw RecipeException(ErrorKind.UNKNOWN, e)
        }
    }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
