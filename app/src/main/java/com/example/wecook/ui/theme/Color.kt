package com.example.wecook.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Das Bild: eine Küche am späten Abend. Fast schwarzes Espressobraun, darin das Glühen
// von Kupfer und Glut, Flächen aus rauchigem Glas. Die App hat nur dieses eine Gesicht.

/** Farben und Verläufe, die es im Material-Schema nicht gibt. */
object Brand {
    val Night = Color(0xFF100906)
    val NightRaised = Color(0xFF1C120C)
    val Text = Color(0xFFF7ECDD)
    val TextSoft = Color(0xFFC9B8A3)
    val Copper = Color(0xFFEDA970)
    val CopperTop = Color(0xFFF8CB93)
    val CopperBottom = Color(0xFFC96A36)
    val OnCopper = Color(0xFF2A1206)
    val Ember = Color(0xFFB4421C)
    val Herb = Color(0xFF55632A)
    val Line = Color(0x26FFFFFF)

    /** Der Kupferverlauf der Knöpfe und der betonten Wörter. */
    val CopperBrush: Brush = Brush.linearGradient(
        colors = listOf(CopperTop, CopperBottom),
        start = Offset.Zero,
        end = Offset.Infinite,
    )
}

internal val NightColors = darkColorScheme(
    primary = Brand.Copper,
    onPrimary = Brand.OnCopper,
    primaryContainer = Color(0xFF4A2A14),
    onPrimaryContainer = Color(0xFFF8DDBF),
    secondary = Brand.Copper,
    onSecondary = Brand.OnCopper,
    secondaryContainer = Brand.NightRaised,
    onSecondaryContainer = Brand.Text,
    tertiary = Brand.Copper,
    onTertiary = Brand.OnCopper,
    tertiaryContainer = Color(0xFF4A2A14),
    onTertiaryContainer = Color(0xFFF8DDBF),
    background = Brand.Night,
    onBackground = Brand.Text,
    surface = Brand.Night,
    onSurface = Brand.Text,
    surfaceVariant = Brand.NightRaised,
    onSurfaceVariant = Brand.TextSoft,
    surfaceContainerLowest = Color(0xFF0A0503),
    surfaceContainerLow = Color(0xFF2A1C13),
    surfaceContainer = Color(0xFF21160F),
    surfaceContainerHigh = Color(0xFF1F140D),
    surfaceContainerHighest = Color(0xFF33241A),
    outline = Color(0xFF8A7B6C),
    outlineVariant = Color(0xFF3A2D23),
    inverseSurface = Brand.Text,
    inverseOnSurface = Brand.Night,
    inversePrimary = Color(0xFF8A4A1E),
    error = Color(0xFFFFB4A3),
)
