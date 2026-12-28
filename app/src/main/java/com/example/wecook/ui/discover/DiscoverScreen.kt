package com.example.wecook.ui.discover

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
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
import com.example.wecook.ui.components.FloatingBarClearance
import com.example.wecook.ui.components.MessageView
import com.example.wecook.ui.components.PhotoButton
import com.example.wecook.ui.components.RecipeTile
import com.example.wecook.ui.components.RemoteImage
import com.example.wecook.ui.components.Wordmark
import com.example.wecook.ui.components.categoryLabel
import com.example.wecook.ui.components.recipeOrigin
import com.example.wecook.ui.components.shimmer
import com.example.wecook.ui.theme.LocalAccentColors

private val ScreenPadding = 20.dp
private val StateHeight = 320.dp
private val HighlightOverlap = 64.dp
private const val HIGHLIGHT_RATIO = 1.05f

/** Lässt ein Element links und rechts über den Rand der Liste hinausragen. */
private fun Modifier.bleed(amount: Dp) = layout { measurable, constraints ->
    val extra = amount.roundToPx() * 2
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.minWidth + extra, maxWidth = constraints.maxWidth + extra),
    )
    layout(placeable.width - extra, placeable.height) { placeable.place(-extra / 2, 0) }
}

/** Schiebt ein Element nach oben über das vorige, ohne darunter eine Lücke zu lassen. */
private fun Modifier.pullUp(amount: Dp) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val up = amount.roundToPx()
    layout(placeable.width, (placeable.height - up).coerceAtLeast(0)) { placeable.place(0, -up) }
}

/** Wechselnde Höhen geben dem Raster Rhythmus. */
private fun tileRatio(index: Int) = if (index % 3 == 0) 0.72f else 0.92f

@Composable
fun DiscoverScreen(
    onRecipeClick: (Int) -> Unit,
    viewModel: DiscoverViewModel = viewModel(factory = DiscoverViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val results = state.results
    val fullLine = StaggeredGridItemSpan.FullLine
    val bottomClearance = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + FloatingBarClearance

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = ScreenPadding, top = 16.dp, end = ScreenPadding, bottom = bottomClearance),
        verticalItemSpacing = 22.dp,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "header", span = fullLine) {
            Header(query = state.query, onQueryChange = viewModel::onQueryChange)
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
        val highlight = state.highlight
        // Ohne Netz gibt es keinen Zufallsfund. Dann bleibt der Platz leer, statt endlos zu laden.
        if (state.isStartView && (highlight != null || results !is DiscoverResults.Failed)) {
            item(key = "highlight", span = fullLine) {
                if (highlight == null) {
                    Box(
                        Modifier
                            .bleed(ScreenPadding)
                            .fillMaxWidth()
                            .aspectRatio(HIGHLIGHT_RATIO)
                            .shimmer(),
                    )
                } else {
                    Highlight(
                        recipe = highlight,
                        onClick = { onRecipeClick(highlight.id) },
                        onShuffle = viewModel::shuffleHighlight,
                        modifier = Modifier.bleed(ScreenPadding),
                    )
                }
            }
        }
        when (results) {
            DiscoverResults.Loading -> items(count = 6, key = { "skeleton$it" }) { index ->
                SkeletonTile(tileRatio(index))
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
                        photoAspectRatio = tileRatio(index),
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme
    Column {
        Wordmark()
        Spacer(Modifier.height(28.dp))
        Text(text = stringResource(R.string.discover_title), style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.discover_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodyLarge,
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
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceContainerLow,
                unfocusedContainerColor = colors.surfaceContainerLow,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outline,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        )
    }
}

/** Der Zufallsfund: ein Foto über die ganze Breite, darauf schiebt sich eine farbige Karte. */
@Composable
private fun Highlight(
    recipe: RecipeSummary,
    onClick: () -> Unit,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accents = LocalAccentColors.current
    Column(modifier.clickable(onClick = onClick)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(HIGHLIGHT_RATIO)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            RemoteImage(
                url = mealImageUrl(recipe.imageUrl, MealImageSize.LARGE),
                modifier = Modifier.matchParentSize(),
            )
            PhotoButton(
                icon = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.discover_highlight_next),
                onClick = onShuffle,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
            )
        }
        Surface(
            modifier = Modifier
                .pullUp(HighlightOverlap)
                .padding(horizontal = ScreenPadding)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = accents.block,
            contentColor = accents.onBlock,
        ) {
            Column(Modifier.padding(horizontal = 22.dp, vertical = 20.dp)) {
                Text(
                    text = stringResource(R.string.discover_highlight),
                    style = MaterialTheme.typography.labelLarge,
                    color = accents.blockAccent,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = recipe.title,
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                recipeOrigin(recipe.area, recipe.category)?.let { origin ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = origin,
                        style = MaterialTheme.typography.bodyMedium,
                        color = accents.onBlock.copy(alpha = 0.78f),
                    )
                }
            }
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
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(categories, key = { it.name }) { category ->
            CategoryPill(
                label = categoryLabel(category.name),
                selected = category.name == selected,
                onClick = { onClick(category.name) },
            )
        }
    }
}

@Composable
private fun CategoryPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) colors.primary else Color.Transparent,
        contentColor = if (selected) colors.onPrimary else colors.onSurface,
        border = if (selected) null else BorderStroke(1.dp, colors.outline),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun SectionTitle(title: String, count: Int) {
    Column(Modifier.padding(top = 10.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(text = title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
            Text(
                text = pluralStringResource(R.plurals.recipe_count, count, count),
                modifier = Modifier.padding(bottom = 3.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
    }
}

/** Platzhalter in der Form einer Rezeptkachel, solange die Liste lädt. */
@Composable
private fun SkeletonTile(photoAspectRatio: Float) {
    Column {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(photoAspectRatio)
                .clip(MaterialTheme.shapes.small)
                .shimmer(),
        )
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier
                .fillMaxWidth(0.7f)
                .height(16.dp)
                .clip(MaterialTheme.shapes.small)
                .shimmer(),
        )
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth(0.4f)
                .height(12.dp)
                .clip(MaterialTheme.shapes.small)
                .shimmer(),
        )
    }
}
