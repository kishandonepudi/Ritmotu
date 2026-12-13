package com.ritmotu.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** Heading family (display, headline, title): system sans, no bundled fonts (brand guide §4). */
internal val headingFontFamily: FontFamily = FontFamily.SansSerif

/** UI family (body, label): system sans. */
internal val bodyFontFamily: FontFamily = FontFamily.SansSerif

private val baseline = Typography()

private fun TextStyle.sized(family: FontFamily, size: TextUnit, lineHeight: TextUnit, weight: FontWeight): TextStyle =
    copy(fontFamily = family, fontSize = size, lineHeight = lineHeight, fontWeight = weight)

/**
 * Material 3 type scale sized for older eyes (brand guide §4): body and labels at 18 sp or more, titles
 * 24-28 sp, line height about 1.4x so wrapped lines stay apart at large font scales.
 */
internal val ritmotuTypography: Typography = Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = headingFontFamily),
    displayMedium = baseline.displayMedium.copy(fontFamily = headingFontFamily),
    displaySmall = baseline.displaySmall.copy(fontFamily = headingFontFamily),
    headlineLarge = baseline.headlineLarge.sized(
        family = headingFontFamily,
        size = 34.sp,
        lineHeight = 44.sp,
        weight = FontWeight.Bold
    ),
    headlineMedium = baseline.headlineMedium.sized(
        family = headingFontFamily,
        size = 30.sp,
        lineHeight = 40.sp,
        weight = FontWeight.Bold
    ),
    headlineSmall = baseline.headlineSmall.sized(
        family = headingFontFamily,
        size = 28.sp,
        lineHeight = 36.sp,
        weight = FontWeight.Bold
    ),
    titleLarge = baseline.titleLarge.sized(
        family = headingFontFamily,
        size = 26.sp,
        lineHeight = 34.sp,
        weight = FontWeight.Bold
    ),
    titleMedium = baseline.titleMedium.sized(
        family = headingFontFamily,
        size = 20.sp,
        lineHeight = 28.sp,
        weight = FontWeight.SemiBold
    ),
    titleSmall = baseline.titleSmall.sized(
        family = headingFontFamily,
        size = 18.sp,
        lineHeight = 26.sp,
        weight = FontWeight.SemiBold
    ),
    bodyLarge = baseline.bodyLarge.sized(
        family = bodyFontFamily,
        size = 20.sp,
        lineHeight = 30.sp,
        weight = FontWeight.Normal
    ),
    bodyMedium = baseline.bodyMedium.sized(
        family = bodyFontFamily,
        size = 18.sp,
        lineHeight = 26.sp,
        weight = FontWeight.Normal
    ),
    bodySmall = baseline.bodySmall.sized(
        family = bodyFontFamily,
        size = 16.sp,
        lineHeight = 24.sp,
        weight = FontWeight.Normal
    ),
    labelLarge = baseline.labelLarge.sized(
        family = bodyFontFamily,
        size = 18.sp,
        lineHeight = 26.sp,
        weight = FontWeight.SemiBold
    ),
    labelMedium = baseline.labelMedium.sized(
        family = bodyFontFamily,
        size = 16.sp,
        lineHeight = 22.sp,
        weight = FontWeight.Medium
    ),
    labelSmall = baseline.labelSmall.sized(
        family = bodyFontFamily,
        size = 14.sp,
        lineHeight = 20.sp,
        weight = FontWeight.Medium
    )
)
