package com.example.wecook.ui

import com.example.wecook.FakeRecipeRepository
import com.example.wecook.MainDispatcherRule
import com.example.wecook.data.model.Cuisine
import com.example.wecook.data.model.Diet
import com.example.wecook.data.model.ErrorKind
import com.example.wecook.data.model.SearchFilters
import com.example.wecook.sampleRecipe
import com.example.wecook.ui.discover.DiscoverResults
import com.example.wecook.ui.discover.DiscoverViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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
    fun `start loads suggestions and a joke`() = runTest {
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(DiscoverResults.Loaded(repository.searchResult), state.results)
        assertEquals("Witz", state.joke)
        assertTrue(state.showsSuggestions)
        assertEquals(listOf(FakeRecipeRepository.Search("", SearchFilters())), repository.searches)
    }

    @Test
    fun `fast typing sends one search for the final text`() = runTest {
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()
        repository.searches.clear()

        viewModel.onQueryChange("p")
        advanceTimeBy(100)
        viewModel.onQueryChange("pa")
        advanceTimeBy(100)
        viewModel.onQueryChange("pasta")
        advanceUntilIdle()

        assertEquals(listOf("pasta"), repository.searches.map { it.query })
    }

    @Test
    fun `nothing is sent before the typing pause is over`() = runTest {
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()
        repository.searches.clear()

        viewModel.onQueryChange("curry")
        advanceTimeBy(DiscoverViewModel.TYPING_PAUSE_MS - 1)
        assertTrue(repository.searches.isEmpty())

        advanceUntilIdle()
        assertEquals(1, repository.searches.size)
    }

    @Test
    fun `filters search at once and a second tap clears them`() = runTest {
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()
        repository.searches.clear()

        viewModel.onCuisineClick(Cuisine.ITALIAN)
        viewModel.onDietClick(Diet.VEGAN)
        viewModel.onQuickOnlyClick()
        advanceUntilIdle()
        val expected = SearchFilters(cuisine = Cuisine.ITALIAN, diet = Diet.VEGAN, quickOnly = true)
        assertEquals(expected, repository.searches.last().filters)
        assertEquals(expected, viewModel.uiState.value.filters)

        viewModel.onCuisineClick(Cuisine.ITALIAN)
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.filters.cuisine)
        assertNull(repository.searches.last().filters.cuisine)
    }

    @Test
    fun `a failed search shows the error and retry recovers`() = runTest {
        repository.searchError = ErrorKind.NO_CONNECTION
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()
        assertEquals(DiscoverResults.Failed(ErrorKind.NO_CONNECTION), viewModel.uiState.value.results)

        repository.searchError = null
        repository.searchResult = listOf(sampleRecipe(7).toSummary())
        viewModel.retry()
        advanceUntilIdle()
        assertEquals(DiscoverResults.Loaded(repository.searchResult), viewModel.uiState.value.results)
    }

    @Test
    fun `a failed joke leaves the results alone`() = runTest {
        repository.jokeError = ErrorKind.QUOTA_EXCEEDED
        val viewModel = DiscoverViewModel(repository)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.joke)
        assertEquals(DiscoverResults.Loaded(repository.searchResult), viewModel.uiState.value.results)
    }
}
