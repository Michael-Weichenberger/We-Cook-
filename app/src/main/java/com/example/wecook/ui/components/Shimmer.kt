package com.example.wecook.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp

/** Platz, den die schwebende Leiste am unteren Rand verdeckt. */
val FloatingBarClearance = 104.dp

/** Füllt eine Fläche mit einem Lichtstreifen, der von links nach rechts wandert, solange Inhalt lädt. */
@Composable
fun Modifier.shimmer(): Modifier {
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    val glow = MaterialTheme.colorScheme.surfaceContainerLow
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1200, easing = LinearEasing)),
        label = "shift",
    )
    return drawBehind {
        val start = (shift * 3f - 1f) * size.width
        drawRect(
            Brush.linearGradient(
                colors = listOf(base, glow, base),
                start = Offset(start, 0f),
                end = Offset(start + size.width, size.height),
            ),
        )
    }
}
