package com.ritmotu.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * The Ritmotu Material 3 theme. Wrap every screen in it.
 *
 * Follows the [look] the user chose, not the system dark-mode setting. Dynamic (wallpaper) color is off
 * on purpose, so the checked contrast ratios always hold.
 *
 * @param look which palette to use.
 * @param content the themed UI.
 */
@Composable
fun RitmotuTheme(look: RitmotuLook = RitmotuLook.COLORFUL, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (look == RitmotuLook.LIGHT) ritmotuColorScheme else ritmotuColorfulScheme,
        typography = ritmotuTypography,
        shapes = ritmotuShapes,
        content = content
    )
}
