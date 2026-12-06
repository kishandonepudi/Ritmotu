package com.ritmotu.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * The Ritmotu Material 3 theme. Wrap every screen in it.
 *
 * Dynamic (wallpaper) color is off on purpose: the app always shows the brand palette.
 *
 * @param darkTheme use the dark scheme; follows the system setting by default.
 * @param content the themed UI.
 */
@Composable
fun RitmotuTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) ritmotuDarkColorScheme else ritmotuLightColorScheme,
        typography = ritmotuTypography,
        shapes = ritmotuShapes,
        content = content
    )
}
