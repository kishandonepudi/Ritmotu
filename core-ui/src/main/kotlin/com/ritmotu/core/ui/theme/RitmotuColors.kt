package com.ritmotu.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Light palette, docs/03-BRAND-GUIDELINES.md §3 (D-036, gate G4); keep in sync with app res/values/colors.xml.
// Brand blue and violet are too light for text on white (3.2:1 and 4.2:1), so text and fills use the
// deeper tones of the same hues and the bright ones stay on the tile and decoration.
private const val BRAND_BLUE_ARGB = 0xFF4C8DFF
private const val BRAND_VIOLET_ARGB = 0xFF8B5CF6
private const val BRAND_INK_ARGB = 0xFF0B0E14
private const val BLUE_DEEP_ARGB = 0xFF1942A8
private const val BLUE_NIGHT_ARGB = 0xFF0B2A6E
private const val BLUE_TINT_ARGB = 0xFFDCE6FF
private const val BLUE_SOFT_ARGB = 0xFFA9C4FF
private const val VIOLET_DEEP_ARGB = 0xFF5427B3
private const val VIOLET_NIGHT_ARGB = 0xFF2E1470
private const val VIOLET_TINT_ARGB = 0xFFEDE5FF
private const val BACKGROUND_ARGB = 0xFFF6F7FB
private const val SURFACE_ARGB = 0xFFFFFFFF
private const val SURFACE_CONTAINER_ARGB = 0xFFEEF1F6
private const val SURFACE_CONTAINER_HIGH_ARGB = 0xFFE8ECF3
private const val SURFACE_VARIANT_ARGB = 0xFFE3E7EF
private const val TEXT_MUTED_ARGB = 0xFF434A58
private const val OUTLINE_ARGB = 0xFF646C7C
private const val OUTLINE_VARIANT_ARGB = 0xFFC4CAD6
private const val INK_SURFACE_ARGB = 0xFF1F2633
private const val ERROR_ARGB = 0xFF941218
private const val ERROR_TINT_ARGB = 0xFFFDE4E4
private const val ERROR_NIGHT_ARGB = 0xFF5C0A0F

/** Ritmotu colour tokens. Prefer [androidx.compose.material3.MaterialTheme.colorScheme] roles in UI code. */
object RitmotuColors {
    /** `brand_blue`: tile gradient start and decoration only. 3.2:1 on white, so never text. */
    val brandBlue = Color(BRAND_BLUE_ARGB)

    /** `brand_violet`: tile gradient end and decoration only. Never text. */
    val brandViolet = Color(BRAND_VIOLET_ARGB)

    /** `brand_ink`: body text, titles, key labels and icons. */
    val brandInk = Color(BRAND_INK_ARGB)

    /** `blue_deep`: primary fills (white label), links, connected state, focus ring. */
    val blueDeep = Color(BLUE_DEEP_ARGB)

    /** `blue_night`: text on `blue_tint`. */
    val blueNight = Color(BLUE_NIGHT_ARGB)

    /** `blue_tint`: selected rows, the current TV, primary containers. */
    val blueTint = Color(BLUE_TINT_ARGB)

    /** `blue_soft`: accent on dark snackbars. */
    val blueSoft = Color(BLUE_SOFT_ARGB)

    /** `violet_deep`: secondary fills (white label) and secondary accents. */
    val violetDeep = Color(VIOLET_DEEP_ARGB)

    /** `violet_night`: text on `violet_tint`. */
    val violetNight = Color(VIOLET_NIGHT_ARGB)

    /** `violet_tint`: secondary containers. */
    val violetTint = Color(VIOLET_TINT_ARGB)

    /** `background`: soft off-white behind every screen. */
    val background = Color(BACKGROUND_ARGB)

    /** `surface`: white cards, dialogs, buttons, widget; also the label on deep fills. */
    val surface = Color(SURFACE_ARGB)

    /** `surface_container`: sheets and grouped panels. */
    val surfaceContainer = Color(SURFACE_CONTAINER_ARGB)

    /** `surface_container_high`: raised panels and inputs. */
    val surfaceContainerHigh = Color(SURFACE_CONTAINER_HIGH_ARGB)

    /** `surface_variant`: remote keys, D-pad ring, the darkest panel that carries text. */
    val surfaceVariant = Color(SURFACE_VARIANT_ARGB)

    /** `text_muted`: secondary text and hints; still 7:1 on every light panel. */
    val textMuted = Color(TEXT_MUTED_ARGB)

    /** `outline`: the 2 dp border on every button and card. */
    val outline = Color(OUTLINE_ARGB)

