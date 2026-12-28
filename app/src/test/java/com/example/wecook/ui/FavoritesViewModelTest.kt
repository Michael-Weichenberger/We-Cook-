package com.example.wecook.ui

import com.example.wecook.FakeRecipeRepository
import com.example.wecook.MainDispatcherRule
import com.example.wecook.sampleRecipe
import com.example.wecook.ui.favorites.FavoritesViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeRecipeRepository()

    @Test
    fun `is null until the database has answered, then lists favorites`() = runTest {
        repository.addFavorite(sampleRecipe(1))
        val viewModel = FavoritesViewModel(repository)
        assertNull(viewModel.favorites.value)

        backgroundScope.launch { viewModel.favorites.collect {} }
        advanceUntilIdle()
        assertEquals(listOf(sampleRecipe(1).toSummary()), viewModel.favorites.value)
    }

    @Test
    fun `remove deletes the favorite and undo brings it back`() = runTest {
        repository.addFavorite(sampleRecipe(1))
        repository.addFavorite(sampleRecipe(2))
        val viewModel = FavoritesViewModel(repository)
        backgroundScope.launch { viewModel.favorites.collect {} }
        advanceUntilIdle()

        viewModel.remove(1)
        advanceUntilIdle()
        assertEquals(listOf(2), viewModel.favorites.value?.map { it.id })

        viewModel.undoRemove(1)
        advanceUntilIdle()
        assertEquals(setOf(1, 2), viewModel.favorites.value?.map { it.id }?.toSet())
    }

    @Test
    fun `undo for a recipe that was never removed changes nothing`() = runTest {
        repository.addFavorite(sampleRecipe(1))
        val viewModel = FavoritesViewModel(repository)
        backgroundScope.launch { viewModel.favorites.collect {} }
        advanceUntilIdle()

        viewModel.undoRemove(5)
        advanceUntilIdle()
        assertEquals(listOf(1), viewModel.favorites.value?.map { it.id })
    }
}
