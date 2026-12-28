package com.example.wecook.ui.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wecook.R
import com.example.wecook.ui.components.FloatingBarClearance
import com.example.wecook.ui.components.LoadingView
import com.example.wecook.ui.components.MessageView
import com.example.wecook.ui.components.PhotoButton
import com.example.wecook.ui.components.RecipeTile
import com.example.wecook.ui.components.Wordmark
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(
    onRecipeClick: (Int) -> Unit,
    onDiscoverClick: () -> Unit,
    viewModel: FavoritesViewModel = viewModel(factory = FavoritesViewModel.Factory),
) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val undoLabel = stringResource(R.string.favorites_undo)
    val recipes = favorites
    val bottomClearance = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + FloatingBarClearance

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        when {
            recipes == null -> LoadingView()
            recipes.isEmpty() -> Column {
                Title(count = null)
                MessageView(
                    icon = Icons.Filled.FavoriteBorder,
                    title = stringResource(R.string.favorites_empty_title),
                    body = stringResource(R.string.favorites_empty_body),
                    modifier = Modifier.padding(bottom = bottomClearance),
                    actionLabel = stringResource(R.string.favorites_empty_action),
                    onAction = onDiscoverClick,
                )
            }
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = bottomClearance),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "title", span = { GridItemSpan(maxLineSpan) }) {
                    Title(count = recipes.size, modifier = Modifier.padding(horizontal = 0.dp))
                }
                items(recipes, key = { it.id }) { recipe ->
                    RecipeTile(
                        recipe = recipe,
                        onClick = { onRecipeClick(recipe.id) },
                        modifier = Modifier.animateItem(),
                    ) {
                        PhotoButton(
                            icon = Icons.Filled.Favorite,
                            contentDescription = stringResource(R.string.favorites_remove, recipe.title),
                            highlighted = true,
                            onClick = {
                                viewModel.remove(recipe.id)
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = context.getString(R.string.favorites_removed, recipe.title),
                                        actionLabel = undoLabel,
                                        duration = SnackbarDuration.Short,
                                    )
                                    if (result == SnackbarResult.ActionPerformed) viewModel.undoRemove(recipe.id)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                        )
                    }
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomClearance - 16.dp),
        )
    }
}

/** Überschrift wie auf dem Entdecken-Bildschirm. Im leeren Zustand rückt sie selbst ein. */
@Composable
private fun Title(count: Int?, modifier: Modifier = Modifier.padding(horizontal = 20.dp)) {
    Column(modifier.padding(top = 16.dp, bottom = 8.dp)) {
        Wordmark()
        Spacer(Modifier.height(28.dp))
        Text(text = stringResource(R.string.favorites_title), style = MaterialTheme.typography.displaySmall)
        if (count != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = pluralStringResource(R.plurals.recipe_count, count, count),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}
