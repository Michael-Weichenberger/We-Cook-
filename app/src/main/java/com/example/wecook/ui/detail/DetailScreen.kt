package com.example.wecook.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wecook.R
import com.example.wecook.data.model.Ingredient
import com.example.wecook.data.model.RecipeDetail
import com.example.wecook.data.remote.MealImageSize
import com.example.wecook.data.remote.ingredientImageUrl
import com.example.wecook.data.remote.mealImageUrl
import com.example.wecook.ui.components.ErrorView
import com.example.wecook.ui.components.LoadingView
import com.example.wecook.ui.components.PhotoButton
import com.example.wecook.ui.components.RemoteImage
import com.example.wecook.ui.components.categoryLabel
import kotlinx.coroutines.launch

private val SheetOverlap = 36.dp
private val MaxPhotoHeight = 460.dp
private val TopBarHeight = 64.dp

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

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        when (val content = state.content) {
            DetailContent.Loading -> LoadingView()
            is DetailContent.Failed -> ErrorView(kind = content.kind, onRetry = viewModel::retry)
            is DetailContent.Loaded -> RecipeBody(content.recipe)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PhotoButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.detail_back),
                onClick = onBack,
            )
            if (state.content is DetailContent.Loaded) {
                PhotoButton(
                    icon = if (state.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(
                        if (state.isFavorite) R.string.detail_remove_favorite else R.string.detail_add_favorite,
                    ),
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
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
        )
    }
}

/** Das Foto steht fest, der Rezeptbogen schiebt sich beim Scrollen darüber. */
@Composable
private fun RecipeBody(recipe: RecipeDetail) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val photoHeight = maxWidth.coerceAtMost(MaxPhotoHeight)
        val background = MaterialTheme.colorScheme.background
        val scrollState = rememberScrollState()
        // Sobald der Bogen die Knöpfe erreicht, bekommt der obere Rand eine deckende Leiste.
        val barStart = with(LocalDensity.current) { (photoHeight - SheetOverlap - TopBarHeight * 2).toPx() }
        val barRange = with(LocalDensity.current) { TopBarHeight.toPx() }
        val barAlpha by remember(barStart, barRange) {
            derivedStateOf { ((scrollState.value - barStart) / barRange).coerceIn(0f, 1f) }
        }
        RemoteImage(
            url = mealImageUrl(recipe.imageUrl, MealImageSize.LARGE),
            modifier = Modifier
                .fillMaxWidth()
                .height(photoHeight),
        )
        // Hellt den oberen Rand in der Hintergrundfarbe auf, damit Uhr und Symbole der
        // Statusleiste auf jedem Foto lesbar bleiben.
        Box(
            Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(Brush.verticalGradient(listOf(background.copy(alpha = 0.7f), Color.Transparent))),
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
        ) {
            Spacer(Modifier.height(photoHeight - SheetOverlap))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = SheetOverlap, topEnd = SheetOverlap),
                color = MaterialTheme.colorScheme.background,
            ) {
                RecipeSheet(recipe)
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = barAlpha }
                .background(background)
                .statusBarsPadding()
                .height(TopBarHeight),
        )
    }
}

@Composable
private fun RecipeSheet(recipe: RecipeDetail) {
    val uriHandler = LocalUriHandler.current
    Column(
        Modifier
            .navigationBarsPadding()
            .padding(start = 24.dp, top = 28.dp, end = 24.dp, bottom = 32.dp),
    ) {
        val tags = listOfNotNull(recipe.area, recipe.category?.let { categoryLabel(it) })
        if (tags.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tags.forEach { Tag(it) }
            }
            Spacer(Modifier.height(14.dp))
        }
        Text(text = recipe.title, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            text = pluralStringResource(R.plurals.detail_ingredient_count, recipe.ingredients.size, recipe.ingredients.size) +
                " · " + pluralStringResource(R.plurals.detail_step_count, recipe.steps.size, recipe.steps.size),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SectionHeading(stringResource(R.string.detail_ingredients))
        if (recipe.ingredients.isEmpty()) {
            Hint(stringResource(R.string.detail_no_ingredients))
        } else {
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    recipe.ingredients.forEachIndexed { index, ingredient ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        IngredientRow(ingredient)
                    }
                }
            }
        }

        SectionHeading(stringResource(R.string.detail_steps))
        if (recipe.steps.isEmpty()) {
            Hint(stringResource(R.string.detail_no_steps))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
                recipe.steps.forEachIndexed { index, step -> StepRow(number = index + 1, text = step) }
            }
        }

        if (recipe.videoUrl != null || recipe.sourceUrl != null) Spacer(Modifier.height(36.dp))
        recipe.videoUrl?.let { url ->
            Button(onClick = { uriHandler.openUri(url) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.detail_open_video))
            }
            Spacer(Modifier.height(8.dp))
        }
        recipe.sourceUrl?.let { url ->
            OutlinedButton(onClick = { uriHandler.openUri(url) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.detail_open_source))
            }
        }
    }
}

@Composable
private fun Tag(text: String) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 36.dp, bottom = 14.dp),
        style = MaterialTheme.typography.headlineSmall,
    )
}

@Composable
private fun Hint(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun IngredientRow(ingredient: Ingredient) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RemoteImage(
            url = ingredientImageUrl(ingredient.name),
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(5.dp),
            contentScale = ContentScale.Fit,
        )
        Spacer(Modifier.width(14.dp))
        Text(text = ingredient.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        if (ingredient.measure.isNotEmpty()) {
            Spacer(Modifier.width(12.dp))
            Text(
                text = ingredient.measure,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun StepRow(number: Int, text: String) {
    Row {
        Text(
            text = number.toString().padStart(2, '0'),
            modifier = Modifier.width(52.dp),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = text,
            modifier = Modifier
                .weight(1f)
                .padding(top = 4.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
