package com.ritmotu.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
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

/** The Light look: off-white background, white cards, ink text, deep-blue primary. */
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

/*
 * The Colorful look (D-038), the default: deep indigo grounds with amber, lilac and mint accents. The
 * lightest ground is surface_variant (the keys), so every ink is chosen to clear 7:1 on it.
 */
private object Colorful {
    val background = Color(COLORFUL_BACKGROUND_ARGB)
    val surface = Color(COLORFUL_SURFACE_ARGB)
    val surfaceContainer = Color(COLORFUL_SURFACE_CONTAINER_ARGB)
    val surfaceContainerHigh = Color(COLORFUL_SURFACE_CONTAINER_HIGH_ARGB)
    val surfaceVariant = Color(COLORFUL_SURFACE_VARIANT_ARGB)
    val text = Color(COLORFUL_TEXT_ARGB)
    val textMuted = Color(COLORFUL_TEXT_MUTED_ARGB)
    val outline = Color(COLORFUL_OUTLINE_ARGB)
    val outlineVariant = Color(COLORFUL_OUTLINE_VARIANT_ARGB)
    val amber = Color(COLORFUL_AMBER_ARGB)
    val amberDim = Color(COLORFUL_AMBER_DIM_ARGB)
    val amberNight = Color(COLORFUL_AMBER_NIGHT_ARGB)
    val amberDeep = Color(COLORFUL_AMBER_DEEP_ARGB)
    val amberPale = Color(COLORFUL_AMBER_PALE_ARGB)
    val lilac = Color(COLORFUL_LILAC_ARGB)
    val lilacDim = Color(COLORFUL_LILAC_DIM_ARGB)
    val lilacNight = Color(COLORFUL_LILAC_NIGHT_ARGB)
    val lilacDeep = Color(COLORFUL_LILAC_DEEP_ARGB)
    val lilacPale = Color(COLORFUL_LILAC_PALE_ARGB)
    val mint = Color(COLORFUL_MINT_ARGB)
    val mintNight = Color(COLORFUL_MINT_NIGHT_ARGB)
    val rose = Color(COLORFUL_ROSE_ARGB)
    val roseNight = Color(COLORFUL_ROSE_NIGHT_ARGB)
    val roseDeep = Color(COLORFUL_ROSE_DEEP_ARGB)
    val rosePale = Color(COLORFUL_ROSE_PALE_ARGB)
    val paper = Color(COLORFUL_PAPER_ARGB)
}

/** The Colorful look: indigo grounds, white text, amber primary (Power and OK), lilac and mint accents. */
internal val ritmotuColorfulScheme: ColorScheme = darkColorScheme(
    primary = Colorful.amber,
    onPrimary = Colorful.amberNight,
    primaryContainer = Colorful.amberDeep,
    onPrimaryContainer = Colorful.amberPale,
    inversePrimary = Colorful.amberDeep,
    secondary = Colorful.lilac,
    onSecondary = Colorful.lilacNight,
    secondaryContainer = Colorful.lilacDeep,
    onSecondaryContainer = Colorful.lilacPale,
    tertiary = Colorful.mint,
    onTertiary = Colorful.mintNight,
    tertiaryContainer = Colorful.surfaceVariant,
    onTertiaryContainer = Colorful.text,
    background = Colorful.background,
    onBackground = Colorful.text,
    surface = Colorful.surface,
    onSurface = Colorful.text,
    surfaceVariant = Colorful.surfaceVariant,
    onSurfaceVariant = Colorful.textMuted,
    surfaceTint = Colorful.surface,
    inverseSurface = Colorful.paper,
    inverseOnSurface = Colorful.background,
    error = Colorful.rose,
    onError = Colorful.roseNight,
    errorContainer = Colorful.roseDeep,
    onErrorContainer = Colorful.rosePale,
    outline = Colorful.outline,
    outlineVariant = Colorful.outlineVariant,
    scrim = Color.Black,
    surfaceBright = Colorful.surfaceVariant,
    surfaceContainer = Colorful.surfaceContainer,
    surfaceContainerHigh = Colorful.surfaceContainerHigh,
    surfaceContainerHighest = Colorful.surfaceVariant,
    surfaceContainerLow = Colorful.surface,
    surfaceContainerLowest = Colorful.background,
    surfaceDim = Colorful.background,
    primaryFixed = Colorful.amber,
    primaryFixedDim = Colorful.amberDim,
    onPrimaryFixed = Colorful.amberNight,
    onPrimaryFixedVariant = Colorful.amberNight,
    secondaryFixed = Colorful.lilac,
    secondaryFixedDim = Colorful.lilacDim,
    onSecondaryFixed = Colorful.lilacNight,
    onSecondaryFixedVariant = Colorful.lilacNight,
    tertiaryFixed = Colorful.mint,
    tertiaryFixedDim = Colorful.mint,
    onTertiaryFixed = Colorful.mintNight,
    onTertiaryFixedVariant = Colorful.mintNight
)

private const val COLORFUL_BACKGROUND_ARGB = 0xFF121A3D
private const val COLORFUL_SURFACE_ARGB = 0xFF1A2452
private const val COLORFUL_SURFACE_CONTAINER_ARGB = 0xFF1F2A5E
private const val COLORFUL_SURFACE_CONTAINER_HIGH_ARGB = 0xFF243166
private const val COLORFUL_SURFACE_VARIANT_ARGB = 0xFF283573
private const val COLORFUL_TEXT_ARGB = 0xFFFFFFFF
private const val COLORFUL_TEXT_MUTED_ARGB = 0xFFDCE3FF
private const val COLORFUL_OUTLINE_ARGB = 0xFFA8B4EC
private const val COLORFUL_OUTLINE_VARIANT_ARGB = 0xFF3E4C8C
private const val COLORFUL_AMBER_ARGB = 0xFFFFD36E
private const val COLORFUL_AMBER_DIM_ARGB = 0xFFF2C04F
private const val COLORFUL_AMBER_NIGHT_ARGB = 0xFF2A1F00
private const val COLORFUL_AMBER_DEEP_ARGB = 0xFF5A4300
private const val COLORFUL_AMBER_PALE_ARGB = 0xFFFFF0C2
private const val COLORFUL_LILAC_ARGB = 0xFFDCC8FF
private const val COLORFUL_LILAC_DIM_ARGB = 0xFFCDB4FF
private const val COLORFUL_LILAC_NIGHT_ARGB = 0xFF2A0B5C
private const val COLORFUL_LILAC_DEEP_ARGB = 0xFF3F2585
private const val COLORFUL_LILAC_PALE_ARGB = 0xFFF0E6FF
private const val COLORFUL_MINT_ARGB = 0xFF7FF0D2
private const val COLORFUL_MINT_NIGHT_ARGB = 0xFF00382C
private const val COLORFUL_ROSE_ARGB = 0xFFFFC2BA
private const val COLORFUL_ROSE_NIGHT_ARGB = 0xFF5C0A0F
private const val COLORFUL_ROSE_DEEP_ARGB = 0xFF6E1A1F
private const val COLORFUL_ROSE_PALE_ARGB = 0xFFFFE1DC
private const val COLORFUL_PAPER_ARGB = 0xFFEEF1FF
