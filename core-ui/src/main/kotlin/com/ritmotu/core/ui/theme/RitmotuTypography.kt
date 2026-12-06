package com.ritmotu.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily

// TODO(RIT-004) Bundle Plus Jakarta Sans (headings) and Inter (UI) as res/font files with their OFL.txt
//  license files and list them in THIRD_PARTY_NOTICES.md. Until then both use the system sans-serif.

/** Heading family (display, headline, title). Brand font: Plus Jakarta Sans. */
internal val headingFontFamily: FontFamily = FontFamily.SansSerif

/** UI family (body, label). Brand font: Inter. */
internal val bodyFontFamily: FontFamily = FontFamily.SansSerif

private val baseline = Typography()

/** Material 3 type scale with the Ritmotu font families. */
internal val ritmotuTypography: Typography = Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = headingFontFamily),
    displayMedium = baseline.displayMedium.copy(fontFamily = headingFontFamily),
    displaySmall = baseline.displaySmall.copy(fontFamily = headingFontFamily),
    headlineLarge = baseline.headlineLarge.copy(fontFamily = headingFontFamily),
    headlineMedium = baseline.headlineMedium.copy(fontFamily = headingFontFamily),
    headlineSmall = baseline.headlineSmall.copy(fontFamily = headingFontFamily),
    titleLarge = baseline.titleLarge.copy(fontFamily = headingFontFamily),
    titleMedium = baseline.titleMedium.copy(fontFamily = headingFontFamily),
    titleSmall = baseline.titleSmall.copy(fontFamily = headingFontFamily),
    bodyLarge = baseline.bodyLarge.copy(fontFamily = bodyFontFamily),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = bodyFontFamily),
    bodySmall = baseline.bodySmall.copy(fontFamily = bodyFontFamily),
    labelLarge = baseline.labelLarge.copy(fontFamily = bodyFontFamily),
    labelMedium = baseline.labelMedium.copy(fontFamily = bodyFontFamily),
    labelSmall = baseline.labelSmall.copy(fontFamily = bodyFontFamily)
)
