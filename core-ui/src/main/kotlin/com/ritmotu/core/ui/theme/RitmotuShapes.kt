package com.ritmotu.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

private const val CORNER_EXTRA_SMALL_DP = 4
private const val CORNER_SMALL_DP = 8
private const val CORNER_MEDIUM_DP = 16
private const val CORNER_LARGE_DP = 24
private const val CORNER_EXTRA_LARGE_DP = 32

/** Rounded shapes that echo the rounded-square logo mark. */
internal val ritmotuShapes: Shapes = Shapes(
    extraSmall = RoundedCornerShape(CORNER_EXTRA_SMALL_DP.dp),
    small = RoundedCornerShape(CORNER_SMALL_DP.dp),
    medium = RoundedCornerShape(CORNER_MEDIUM_DP.dp),
    large = RoundedCornerShape(CORNER_LARGE_DP.dp),
    extraLarge = RoundedCornerShape(CORNER_EXTRA_LARGE_DP.dp)
)
