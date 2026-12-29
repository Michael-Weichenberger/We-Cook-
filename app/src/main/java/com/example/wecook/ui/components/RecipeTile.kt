package com.example.wecook.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.wecook.R
import com.example.wecook.data.model.RecipeSummary
import com.example.wecook.data.remote.MealImageSize
import com.example.wecook.data.remote.mealImageUrl
import com.example.wecook.ui.theme.Brand

/** Foto, das weich einblendet. Solange es lädt oder wenn es fehlt, steht dort eine ruhige Fläche. */
@Composable
fun RemoteImage(
    url: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceContainerHigh)
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current).data(url).crossfade(true).build(),
        contentDescription = null,
        modifier = modifier,
        placeholder = placeholder,
        error = placeholder,
        fallback = placeholder,
        contentScale = contentScale,
    )
}

/** Deutscher Name einer Kategorie von TheMealDB. Unbekannte Kategorien behalten ihren Namen. */
@Composable
fun categoryLabel(name: String): String {
    @StringRes val label = when (name) {
        "Beef" -> R.string.category_beef
        "Chicken" -> R.string.category_chicken
        "Dessert" -> R.string.category_dessert
        "Lamb" -> R.string.category_lamb
        "Miscellaneous" -> R.string.category_miscellaneous
        "Pasta" -> R.string.category_pasta
        "Pork" -> R.string.category_pork
        "Seafood" -> R.string.category_seafood
        "Side" -> R.string.category_side
        "Starter" -> R.string.category_starter
        "Vegan" -> R.string.category_vegan
        "Vegetarian" -> R.string.category_vegetarian
        "Breakfast" -> R.string.category_breakfast
        "Goat" -> R.string.category_goat
        else -> return name
    }
    return stringResource(label)
}

/** "Thai · Hähnchen" oder null, wenn beides fehlt. */
@Composable
fun recipeOrigin(area: String?, category: String?): String? =
    listOfNotNull(area, category?.let { categoryLabel(it) }).joinToString(" · ").ifEmpty { null }

/** Runder Knopf, der auf einem Foto liegt. */
@Composable
fun PhotoButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    // Das Symbol springt kurz auf, wenn der Knopf seinen Zustand wechselt.
    val scale by animateFloatAsState(
        targetValue = if (highlighted) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.35f, stiffness = 380f),
        label = "icon",
    )
    Surface(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        shape = CircleShape,
        color = Color(0x8C0E0805),
        contentColor = if (highlighted) Brand.Copper else Color.White,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = contentDescription,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }
    }
}

/**
 * Rezept in einem Raster: großes Foto, darunter Name und Herkunft.
 * [overlay] legt zum Beispiel einen Knopf auf das Foto.
 */
@Composable
fun RecipeTile(
    recipe: RecipeSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    photoAspectRatio: Float = 0.8f,
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(photoAspectRatio)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .rim(MaterialTheme.shapes.medium),
        ) {
            RemoteImage(
                url = mealImageUrl(recipe.imageUrl, MealImageSize.MEDIUM),
                modifier = Modifier.matchParentSize(),
            )
            overlay()
        }
        Column(Modifier.padding(start = 4.dp, top = 12.dp, end = 4.dp, bottom = 6.dp)) {
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            recipeOrigin(recipe.area, recipe.category)?.let { origin ->
                Text(
                    text = origin,
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Der Name der App in zwei Farben, wie ein Schriftzug über der Tür. */
@Composable
fun Wordmark(modifier: Modifier = Modifier) {
    val name = stringResource(R.string.app_name)
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(brush = Brand.CopperBrush)) { append(name.take(2)) }
            append(name.drop(2))
        },
        modifier = modifier,
        style = MaterialTheme.typography.titleLarge,
    )
}
