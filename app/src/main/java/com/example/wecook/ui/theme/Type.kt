package com.example.wecook.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

private val base = Typography()
private val serif = FontFamily.Serif

// Überschriften in der Serifenschrift des Systems, eng gesetzt. Fließtext bleibt serifenlos.
internal val WeCookTypography = Typography(
    displaySmall = base.displaySmall.copy(
        fontFamily = serif,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.02).em,
    ),
    headlineLarge = base.headlineLarge.copy(fontFamily = serif, fontWeight = FontWeight.Bold, letterSpacing = (-0.015).em),
    headlineMedium = base.headlineMedium.copy(fontFamily = serif, fontWeight = FontWeight.Bold, letterSpacing = (-0.01).em),
    headlineSmall = base.headlineSmall.copy(fontFamily = serif, fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontFamily = serif, fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
    bodyLarge = base.bodyLarge.copy(lineHeight = 26.sp),
    labelMedium = base.labelMedium.copy(letterSpacing = 0.02.em),
)
