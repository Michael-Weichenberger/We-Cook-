package com.example.wecook.ui.detail

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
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
import com.example.wecook.ui.components.CopperButton
import com.example.wecook.ui.components.ErrorView
import com.example.wecook.ui.components.GlassButton
import com.example.wecook.ui.components.LoadingView
import com.example.wecook.ui.components.PhotoButton
import com.example.wecook.ui.components.RemoteImage
import com.example.wecook.ui.components.categoryLabel
import com.example.wecook.ui.components.glass
import com.example.wecook.ui.components.rim
import com.example.wecook.ui.theme.Brand
import kotlinx.coroutines.launch

private val SheetOverlap = 34.dp
private val SheetPadding = 24.dp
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
        Modifier.fillMaxSize(),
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
                    highlighted = state.isFavorite,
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
            // Der Bogen ist deckend, hat oben runde Ecken und einen Lichtrand und trägt sein eigenes Glühen.
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(SheetShape)
                    .background(background)
                    .background(
                        Brush.verticalGradient(
                            0f to Brand.Ember.copy(alpha = 0.22f),
                            0.35f to Color.Transparent,
                        ),
                    )
                    .rim(SheetShape),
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
    val colors = MaterialTheme.colorScheme
    // Abgehakte Zutaten gelten für dieses Rezept und überstehen das Drehen des Geräts.
    var checked by rememberSaveable(recipe.id) { mutableStateOf(listOf<Int>()) }

    Column(Modifier.navigationBarsPadding()) {
        Column(Modifier.padding(start = SheetPadding, top = 28.dp, end = SheetPadding, bottom = 28.dp)) {
            val origin = listOfNotNull(recipe.area, recipe.category?.let { categoryLabel(it) }).joinToString(" · ")
            if (origin.isNotEmpty()) {
                Text(text = origin, style = MaterialTheme.typography.labelLarge, color = colors.tertiary)
                Spacer(Modifier.height(10.dp))
            }
            Text(text = recipe.title, style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(12.dp))
            Text(
                text = pluralStringResource(R.plurals.detail_ingredient_count, recipe.ingredients.size, recipe.ingredients.size) +
                    " · " + pluralStringResource(R.plurals.detail_step_count, recipe.steps.size, recipe.steps.size),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
        }
        Column(Modifier.padding(start = SheetPadding, top = 8.dp, end = SheetPadding, bottom = 16.dp)) {
            Text(text = stringResource(R.string.detail_ingredients), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(
                    if (recipe.ingredients.isEmpty()) R.string.detail_no_ingredients else R.string.detail_ingredients_hint,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
        if (recipe.ingredients.isNotEmpty()) {
            Column(
                Modifier
                    .padding(horizontal = CardInset)
                    .fillMaxWidth()
                    .glass(MaterialTheme.shapes.large),
            ) {
                recipe.ingredients.forEachIndexed { index, ingredient ->
                    if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 18.dp), color = Brand.Line)
                    IngredientRow(
                        ingredient = ingredient,
                        done = index in checked,
                        onToggle = { done -> checked = if (done) checked + index else checked - index },
                    )
                }
            }
        }
        Spacer(Modifier.height(28.dp))

        StepsBlock(recipe.steps)

        Column(Modifier.padding(horizontal = SheetPadding, vertical = 28.dp)) {
            recipe.videoUrl?.let { url ->
                CopperButton(
                    text = stringResource(R.string.detail_open_video),
                    onClick = { uriHandler.openUri(url) },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Filled.PlayArrow,
                )
                Spacer(Modifier.height(12.dp))
            }
            recipe.sourceUrl?.let { url ->
                GlassButton(
                    text = stringResource(R.string.detail_open_source),
                    onClick = { uriHandler.openUri(url) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private val CardInset = 16.dp
private val SheetShape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)

/** Eine Zeile der Zutatenliste. Antippen hakt sie ab. */
@Composable
private fun IngredientRow(ingredient: Ingredient, done: Boolean, onToggle: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val fade by animateFloatAsState(targetValue = if (done) 0.4f else 1f, label = "fade")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = done, role = Role.Checkbox, onValueChange = onToggle)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RemoteImage(
            url = ingredientImageUrl(ingredient.name),
            modifier = Modifier
                .size(40.dp)
                .alpha(fade)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
                .padding(5.dp),
            contentScale = ContentScale.Fit,
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = ingredient.name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = if (done) colors.onSurfaceVariant else colors.onSurface,
            textDecoration = if (done) TextDecoration.LineThrough else null,
        )
        if (ingredient.measure.isNotEmpty()) {
            Spacer(Modifier.width(12.dp))
            Text(
                text = ingredient.measure,
                modifier = Modifier.alpha(fade),
                style = MaterialTheme.typography.labelLarge,
                color = colors.tertiary,
            )
        }
    }
}

/** Die Zubereitung steht auf einer eigenen Glasfläche, die Schrittnummern leuchten in Kupfer. */
@Composable
private fun StepsBlock(steps: List<String>) {
    Box(
        Modifier
            .padding(horizontal = CardInset)
            .fillMaxWidth()
            .glass(MaterialTheme.shapes.extraLarge, strength = 0.8f),
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 28.dp)) {
            Text(text = stringResource(R.string.detail_steps), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            if (steps.isEmpty()) {
                Text(text = stringResource(R.string.detail_no_steps), style = MaterialTheme.typography.bodyLarge)
            }
            steps.forEachIndexed { index, step ->
                HorizontalDivider(color = Brand.Line)
                Row(Modifier.padding(vertical = 18.dp)) {
                    Text(
                        text = (index + 1).toString(),
                        modifier = Modifier.width(40.dp),
                        style = MaterialTheme.typography.headlineMedium.copy(brush = Brand.CopperBrush),
                    )
                    Text(
                        text = step,
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 3.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
}
