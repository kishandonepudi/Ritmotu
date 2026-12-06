package com.ritmotu.core.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val EXTRA_SMALL_DP = 4
private const val SMALL_DP = 8
private const val MEDIUM_DP = 16
private const val LARGE_DP = 24
private const val EXTRA_LARGE_DP = 32
private const val MIN_TOUCH_TARGET_DP = 48

/** Spacing tokens on a 4dp grid. Use these instead of literal dp values in feature code. */
object RitmotuSpacing {
    /** 4dp. */
    val extraSmall: Dp = EXTRA_SMALL_DP.dp

    /** 8dp. */
    val small: Dp = SMALL_DP.dp

    /** 16dp: default screen and card padding. */
    val medium: Dp = MEDIUM_DP.dp

    /** 24dp. */
    val large: Dp = LARGE_DP.dp

    /** 32dp. */
    val extraLarge: Dp = EXTRA_LARGE_DP.dp

    /** 48dp: the minimum size of every touch target (accessibility). */
    val minTouchTarget: Dp = MIN_TOUCH_TARGET_DP.dp
}
