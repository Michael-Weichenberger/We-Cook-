package com.example.wecook.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Hell wie ein Tisch in der Trattoria: Leinen, Olivgrün, Tomate.
// Dunkel wie ein Wirtshaus bei Kerzenlicht: fast schwarzes Holz, Pergament, Kerzengelb.

private val Linen = Color(0xFFF3EEE2)
private val LinenBright = Color(0xFFFBF8EF)
private val Ink = Color(0xFF2B2A1C)
private val Olive = Color(0xFF4A5527)
private val OliveDeep = Color(0xFF3A421F)
private val Tomato = Color(0xFFA8431F)

private val Wood = Color(0xFF150E09)
private val WoodLight = Color(0xFF22170F)
private val Parchment = Color(0xFFEFE4CF)
private val Candle = Color(0xFFE3A548)
private val CandleInk = Color(0xFF1A110A)

internal val LightColors = lightColorScheme(
    primary = Olive,
    onPrimary = LinenBright,
    primaryContainer = Color(0xFFDDE3C4),
    onPrimaryContainer = Color(0xFF1C220B),
    secondary = Olive,
    onSecondary = LinenBright,
    secondaryContainer = Color(0xFFE6DFCE),
    onSecondaryContainer = Ink,
    tertiary = Tomato,
    onTertiary = LinenBright,
    tertiaryContainer = Color(0xFFF3D9CC),
    onTertiaryContainer = Color(0xFF3A1404),
    background = Linen,
    onBackground = Ink,
    surface = Linen,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE6DFCE),
    onSurfaceVariant = Color(0xFF62604A),
    surfaceContainerLowest = Color(0xFFFFFDF7),
    surfaceContainerLow = Color(0xFFFFFDF7),
    surfaceContainer = Color(0xFFECE6D7),
    surfaceContainerHigh = Color(0xFFE6DFCE),
    surfaceContainerHighest = Color(0xFFDFD8C5),
    outline = Color(0xFF8F8C7F),
    outlineVariant = Color(0xFFD1CDC0),
    inverseSurface = Ink,
    inverseOnSurface = Linen,
    inversePrimary = Color(0xFFC9D69A),
    error = Color(0xFF9A2A1A),
)

internal val DarkColors = darkColorScheme(
    primary = Candle,
    onPrimary = CandleInk,
    primaryContainer = Color(0xFF4A3410),
    onPrimaryContainer = Color(0xFFF6DFB2),
    secondary = Candle,
    onSecondary = CandleInk,
    secondaryContainer = WoodLight,
    onSecondaryContainer = Parchment,
    tertiary = Candle,
    onTertiary = CandleInk,
    tertiaryContainer = Color(0xFF4A3410),
    onTertiaryContainer = Color(0xFFF6DFB2),
    background = Wood,
    onBackground = Parchment,
    surface = Wood,
    onSurface = Parchment,
    surfaceVariant = WoodLight,
    onSurfaceVariant = Color(0xFFC2B295),
    surfaceContainerLowest = Color(0xFF0D0805),
    surfaceContainerLow = WoodLight,
    surfaceContainer = Color(0xFF261A11),
    surfaceContainerHigh = Color(0xFF2C1F15),
    surfaceContainerHighest = Color(0xFF35271B),
    outline = Color(0xFF82796C),
    outlineVariant = Color(0xFF3C342D),
    inverseSurface = Parchment,
    inverseOnSurface = Wood,
    inversePrimary = Color(0xFF7A5410),
    error = Color(0xFFFFB4A3),
)

/** Farben für den Farbblock und die schwebende Leiste, die es im Material-Schema nicht gibt. */
@Immutable
data class AccentColors(
    val block: Color,
    val onBlock: Color,
    val blockAccent: Color,
    val bar: Color,
    val onBar: Color,
    val barSelected: Color,
    val onBarSelected: Color,
)

internal val LightAccents = AccentColors(
    block = Olive,
    onBlock = LinenBright,
    blockAccent = Color(0xFFE8D79B),
    bar = OliveDeep,
    onBar = LinenBright,
    barSelected = LinenBright,
    onBarSelected = OliveDeep,
)

internal val DarkAccents = AccentColors(
    block = WoodLight,
    onBlock = Parchment,
    blockAccent = Candle,
    bar = Color(0xFF2C1F15),
    onBar = Parchment,
    barSelected = Candle,
    onBarSelected = CandleInk,
)
