package com.example.wecook.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wecook.R
import com.example.wecook.data.model.Category
import com.example.wecook.data.model.RecipeSummary
import com.example.wecook.data.remote.MealImageSize
import com.example.wecook.data.remote.mealImageUrl
import com.example.wecook.ui.components.ErrorView
import com.example.wecook.ui.components.LoadingView
import com.example.wecook.ui.components.MessageView
import com.example.wecook.ui.components.PhotoButton
import com.example.wecook.ui.components.RecipeTile
import com.example.wecook.ui.components.RemoteImage
import com.example.wecook.ui.components.categoryLabel
import com.example.wecook.ui.components.recipeOrigin

private val ScreenPadding = 20.dp
private val StateHeight = 360.dp

/** Lässt ein Element links und rechts über den Rand der Liste hinausragen. */
private fun Modifier.bleed(amount: Dp) = layout { measurable, constraints ->
    val extra = amount.roundToPx() * 2
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.minWidth + extra, maxWidth = constraints.maxWidth + extra),
    )
    layout(placeable.width - extra, placeable.height) { placeable.place(-extra / 2, 0) }
}

@Composable
fun DiscoverScreen(
    onRecipeClick: (Int) -> Unit,
    viewModel: DiscoverViewModel = viewModel(factory = DiscoverViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val results = state.results
    val fullLine = StaggeredGridItemSpan.FullLine

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = ScreenPadding, top = 16.dp, end = ScreenPadding, bottom = 24.dp),
        verticalItemSpacing = 18.dp,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "header", span = fullLine) {
            Header(query = state.query, onQueryChange = viewModel::onQueryChange)
        }
        val highlight = state.highlight
        if (state.isStartView && highlight != null) {
            item(key = "highlight", span = fullLine) {
                HighlightCard(
                    recipe = highlight,
                    onClick = { onRecipeClick(highlight.id) },
                    onShuffle = viewModel::shuffleHighlight,
                )
            }
        }
        if (state.categories.isNotEmpty()) {
            item(key = "categories", span = fullLine) {
                CategoryRow(
                    categories = state.categories,
                    selected = state.selectedCategory,
                    onClick = viewModel::onCategoryClick,
                    modifier = Modifier.bleed(ScreenPadding),
                )
            }
        }
        when (results) {
            DiscoverResults.Loading -> item(key = "loading", span = fullLine) {
                LoadingView(Modifier.height(StateHeight))
            }
            is DiscoverResults.Failed -> item(key = "failed", span = fullLine) {
                ErrorView(kind = results.kind, onRetry = viewModel::retry, modifier = Modifier.height(StateHeight))
            }
            is DiscoverResults.Loaded -> if (results.recipes.isEmpty()) {
                item(key = "empty", span = fullLine) {
                    MessageView(
                        icon = Icons.Filled.Search,
                        title = stringResource(R.string.discover_empty_title),
                        body = stringResource(R.string.discover_empty_body),
                        modifier = Modifier.height(StateHeight),
                    )
                }
            } else {
                item(key = "section", span = fullLine) {
                    SectionTitle(
                        title = when {
                            state.query.isNotBlank() -> stringResource(R.string.discover_results)
                            state.selectedCategory != null -> categoryLabel(state.selectedCategory.orEmpty())
                            else -> stringResource(R.string.discover_suggestions)
                        },
                        count = results.recipes.size,
                    )
                }
                itemsIndexed(results.recipes, key = { _, recipe -> recipe.id }) { index, recipe ->
                    RecipeTile(
                        recipe = recipe,
                        onClick = { onRecipeClick(recipe.id) },
                        // Wechselnde Höhen geben dem Raster Rhythmus.
                        photoAspectRatio = if (index % 3 == 0) 0.72f else 0.92f,
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    Column {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(text = stringResource(R.string.discover_title), style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(20.dp))
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.discover_search_hint)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.discover_clear_search))
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        )
    }
}

/** Der Zufallsfund: ein großes Foto mit Namen darauf. */
@Composable
private fun HighlightCard(recipe: RecipeSummary, onClick: () -> Unit, onShuffle: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.92f)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick),
    ) {
        RemoteImage(
            url = mealImageUrl(recipe.imageUrl, MealImageSize.LARGE),
            modifier = Modifier.matchParentSize(),
        )
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.82f),
                    ),
                ),
        )
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        ) {
            Text(
                text = stringResource(R.string.discover_highlight),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        PhotoButton(
            icon = Icons.Filled.Refresh,
            contentDescription = stringResource(R.string.discover_highlight_next),
            onClick = onShuffle,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp),
        ) {
            recipeOrigin(recipe.area, recipe.category)?.let { origin ->
                Text(
                    text = origin,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f),
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CategoryRow(
    categories: List<Category>,
    selected: String?,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = ScreenPadding - 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items(categories, key = { it.name }) { category ->
            CategoryItem(
                category = category,
                selected = category.name == selected,
                onClick = { onClick(category.name) },
            )
        }
    }
}

@Composable
private fun CategoryItem(category: Category, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .width(80.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .border(2.dp, if (selected) colors.primary else Color.Transparent, CircleShape)
                .padding(4.dp)
                .background(if (selected) colors.primaryContainer else colors.surfaceContainerHigh, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            RemoteImage(
                url = category.imageUrl,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Fit,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = categoryLabel(category.name),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.primary else colors.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SectionTitle(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(text = title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
        Text(
            text = pluralStringResource(R.plurals.recipe_count, count, count),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
