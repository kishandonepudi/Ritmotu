package com.ritmotu.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

// Freetia brand tokens (docs/03-BRAND-GUIDELINES.md §3); keep in sync with app res/values/colors.xml (gate G4).
// live_red (#FF3B47) is part of the kit but not used in Ritmotu.
private const val BRAND_BLUE_ARGB = 0xFF4C8DFF
private const val BRAND_VIOLET_ARGB = 0xFF8B5CF6
private const val BRAND_INK_ARGB = 0xFF0B0E14
private const val SURFACE_ARGB = 0xFF161B26
private const val SURFACE_VARIANT_ARGB = 0xFF1F2633
private const val TEXT_PRIMARY_ARGB = 0xFFFFFFFF
private const val TEXT_MUTED_ARGB = 0xFF9AA3B2
private const val ERROR_ARGB = 0xFFFF5A5F

/** Freetia brand color tokens. Prefer [androidx.compose.material3.MaterialTheme.colorScheme] roles in UI code. */
object RitmotuColors {
    /** `brand_blue`: primary actions, connected state, OK key, gradient start. */
    val brandBlue = Color(BRAND_BLUE_ARGB)

    /** `brand_violet`: gradient end, ambient glow. Never a text background below 18 sp Bold. */
    val brandViolet = Color(BRAND_VIOLET_ARGB)

    /** `brand_ink`: app background; label colour on `brand_blue` fills. */
    val brandInk = Color(BRAND_INK_ARGB)

    /** `surface`: cards, dialogs, widget background. */
    val surface = Color(SURFACE_ARGB)

    /** `surface_variant`: remote keys, D-pad ring, inputs. */
    val surfaceVariant = Color(SURFACE_VARIANT_ARGB)

    /** `text_primary`: titles, key labels and icons. */
    val textPrimary = Color(TEXT_PRIMARY_ARGB)

    /** `text_muted`: secondary text and hints. */
    val textMuted = Color(TEXT_MUTED_ARGB)

    /** `error`: errors and warnings. */
    val error = Color(ERROR_ARGB)

    /** Every token Ritmotu uses, for checks that the scheme uses nothing else. */
    val all: List<Color> =
        listOf(brandBlue, brandViolet, brandInk, surface, surfaceVariant, textPrimary, textMuted, error)
}

/*
 * Contrast (WCAG 2.x) of the text pairs used below:
 * textPrimary/brandInk 19, textMuted/brandInk 7.4, textMuted/surfaceVariant 6.0,
 * brandInk/brandBlue 6.0, brandInk/error 6.3, brandInk/textMuted 7.4.
 */

/** The only scheme: dark, like the Freetia family. Ink background, surface cards, blue primary with ink labels. */
internal val ritmotuColorScheme: ColorScheme = darkColorScheme(
    primary = RitmotuColors.brandBlue,
    onPrimary = RitmotuColors.brandInk,
    primaryContainer = RitmotuColors.brandBlue,
    onPrimaryContainer = RitmotuColors.brandInk,
    inversePrimary = RitmotuColors.brandBlue,
    secondary = RitmotuColors.brandBlue,
    onSecondary = RitmotuColors.brandInk,
    secondaryContainer = RitmotuColors.surfaceVariant,
    onSecondaryContainer = RitmotuColors.textPrimary,
    tertiary = RitmotuColors.textMuted,
    onTertiary = RitmotuColors.brandInk,
    tertiaryContainer = RitmotuColors.surfaceVariant,
    onTertiaryContainer = RitmotuColors.textPrimary,
    background = RitmotuColors.brandInk,
    onBackground = RitmotuColors.textPrimary,
    surface = RitmotuColors.brandInk,
    onSurface = RitmotuColors.textPrimary,
    surfaceVariant = RitmotuColors.surfaceVariant,
    onSurfaceVariant = RitmotuColors.textMuted,
    surfaceTint = RitmotuColors.brandInk,
    inverseSurface = RitmotuColors.textPrimary,
    inverseOnSurface = RitmotuColors.brandInk,
    error = RitmotuColors.error,
    onError = RitmotuColors.brandInk,
    errorContainer = RitmotuColors.error,
    onErrorContainer = RitmotuColors.brandInk,
    outline = RitmotuColors.textMuted,
    outlineVariant = RitmotuColors.surfaceVariant,
    scrim = RitmotuColors.brandInk,
    surfaceBright = RitmotuColors.surfaceVariant,
    surfaceContainer = RitmotuColors.surface,
    surfaceContainerHigh = RitmotuColors.surface,
    surfaceContainerHighest = RitmotuColors.surfaceVariant,
    surfaceContainerLow = RitmotuColors.surface,
    surfaceContainerLowest = RitmotuColors.brandInk,
    surfaceDim = RitmotuColors.brandInk,
    primaryFixed = RitmotuColors.brandBlue,
    primaryFixedDim = RitmotuColors.brandBlue,
    onPrimaryFixed = RitmotuColors.brandInk,
    onPrimaryFixedVariant = RitmotuColors.brandInk,
    secondaryFixed = RitmotuColors.brandBlue,
    secondaryFixedDim = RitmotuColors.brandBlue,
    onSecondaryFixed = RitmotuColors.brandInk,
    onSecondaryFixedVariant = RitmotuColors.brandInk,
    tertiaryFixed = RitmotuColors.textMuted,
    tertiaryFixedDim = RitmotuColors.textMuted,
    onTertiaryFixed = RitmotuColors.brandInk,
    onTertiaryFixedVariant = RitmotuColors.brandInk
)
