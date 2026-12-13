package com.ritmotu.app.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min

/** Width from which the pad and the keys sit side by side, also used in any landscape window. */
internal val TwoPaneWidth = 600.dp

private val PhoneGutter = 16.dp
private val TabletGutter = 24.dp
internal val PaneGap = 24.dp
private val MinPad = 208.dp
private val MaxPhonePad = 360.dp
private val MaxWidePad = 440.dp
private val MinKeyHeight = 64.dp
private val MaxKeyHeight = 96.dp

// Share of the screen height the pad may take, leaving room for the header and three key rows.
private const val PHONE_PAD_HEIGHT_SHARE = 0.38f
private const val WIDE_PAD_HEIGHT_SHARE = 0.6f
private const val KEY_HEIGHT_SHARE = 0.11f

/** Sizes for the remote, worked out once per window size rather than fixed for one phone. */
@Immutable
internal data class RemoteLayout(val twoPane: Boolean, val gutter: Dp, val padSize: Dp, val keyHeight: Dp)

/** [width] and [height] are the space inside the system bars. */
internal fun remoteLayout(width: Dp, height: Dp): RemoteLayout {
    val twoPane = width >= TwoPaneWidth || width > height
    val gutter = if (width >= TwoPaneWidth) TabletGutter else PhoneGutter
    val content = width - gutter * 2
    val keyHeight = (min(width, height) * KEY_HEIGHT_SHARE).coerceIn(MinKeyHeight, MaxKeyHeight)
    val padSize = if (twoPane) {
        val pane = (content - PaneGap) / 2
        min(pane, height * WIDE_PAD_HEIGHT_SHARE).coerceIn(MinPad, MaxWidePad).coerceAtMost(pane)
    } else {
        min(content, height * PHONE_PAD_HEIGHT_SHARE).coerceIn(MinPad, MaxPhonePad).coerceAtMost(content)
    }
    return RemoteLayout(twoPane, gutter, padSize, keyHeight)
}
