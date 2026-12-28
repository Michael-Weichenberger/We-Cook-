package com.example.wecook.ui

import com.example.wecook.FakeRecipeRepository
import com.example.wecook.MainDispatcherRule
import com.example.wecook.data.model.ErrorKind
import com.example.wecook.sampleRecipe
import com.example.wecook.ui.detail.DetailContent
import com.example.wecook.ui.detail.DetailViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val recipe = sampleRecipe(42)
    private val repository = FakeRecipeRepository().apply { remoteRecipes[42] = recipe }

    @Test
    fun `loads the recipe for its id`() = runTest {
        val viewModel = DetailViewModel(42, repository)
        advanceUntilIdle()

        assertEquals(DetailContent.Loaded(recipe), viewModel.uiState.value.content)
        assertFalse(viewModel.uiState.value.isFavorite)
    }

    @Test
    fun `an unknown id shows not found and retry loads once it exists`() = runTest {
        val viewModel = DetailViewModel(99, repository)
        advanceUntilIdle()
        assertEquals(DetailContent.Failed(ErrorKind.NOT_FOUND), viewModel.uiState.value.content)

        repository.remoteRecipes[99] = sampleRecipe(99)
        viewModel.retry()
        advanceUntilIdle()
        assertEquals(DetailContent.Loaded(sampleRecipe(99)), viewModel.uiState.value.content)
    }

    @Test
    fun `toggle saves the recipe and a second toggle removes it`() = runTest {
        val viewModel = DetailViewModel(42, repository)
        advanceUntilIdle()

        viewModel.toggleFavorite()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isFavorite)

        viewModel.toggleFavorite()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isFavorite)
    }

    @Test
    fun `toggle does nothing while the recipe is missing`() = runTest {
        val viewModel = DetailViewModel(99, repository)
        advanceUntilIdle()

        viewModel.toggleFavorite()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isFavorite)
    }
}