    /** `outline_variant`: dividers only, never the only edge of something you can press. */
    val outlineVariant = Color(OUTLINE_VARIANT_ARGB)

    /** `ink_surface`: dark snackbars and tooltips. */
    val inkSurface = Color(INK_SURFACE_ARGB)

    /** `error`: error text, icons and fills (white label). */
    val error = Color(ERROR_ARGB)

    /** `error_tint`: error banners. */
    val errorTint = Color(ERROR_TINT_ARGB)

    /** `error_night`: text on `error_tint`. */
    val errorNight = Color(ERROR_NIGHT_ARGB)

    /** Every token Ritmotu uses, for checks that the scheme uses nothing else. */
    val all: List<Color> = listOf(
        brandBlue, brandViolet, brandInk, blueDeep, blueNight, blueTint, blueSoft, violetDeep, violetNight,
        violetTint, background, surface, surfaceContainer, surfaceContainerHigh, surfaceVariant, textMuted,
        outline, outlineVariant, inkSurface, error, errorTint, errorNight
    )
}

/*
 * Contrast (WCAG 2.x) of the pairs below; RitmotuContrastTest checks them all.
 * Text needs 7:1. Worst cases are on surface_variant: text_muted 7.2, blue_deep 7.1, violet_deep 7.3,
 * error 7.2. White on blue_deep 8.8, on violet_deep 9.1, on error 8.9. Outline 5.3 on white, 4.9 on the
 * background, 4.3 on surface_variant.
 */

/** The only scheme: light, for older eyes. Off-white background, white cards, ink text, deep-blue primary. */
internal val ritmotuColorScheme: ColorScheme = lightColorScheme(
    primary = RitmotuColors.blueDeep,
    onPrimary = RitmotuColors.surface,
    primaryContainer = RitmotuColors.blueTint,
    onPrimaryContainer = RitmotuColors.blueNight,
    inversePrimary = RitmotuColors.blueSoft,
    secondary = RitmotuColors.violetDeep,
    onSecondary = RitmotuColors.surface,
    secondaryContainer = RitmotuColors.violetTint,
    onSecondaryContainer = RitmotuColors.violetNight,
    tertiary = RitmotuColors.textMuted,
    onTertiary = RitmotuColors.surface,
    tertiaryContainer = RitmotuColors.surfaceVariant,
    onTertiaryContainer = RitmotuColors.brandInk,
    background = RitmotuColors.background,
    onBackground = RitmotuColors.brandInk,
    surface = RitmotuColors.surface,
    onSurface = RitmotuColors.brandInk,
    surfaceVariant = RitmotuColors.surfaceVariant,
    onSurfaceVariant = RitmotuColors.textMuted,
    // White tint on white surfaces: tonal elevation adds no colour cast.
    surfaceTint = RitmotuColors.surface,
    inverseSurface = RitmotuColors.inkSurface,
    inverseOnSurface = RitmotuColors.background,
    error = RitmotuColors.error,
    onError = RitmotuColors.surface,
    errorContainer = RitmotuColors.errorTint,
    onErrorContainer = RitmotuColors.errorNight,
    outline = RitmotuColors.outline,
    outlineVariant = RitmotuColors.outlineVariant,
    scrim = RitmotuColors.brandInk,
    surfaceBright = RitmotuColors.surface,
    surfaceContainer = RitmotuColors.surfaceContainer,
    surfaceContainerHigh = RitmotuColors.surfaceContainerHigh,
    surfaceContainerHighest = RitmotuColors.surfaceVariant,
    surfaceContainerLow = RitmotuColors.background,
    surfaceContainerLowest = RitmotuColors.surface,
    surfaceDim = RitmotuColors.surfaceVariant,
    primaryFixed = RitmotuColors.blueTint,
    primaryFixedDim = RitmotuColors.blueSoft,
    onPrimaryFixed = RitmotuColors.blueNight,
    onPrimaryFixedVariant = RitmotuColors.blueNight,
    secondaryFixed = RitmotuColors.violetTint,
    secondaryFixedDim = RitmotuColors.violetTint,
    onSecondaryFixed = RitmotuColors.violetNight,
    onSecondaryFixedVariant = RitmotuColors.violetNight,
    tertiaryFixed = RitmotuColors.surfaceVariant,
    tertiaryFixedDim = RitmotuColors.surfaceVariant,
    onTertiaryFixed = RitmotuColors.brandInk,
    onTertiaryFixedVariant = RitmotuColors.textMuted
)
