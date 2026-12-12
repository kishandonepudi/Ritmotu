package com.ritmotu.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * The Ritmotu Material 3 theme. Wrap every screen in it.
 *
 * Dark only, like the Freetia family, whatever the system setting. Dynamic (wallpaper) color is off on
 * purpose: the app always shows the brand palette.
 *
 * @param content the themed UI.
 */
@Composable
fun RitmotuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ritmotuColorScheme,
        typography = ritmotuTypography,
        shapes = ritmotuShapes,
        content = content
    )
}
