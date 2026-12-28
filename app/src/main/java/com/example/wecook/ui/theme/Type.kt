package com.example.wecook.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// Eine Schrift für alles, wie in einer gedruckten Speisekarte. Große Zeilen sind leicht
// und eng gesetzt, kleine kräftiger.
internal val AppFont: FontFamily = FontFamily.Serif

private fun style(size: Int, line: Int, weight: FontWeight, tracking: TextUnit = 0.em) = TextStyle(
    fontFamily = AppFont,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = tracking,
)

internal val WeCookTypography = Typography(
    displayLarge = style(52, 54, FontWeight.Normal, (-0.03).em),
    displayMedium = style(46, 48, FontWeight.Normal, (-0.03).em),
    displaySmall = style(40, 43, FontWeight.Normal, (-0.025).em),
    headlineLarge = style(32, 36, FontWeight.Normal, (-0.02).em),
    headlineMedium = style(27, 31, FontWeight.Normal, (-0.015).em),
    headlineSmall = style(22, 27, FontWeight.Medium, (-0.01).em),
    titleLarge = style(20, 26, FontWeight.Medium),
    titleMedium = style(17, 22, FontWeight.SemiBold),
    titleSmall = style(15, 20, FontWeight.SemiBold),
    bodyLarge = style(17, 27, FontWeight.Normal),
    bodyMedium = style(15, 23, FontWeight.Normal),
    bodySmall = style(13, 19, FontWeight.Normal),
    labelLarge = style(15, 20, FontWeight.SemiBold),
    labelMedium = style(13, 18, FontWeight.Medium),
    labelSmall = style(12, 16, FontWeight.Medium),
)
