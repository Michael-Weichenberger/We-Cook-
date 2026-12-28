package com.example.wecook.ui.discover

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wecook.R
import com.example.wecook.data.model.Cuisine
import com.example.wecook.data.model.Diet
import com.example.wecook.data.model.QUICK_MINUTES
import com.example.wecook.data.model.RecipeSummary
import com.example.wecook.data.model.SearchFilters
import com.example.wecook.ui.components.ErrorView
import com.example.wecook.ui.components.LoadingView
import com.example.wecook.ui.components.MessageView
import com.example.wecook.ui.components.RecipeCard

@Composable
fun DiscoverScreen(
    onRecipeClick: (Int) -> Unit,
    viewModel: DiscoverViewModel = viewModel(factory = DiscoverViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Text(
                text = stringResource(R.string.discover_title),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
                style = MaterialTheme.typography.headlineMedium,
            )
            SearchField(query = state.query, onQueryChange = viewModel::onQueryChange)
            FilterRow(
                filters = state.filters,
                onQuickOnlyClick = viewModel::onQuickOnlyClick,
                onDietClick = viewModel::onDietClick,
                onCuisineClick = viewModel::onCuisineClick,
            )
            Box(Modifier.weight(1f)) {
                when (val results = state.results) {
                    DiscoverResults.Loading -> LoadingView()
                    is DiscoverResults.Failed -> ErrorView(kind = results.kind, onRetry = viewModel::retry)
                    is DiscoverResults.Loaded ->
                        if (results.recipes.isEmpty()) {
                            MessageView(
                                icon = Icons.Filled.Search,
                                title = stringResource(R.string.discover_empty_title),
                                body = stringResource(R.string.discover_empty_body),
                            )
                        } else {
                            RecipeGrid(
                                recipes = results.recipes,
                                showsSuggestions = state.showsSuggestions,
                                joke = state.joke,
                                onNextJoke = viewModel::loadJoke,
                                onRecipeClick = onRecipeClick,
                            )
                        }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        placeholder = { Text(stringResource(R.string.discover_search_hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.discover_clear_search))
                }
            }
        } else {
            null
        },
        singleLine = true,
        shape = MaterialTheme.shapes.extraLarge,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )
}

@Composable
private fun FilterRow(
    filters: SearchFilters,
    onQuickOnlyClick: () -> Unit,
    onDietClick: (Diet) -> Unit,
    onCuisineClick: (Cuisine) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            FilterChip(
                selected = filters.quickOnly,
                onClick = onQuickOnlyClick,
                label = { Text(stringResource(R.string.filter_quick, QUICK_MINUTES)) },
            )
        }
        items(Diet.entries) { diet ->
            FilterChip(
                selected = filters.diet == diet,
                onClick = { onDietClick(diet) },
                label = { Text(stringResource(diet.label())) },
            )
        }
        items(Cuisine.entries) { cuisine ->
            FilterChip(
                selected = filters.cuisine == cuisine,
                onClick = { onCuisineClick(cuisine) },
                label = { Text(stringResource(cuisine.label())) },
            )
        }
    }
}

@Composable
private fun RecipeGrid(
    recipes: List<RecipeSummary>,
    showsSuggestions: Boolean,
    joke: String?,
    onNextJoke: () -> Unit,
    onRecipeClick: (Int) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showsSuggestions && joke != null) {
            item(key = "joke", span = { GridItemSpan(maxLineSpan) }) {
                JokeCard(joke = joke, onNextJoke = onNextJoke)
            }
        }
        item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = stringResource(
                    if (showsSuggestions) R.string.discover_suggestions else R.string.discover_results,
                ),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        items(recipes, key = { it.id }) { recipe ->
            RecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
        }
    }
}

@Composable
private fun JokeCard(joke: String, onNextJoke: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.discover_joke_title),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                )
                TextButton(onClick = onNextJoke) { Text(stringResource(R.string.discover_joke_next)) }
            }
            Text(
                text = joke,
                modifier = Modifier.padding(end = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@StringRes
private fun Diet.label(): Int = when (this) {
    Diet.VEGETARIAN -> R.string.diet_vegetarian
    Diet.VEGAN -> R.string.diet_vegan
    Diet.GLUTEN_FREE -> R.string.diet_gluten_free
}

@StringRes
private fun Cuisine.label(): Int = when (this) {
    Cuisine.ITALIAN -> R.string.cuisine_italian
    Cuisine.ASIAN -> R.string.cuisine_asian
    Cuisine.MEXICAN -> R.string.cuisine_mexican
    Cuisine.MEDITERRANEAN -> R.string.cuisine_mediterranean
    Cuisine.INDIAN -> R.string.cuisine_indian
    Cuisine.GERMAN -> R.string.cuisine_german
    Cuisine.FRENCH -> R.string.cuisine_french
}
