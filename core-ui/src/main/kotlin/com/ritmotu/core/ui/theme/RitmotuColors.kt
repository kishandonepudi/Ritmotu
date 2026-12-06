package com.ritmotu.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// The only nine color values in the app (docs/03-BRAND-GUIDELINES.md, D-022). Changing any of them needs gate G4.
private const val MIDNIGHT_ARGB = 0xFF0F1226
private const val CORAL_ARGB = 0xFFFF5A4E
private const val TEAL_ARGB = 0xFF19C3B1
private const val CLOUD_ARGB = 0xFFF5F6FA
private const val SLATE_ARGB = 0xFF5B6178
private const val ERROR_ARGB = 0xFFE5484D
private const val CORAL_INK_ARGB = 0xFFC8372D
private const val TEAL_INK_ARGB = 0xFF0E7A6F
private const val ERROR_INK_ARGB = 0xFFB4232A

/** Ritmotu brand color tokens. Prefer [androidx.compose.material3.MaterialTheme.colorScheme] roles in UI code. */
object RitmotuColors {
    /** `ritmotu.midnight`: dark background, primary text on light. */
    val midnight = Color(MIDNIGHT_ARGB)

    /** `ritmotu.coral`: primary actions, logo mark. */
    val coral = Color(CORAL_ARGB)

    /** `ritmotu.teal`: connected state, success. */
    val teal = Color(TEAL_ARGB)

    /** `ritmotu.cloud`: light background. */
    val cloud = Color(CLOUD_ARGB)

    /** `ritmotu.slate`: secondary text. */
    val slate = Color(SLATE_ARGB)

    /** `ritmotu.error`: errors. */
    val error = Color(ERROR_ARGB)

    /** `ritmotu.coralInk` (D-022): coral for text and icons on light backgrounds only. */
    val coralInk = Color(CORAL_INK_ARGB)

    /** `ritmotu.tealInk` (D-022): teal for text and icons on light backgrounds only. */
    val tealInk = Color(TEAL_INK_ARGB)

    /** `ritmotu.errorInk` (D-022): error for text and icons on light backgrounds only. */
    val errorInk = Color(ERROR_INK_ARGB)

    /** All nine tokens, for checks that a scheme uses nothing else. */
    val all: List<Color> = listOf(midnight, coral, teal, cloud, slate, error, coralInk, tealInk, errorInk)
}

/*
 * Contrast (WCAG 2.x) of the text pairs used below:
 * midnight/cloud 17.1, coral/midnight 6.0, teal/midnight 8.4, slate/cloud 5.7, error/midnight 4.7,
 * coralInk/cloud 4.8, tealInk/cloud 4.8, errorInk/cloud 6.0. Coral, teal and error are fill-only on light.
 */

/** Light scheme: cloud surfaces, midnight text, ink accents for text-bearing roles. */
internal val ritmotuLightColorScheme: ColorScheme = lightColorScheme(
    primary = RitmotuColors.coralInk,
    onPrimary = RitmotuColors.cloud,
    primaryContainer = RitmotuColors.coral,
    onPrimaryContainer = RitmotuColors.midnight,
    inversePrimary = RitmotuColors.coral,
    secondary = RitmotuColors.tealInk,
    onSecondary = RitmotuColors.cloud,
    secondaryContainer = RitmotuColors.teal,
    onSecondaryContainer = RitmotuColors.midnight,
    tertiary = RitmotuColors.slate,
    onTertiary = RitmotuColors.cloud,
    tertiaryContainer = RitmotuColors.slate,
    onTertiaryContainer = RitmotuColors.cloud,
    background = RitmotuColors.cloud,
    onBackground = RitmotuColors.midnight,
    surface = RitmotuColors.cloud,
    onSurface = RitmotuColors.midnight,
    surfaceVariant = RitmotuColors.cloud,
    onSurfaceVariant = RitmotuColors.slate,
    surfaceTint = RitmotuColors.cloud,
    inverseSurface = RitmotuColors.midnight,
    inverseOnSurface = RitmotuColors.cloud,
    error = RitmotuColors.errorInk,
    onError = RitmotuColors.cloud,
    errorContainer = RitmotuColors.error,
    onErrorContainer = RitmotuColors.midnight,
    outline = RitmotuColors.slate,
    outlineVariant = RitmotuColors.slate,
    scrim = RitmotuColors.midnight,
    surfaceBright = RitmotuColors.cloud,
    surfaceContainer = RitmotuColors.cloud,
    surfaceContainerHigh = RitmotuColors.cloud,
    surfaceContainerHighest = RitmotuColors.cloud,
    surfaceContainerLow = RitmotuColors.cloud,
    surfaceContainerLowest = RitmotuColors.cloud,
    surfaceDim = RitmotuColors.cloud,
    primaryFixed = RitmotuColors.coral,
    primaryFixedDim = RitmotuColors.coral,
    onPrimaryFixed = RitmotuColors.midnight,
    onPrimaryFixedVariant = RitmotuColors.midnight,
    secondaryFixed = RitmotuColors.teal,
    secondaryFixedDim = RitmotuColors.teal,
    onSecondaryFixed = RitmotuColors.midnight,
    onSecondaryFixedVariant = RitmotuColors.midnight,
    tertiaryFixed = RitmotuColors.slate,
    tertiaryFixedDim = RitmotuColors.slate,
    onTertiaryFixed = RitmotuColors.cloud,
    onTertiaryFixedVariant = RitmotuColors.cloud
)

