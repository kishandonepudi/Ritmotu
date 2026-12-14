package com.ritmotu.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

// Brand guide §3: text 7:1 (WCAG AAA, for older eyes), button borders 3:1 and 4.5:1 on the main grounds.
private const val TEXT_MIN = 7.0
private const val BORDER_MIN = 3.0
private const val BORDER_MAIN_MIN = 4.5

/**
 * The "no white on white" rule: every colour pair the app draws text or borders with, measured with the
 * WCAG 2.x formula on plain sRGB values so it does not depend on Compose's own luminance code.
 */
@RunWith(Parameterized::class)
class RitmotuContrastTest(private val name: String, private val s: ColorScheme) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun looks() = listOf(
            arrayOf("light", ritmotuColorScheme),
            arrayOf("colorful", ritmotuColorfulScheme)
        )
    }

    /** Every ground that text or a button can sit on. */
    private val grounds = mapOf(
        "surface" to s.surface,
        "background" to s.background,
        "surfaceBright" to s.surfaceBright,
        "surfaceDim" to s.surfaceDim,
        "surfaceVariant" to s.surfaceVariant,
        "surfaceContainerLowest" to s.surfaceContainerLowest,
        "surfaceContainerLow" to s.surfaceContainerLow,
        "surfaceContainer" to s.surfaceContainer,
        "surfaceContainerHigh" to s.surfaceContainerHigh,
        "surfaceContainerHighest" to s.surfaceContainerHighest
    )

    /** Roles used as text or icons straight on those grounds. */
    private val inks = mapOf(
        "onSurface" to s.onSurface,
        "onSurfaceVariant" to s.onSurfaceVariant,
        "primary" to s.primary,
        "secondary" to s.secondary,
        "tertiary" to s.tertiary,
        "error" to s.error
    )

    private val filledPairs = mapOf(
        "onBackground/background" to (s.onBackground to s.background),
        "onPrimary/primary" to (s.onPrimary to s.primary),
        "onPrimaryContainer/primaryContainer" to (s.onPrimaryContainer to s.primaryContainer),
        "onSecondary/secondary" to (s.onSecondary to s.secondary),
        "onSecondaryContainer/secondaryContainer" to (s.onSecondaryContainer to s.secondaryContainer),
        "onTertiary/tertiary" to (s.onTertiary to s.tertiary),
        "onTertiaryContainer/tertiaryContainer" to (s.onTertiaryContainer to s.tertiaryContainer),
        "onError/error" to (s.onError to s.error),
        "onErrorContainer/errorContainer" to (s.onErrorContainer to s.errorContainer),
        "error/errorContainer" to (s.error to s.errorContainer),
        "inverseOnSurface/inverseSurface" to (s.inverseOnSurface to s.inverseSurface),
        "inversePrimary/inverseSurface" to (s.inversePrimary to s.inverseSurface),
        "onPrimaryFixed/primaryFixed" to (s.onPrimaryFixed to s.primaryFixed),
        "onPrimaryFixed/primaryFixedDim" to (s.onPrimaryFixed to s.primaryFixedDim),
        "onPrimaryFixedVariant/primaryFixed" to (s.onPrimaryFixedVariant to s.primaryFixed),
        "onSecondaryFixed/secondaryFixed" to (s.onSecondaryFixed to s.secondaryFixed),
        "onSecondaryFixed/secondaryFixedDim" to (s.onSecondaryFixed to s.secondaryFixedDim),
        "onSecondaryFixedVariant/secondaryFixed" to (s.onSecondaryFixedVariant to s.secondaryFixed),
        "onTertiaryFixed/tertiaryFixed" to (s.onTertiaryFixed to s.tertiaryFixed),
        "onTertiaryFixedVariant/tertiaryFixed" to (s.onTertiaryFixedVariant to s.tertiaryFixed)
    )

    @Test
    fun textOnEveryGroundIsAtLeastSevenToOne() {
        val pairs = inks.flatMap { (ink, fg) ->
            grounds.map { (ground, bg) -> "$ink/$ground" to (fg to bg) }
        }.toMap() + filledPairs
        assertAllAtLeast(pairs, TEXT_MIN)
    }

    @Test
    fun outlineIsAClearButtonBorder() {
        assertAllAtLeast(grounds.mapValues { (_, bg) -> s.outline to bg }, BORDER_MIN)
        assertAllAtLeast(
            mapOf("surface" to (s.outline to s.surface), "background" to (s.outline to s.background)),
            BORDER_MAIN_MIN
        )
    }

    @Test
    fun formulaMatchesKnownValues() {
        assertEquals(21.0, contrast(Color.Black, Color.White), 0.01)
        assertEquals(1.0, contrast(Color.White, Color.White), 0.001)
        // Brand blue on white: the reason text uses the deeper blue.
        assertEquals(3.2, contrast(RitmotuColors.brandBlue, Color.White), 0.05)
    }

    @Test
    fun groundsAndTextAreFarApart() {
        val dark = name == "colorful"
        assertTrue("$name background", (luminance(s.background) > luminance(s.onBackground)) != dark)
        assertTrue("$name surface", (luminance(s.surface) > luminance(s.onSurface)) != dark)
    }

    private fun assertAllAtLeast(pairs: Map<String, Pair<Color, Color>>, min: Double) {
        val failures = pairs.mapNotNull { (name, pair) ->
            val ratio = contrast(pair.first, pair.second)
            if (ratio < min) "$name %.2f".format(ratio) else null
        }
        assertTrue("$name below $min:1: $failures", failures.isEmpty())
    }

    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a) + 0.05
        val lb = luminance(b) + 0.05
        return maxOf(la, lb) / minOf(la, lb)
    }

    private fun luminance(c: Color): Double {
        val argb = c.toArgb()
        val r = channel(argb shr 16 and 0xFF)
        val g = channel(argb shr 8 and 0xFF)
        val b = channel(argb and 0xFF)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun channel(value: Int): Double {
        val v = value / 255.0
        return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }
}
