package com.example.wecook.ui

import com.example.wecook.FakeRecipeRepository
import com.example.wecook.FakeRecipeRepository.Request
import com.example.wecook.MainDispatcherRule
import com.example.wecook.data.model.ErrorKind
import com.example.wecook.ui.discover.DiscoverResults
import com.example.wecook.ui.discover.DiscoverViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeRecipeRepository()

    @Test
    fun `start loads recipes, categories and a highlight`() = runTest {
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(DiscoverResults.Loaded(repository.recipesResult), state.results)
        assertEquals(listOf("Pasta", "Dessert"), state.categories.map { it.name })
        assertEquals(90, state.highlight?.id)
        assertTrue(state.isStartView)
        assertEquals(listOf(Request("", null)), repository.requests)
    }

    @Test
    fun `fast typing sends one request for the final text`() = runTest {
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()
        repository.requests.clear()

        viewModel.onQueryChange("p")
        advanceTimeBy(100)
        viewModel.onQueryChange("pa")
        advanceTimeBy(100)
        viewModel.onQueryChange("pasta")
        advanceUntilIdle()

        assertEquals(listOf(Request("pasta", null)), repository.requests)
    }

    @Test
    fun `nothing is sent before the typing pause is over`() = runTest {
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()
        repository.requests.clear()

        viewModel.onQueryChange("curry")
        advanceTimeBy(DiscoverViewModel.TYPING_PAUSE_MS - 1)
        assertTrue(repository.requests.isEmpty())

        advanceTimeBy(2)
        assertEquals(listOf(Request("curry", null)), repository.requests)
    }

    @Test
    fun `choosing a category loads it at once and tapping it again clears it`() = runTest {
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()
        repository.requests.clear()

        viewModel.onCategoryClick("Dessert")
        advanceUntilIdle()
        assertEquals("Dessert", viewModel.uiState.value.selectedCategory)
        assertFalse(viewModel.uiState.value.isStartView)

        viewModel.onCategoryClick("Dessert")
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.selectedCategory)
        assertEquals(listOf(Request("", "Dessert"), Request("", null)), repository.requests)
    }

    @Test
    fun `search text and category exclude each other`() = runTest {
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()

        viewModel.onCategoryClick("Dessert")
        viewModel.onQueryChange("flan")
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.selectedCategory)
        assertEquals(Request("flan", null), repository.requests.last())

        viewModel.onCategoryClick("Pasta")
        advanceUntilIdle()
        assertEquals("", viewModel.uiState.value.query)
        assertEquals(Request("", "Pasta"), repository.requests.last())
    }

    @Test
    fun `a failed request shows the error and retry recovers everything`() = runTest {
        repository.recipesError = ErrorKind.NO_CONNECTION
        repository.categoriesError = ErrorKind.NO_CONNECTION
        repository.randomError = ErrorKind.NO_CONNECTION
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()

        val failed = viewModel.uiState.value
        assertEquals(DiscoverResults.Failed(ErrorKind.NO_CONNECTION), failed.results)
        assertTrue(failed.categories.isEmpty())
        assertNull(failed.highlight)

        repository.recipesError = null
        repository.categoriesError = null
        repository.randomError = null
        viewModel.retry()
        advanceUntilIdle()

        val recovered = viewModel.uiState.value
        assertEquals(DiscoverResults.Loaded(repository.recipesResult), recovered.results)
        assertEquals(2, recovered.categories.size)
        assertEquals(90, recovered.highlight?.id)
    }

    @Test
    fun `shuffle replaces the highlight and keeps the old one when it fails`() = runTest {
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()

        viewModel.shuffleHighlight()
        advanceUntilIdle()
        assertEquals(91, viewModel.uiState.value.highlight?.id)

        repository.randomError = ErrorKind.NO_CONNECTION
        viewModel.shuffleHighlight()
        advanceUntilIdle()
        assertEquals(91, viewModel.uiState.value.highlight?.id)
    }
}
