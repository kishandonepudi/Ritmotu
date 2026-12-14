package com.ritmotu.app.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import com.ritmotu.core.ui.component.MinTouchHeight

/** Width from which the pad and the keys sit side by side, also used in any landscape window. */
internal val TwoPaneWidth = 600.dp

private val PhoneGutter = 16.dp
private val TabletGutter = 24.dp
internal val PaneGap = 24.dp
internal val KeyGap = 10.dp

// Smallest pad that still fits three 64 dp keys down the middle of the D-pad.
internal val MinPad = 200.dp
private val MaxPhonePad = 360.dp
private val MaxWidePad = 440.dp

/** Key rows: Power/Keyboard/pad switch, Back/Home/Menu, volume, playback. */
internal const val KEY_ROWS = 4

// Share of the phone body the pad may take; the rest goes to the key rows, which seniors use most.
private const val PHONE_PAD_SHARE = 0.42f

/** Window-level choices, worked out once per window size rather than fixed for one phone. */
@Immutable
internal data class RemoteLayout(val twoPane: Boolean, val gutter: Dp)

/** [width] and [height] are the space inside the system bars. */
internal fun remoteLayout(width: Dp, height: Dp): RemoteLayout {
    val twoPane = width >= TwoPaneWidth || width > height
    return RemoteLayout(twoPane, if (width >= TwoPaneWidth) TabletGutter else PhoneGutter)
}

/**
 * The pad size and the height to lay the keys out in. [height] is what the header leaves; the result
 * is that height whenever 64 dp keys and the smallest pad fit in it, so the remote never scrolls on a
 * real phone. Only past that (a huge font on a tiny screen) is it taller, and the body scrolls.
 */
@Immutable
internal data class RemoteBody(val padSize: Dp, val height: Dp)

internal fun remoteBody(twoPane: Boolean, width: Dp, height: Dp): RemoteBody {
    // A dp per row of slack, so rounding to whole pixels never leaves a key just under 64 dp.
    val rows = (MinTouchHeight + 1.dp) * KEY_ROWS + KeyGap * (KEY_ROWS - 1)
    return if (twoPane) {
        val pane = (width - PaneGap) / 2
        val pad = min(min(pane, height), MaxWidePad).coerceAtLeast(MinPad)
        RemoteBody(pad, max(height, max(rows, pad)))
    } else {
        val free = height - rows - KeyGap
        val pad = min(min(width, (height - KeyGap * KEY_ROWS) * PHONE_PAD_SHARE), min(free, MaxPhonePad))
            .coerceAtLeast(MinPad)
        RemoteBody(pad, max(height, rows + KeyGap + pad))
    }
}
