package com.ritmotu.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * The Ritmotu Material 3 theme. Wrap every screen in it.
 *
 * Light only, whatever the system dark-mode setting (D-036): dark text on white and off-white, sized for
 * older eyes. Dynamic (wallpaper) color is off on purpose, so the checked contrast ratios always hold.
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
