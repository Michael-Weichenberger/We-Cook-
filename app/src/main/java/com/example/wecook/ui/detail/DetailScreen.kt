package com.example.wecook.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wecook.R
import com.example.wecook.data.model.RecipeDetail
import com.example.wecook.ui.components.ErrorView
import com.example.wecook.ui.components.LoadingView
import com.example.wecook.ui.components.RecipeImage
import com.example.wecook.ui.components.recipeMeta
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = DetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val savedMessage = stringResource(R.string.detail_saved)
    val removedMessage = stringResource(R.string.detail_removed)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.detail_back),
                        )
                    }
                },
                actions = {
                    if (state.content is DetailContent.Loaded) {
                        FavoriteButton(
                            isFavorite = state.isFavorite,
                            onClick = {
                                val message = if (state.isFavorite) removedMessage else savedMessage
                                viewModel.toggleFavorite()
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(message)
                                }
                            },
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when (val content = state.content) {
            DetailContent.Loading -> LoadingView(Modifier.padding(innerPadding))
            is DetailContent.Failed ->
                ErrorView(kind = content.kind, onRetry = viewModel::retry, modifier = Modifier.padding(innerPadding))
            is DetailContent.Loaded -> RecipeBody(recipe = content.recipe, innerPadding = innerPadding)
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = stringResource(
                if (isFavorite) R.string.detail_remove_favorite else R.string.detail_add_favorite,
            ),
            tint = if (isFavorite) MaterialTheme.colorScheme.primary else LocalContentColor.current,
        )
    }
}

@Composable
private fun RecipeBody(recipe: RecipeDetail, innerPadding: PaddingValues) {
    val uriHandler = LocalUriHandler.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = innerPadding.calculateTopPadding(),
            bottom = innerPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            RecipeImage(
                imageUrl = recipe.imageUrl,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(MaterialTheme.shapes.large),
            )
        }
        item {
            Column {
                Text(text = recipe.title, style = MaterialTheme.typography.headlineMedium)
                recipeMeta(recipe.readyInMinutes, recipe.servings)?.let { meta ->
                    Text(
                        text = meta,
                        modifier = Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item { SectionTitle(stringResource(R.string.detail_ingredients)) }
        if (recipe.ingredients.isEmpty()) {
            item { MissingNote(stringResource(R.string.detail_no_ingredients)) }
        } else {
            items(recipe.ingredients) { ingredient -> IngredientRow(ingredient) }
        }

        item { SectionTitle(stringResource(R.string.detail_steps)) }
        if (recipe.steps.isEmpty()) {
            item { MissingNote(stringResource(R.string.detail_no_steps)) }
        } else {
            itemsIndexed(recipe.steps) { index, step -> StepRow(number = index + 1, step = step) }
        }

        recipe.sourceUrl?.let { url ->
            item {
                OutlinedButton(
                    // Ohne Browser auf dem Gerät wirft openUri. Dann passiert schlicht nichts.
                    onClick = { runCatching { uriHandler.openUri(url) } },
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    Text(stringResource(R.string.detail_open_source))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(top = 12.dp),
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun MissingNote(note: String) {
    Text(
        text = note,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun IngredientRow(ingredient: String) {
    Row {
        Box(
            Modifier
                .padding(top = 9.dp)
                .size(6.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
        )
        Text(
            text = ingredient,
            modifier = Modifier.padding(start = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun StepRow(number: Int, step: String) {
    Row {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$number",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Text(
            text = step,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, top = 2.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