/** Dark scheme: midnight surfaces, cloud text, coral primary actions. */
internal val ritmotuDarkColorScheme: ColorScheme = darkColorScheme(
    primary = RitmotuColors.coral,
    onPrimary = RitmotuColors.midnight,
    primaryContainer = RitmotuColors.coral,
    onPrimaryContainer = RitmotuColors.midnight,
    inversePrimary = RitmotuColors.coral,
    secondary = RitmotuColors.teal,
    onSecondary = RitmotuColors.midnight,
    secondaryContainer = RitmotuColors.teal,
    onSecondaryContainer = RitmotuColors.midnight,
    tertiary = RitmotuColors.slate,
    onTertiary = RitmotuColors.cloud,
    tertiaryContainer = RitmotuColors.slate,
    onTertiaryContainer = RitmotuColors.cloud,
    background = RitmotuColors.midnight,
    onBackground = RitmotuColors.cloud,
    surface = RitmotuColors.midnight,
    onSurface = RitmotuColors.cloud,
    surfaceVariant = RitmotuColors.midnight,
    onSurfaceVariant = RitmotuColors.cloud,
    surfaceTint = RitmotuColors.midnight,
    inverseSurface = RitmotuColors.cloud,
    inverseOnSurface = RitmotuColors.midnight,
    error = RitmotuColors.error,
    onError = RitmotuColors.midnight,
    errorContainer = RitmotuColors.error,
    onErrorContainer = RitmotuColors.midnight,
    outline = RitmotuColors.slate,
    outlineVariant = RitmotuColors.slate,
    scrim = RitmotuColors.midnight,
    surfaceBright = RitmotuColors.midnight,
    surfaceContainer = RitmotuColors.midnight,
    surfaceContainerHigh = RitmotuColors.midnight,
    surfaceContainerHighest = RitmotuColors.midnight,
    surfaceContainerLow = RitmotuColors.midnight,
    surfaceContainerLowest = RitmotuColors.midnight,
    surfaceDim = RitmotuColors.midnight,
    primaryFixed = RitmotuColors.coral,
    primaryFixedDim = RitmotuColors.coral,
    onPrimaryFixed = RitmotuColors.midnight,
    onPrimaryFixedVariant = RitmotuColors.midnight,
    secondaryFixed = RitmotuColors.teal,
    secondaryFixedDim = RitmotuColors.teal,
    onSecondaryFixed = RitmotuColors.midnight,
    onSecondaryFixedVariant = RitmotuColors.midnight,
    tertiaryFixed = RitmotuColors.slate,
    tertiaryFixedDim = RitmotuColors.slate,
    onTertiaryFixed = RitmotuColors.cloud,
    onTertiaryFixedVariant = RitmotuColors.cloud
)
