package com.example.wecook.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Fotos und Karten sind großzügig gerundet, Knöpfe und Felder ganz rund.
private val WeCookShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Die App hat ein einziges, dunkles Erscheinungsbild, unabhängig von der Einstellung des Geräts. */
@Composable
fun WeCookTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NightColors,
        typography = WeCookTypography,
        shapes = WeCookShapes,
        content = content,
    )
}
