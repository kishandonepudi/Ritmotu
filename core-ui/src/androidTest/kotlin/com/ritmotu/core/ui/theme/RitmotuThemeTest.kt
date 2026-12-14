package com.ritmotu.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val WCAG_AA_TEXT = 4.5f
private const val LUMINANCE_OFFSET = 0.05f

// ColorScheme has 36 base Color roles (+12 fixed roles); fewer means the reflection lookup broke.
private const val MIN_COLOR_ROLES = 36

@RunWith(AndroidJUnit4::class)
class RitmotuThemeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun lightLookProvidesLightScheme() {
        var scheme: ColorScheme? = null
        composeRule.setContent {
            RitmotuTheme(RitmotuLook.LIGHT) { scheme = MaterialTheme.colorScheme }
        }
        composeRule.waitForIdle()

        assertEquals(RitmotuColors.background, scheme?.background)
        assertEquals(RitmotuColors.brandInk, scheme?.onBackground)
        assertEquals(RitmotuColors.surface, scheme?.surface)
        // Brand guide §3: brand_blue is too light for text, so primary is the deeper blue with white labels.
        assertEquals(RitmotuColors.blueDeep, scheme?.primary)
        assertEquals(RitmotuColors.surface, scheme?.onPrimary)
        assertEquals(RitmotuColors.outline, scheme?.outline)
        assertEquals(RitmotuColors.surfaceVariant, scheme?.surfaceVariant)
        assertEquals(RitmotuColors.textMuted, scheme?.onSurfaceVariant)
    }

    @Test
    fun colorfulIsTheDefaultLook() {
        var scheme: ColorScheme? = null
        composeRule.setContent {
            RitmotuTheme { scheme = MaterialTheme.colorScheme }
        }
        composeRule.waitForIdle()
        assertEquals(ritmotuColorfulScheme.background, scheme?.background)
        assertEquals(ritmotuColorfulScheme.primary, scheme?.primary)
    }

    @Test
    fun textPairsMeetWcagAa() {
        val pairs = textPairs(ritmotuColorScheme) + accentTextPairs(ritmotuColorScheme)
        pairs.forEach { (role, pair) ->
            val ratio = contrast(pair.first, pair.second)
            assertTrue("$role contrast $ratio < $WCAG_AA_TEXT", ratio >= WCAG_AA_TEXT)
        }
    }

    @Test
    fun everySchemeRoleIsABrandToken() {
        val tokens = RitmotuColors.all.map { it.value.toLong() }
        val roles = colorRoles(ritmotuColorScheme)
        assertTrue("only ${roles.size} color roles found", roles.size >= MIN_COLOR_ROLES)
        roles.forEach { (role, value) ->
            assertTrue("$role is not a brand token", value in tokens)
        }
    }

    /**
     * Every Color role of [ColorScheme]. Color is an inline class, so its getters return the packed
     * Long value and carry a mangled name such as `getPrimary-0d7_KjU`.
     */
    private fun colorRoles(s: ColorScheme): Map<String, Long> = ColorScheme::class.java.methods
        .filter { it.name.startsWith("get") && it.parameterCount == 0 }
        .filter { it.returnType == Long::class.javaPrimitiveType }
        .associate { it.name.substringBefore('-') to it.invoke(s) as Long }

    /** Accent roles used as text or icons directly on backgrounds, cards and keys. */
    private fun accentTextPairs(s: ColorScheme): Map<String, Pair<Color, Color>> = mapOf(
        "primary/surface" to (s.primary to s.surface),
        "primary/surfaceContainerHigh" to (s.primary to s.surfaceContainerHigh),
        "primary/surfaceVariant" to (s.primary to s.surfaceVariant),
        "error/surface" to (s.error to s.surface),
        "error/surfaceContainerHigh" to (s.error to s.surfaceContainerHigh)
    )

    private fun textPairs(s: ColorScheme): Map<String, Pair<Color, Color>> = mapOf(
        "onPrimary" to (s.onPrimary to s.primary),
        "onPrimaryContainer" to (s.onPrimaryContainer to s.primaryContainer),
        "onSecondary" to (s.onSecondary to s.secondary),
        "onSecondaryContainer" to (s.onSecondaryContainer to s.secondaryContainer),
        "onTertiary" to (s.onTertiary to s.tertiary),
        "onTertiaryContainer" to (s.onTertiaryContainer to s.tertiaryContainer),
        "onBackground" to (s.onBackground to s.background),
        "onSurface" to (s.onSurface to s.surface),
        "onSurfaceVariant/surface" to (s.onSurfaceVariant to s.surface),
        "onSurfaceVariant/surfaceVariant" to (s.onSurfaceVariant to s.surfaceVariant),
        "onSurface/surfaceContainerHighest" to (s.onSurface to s.surfaceContainerHighest),
        "inverseOnSurface" to (s.inverseOnSurface to s.inverseSurface),
        "onError" to (s.onError to s.error),
        "onErrorContainer" to (s.onErrorContainer to s.errorContainer)
    )

    private fun contrast(a: Color, b: Color): Float {
        val la = a.luminance() + LUMINANCE_OFFSET
        val lb = b.luminance() + LUMINANCE_OFFSET
        return maxOf(la, lb) / minOf(la, lb)
    }
}
