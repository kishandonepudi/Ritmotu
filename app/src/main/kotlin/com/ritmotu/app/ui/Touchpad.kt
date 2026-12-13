package com.ritmotu.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.ui.component.ControlBorder
import com.ritmotu.core.ui.component.MinKeyLabelSize
import com.ritmotu.core.ui.component.RitmotuButton
import kotlin.math.abs

/** Shortest finger travel that counts as a swipe; anything shorter is a tap. */
val MinSwipeDistance = 32.dp

private val TouchpadCorner = 32.dp

/**
 * Maps one finished gesture to a single key. Movement shorter than [minSwipePx] is a tap (OK);
 * otherwise the dominant axis wins and a tie goes to the horizontal axis.
 */
fun touchpadKey(dx: Float, dy: Float, minSwipePx: Float): RemoteKey = when {
    abs(dx) < minSwipePx && abs(dy) < minSwipePx -> RemoteKey.OK
    abs(dx) >= abs(dy) -> if (dx > 0) RemoteKey.RIGHT else RemoteKey.LEFT
    else -> if (dy > 0) RemoteKey.DOWN else RemoteKey.UP
}

/** Swipe surface: one D-pad key per swipe, tap for OK. TalkBack gets click and direction actions. */
@Composable
fun Touchpad(press: (RemoteKey) -> Unit, modifier: Modifier = Modifier) {
    val minSwipePx = with(LocalDensity.current) { MinSwipeDistance.toPx() }
    val onKey = rememberUpdatedState(press)
    Surface(
        modifier
            .clearAndSetSemantics {
                contentDescription = "Touchpad. Swipe to move, tap to select"
                onClick(label = "Select") {
                    onKey.value(RemoteKey.OK)
                    true
                }
                customActions = listOf(
                    "Up" to RemoteKey.UP,
                    "Down" to RemoteKey.DOWN,
                    "Left" to RemoteKey.LEFT,
                    "Right" to RemoteKey.RIGHT
                ).map { (label, key) ->
                    CustomAccessibilityAction(label) {
                        onKey.value(key)
                        true
                    }
                }
            }
            .pointerInput(minSwipePx) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var last: Offset = down.position
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        // Cancelled, removed or claimed by another handler: send nothing.
                        if (change == null || change.isConsumed) return@awaitEachGesture
                        last = change.position
                        change.consume()
                    } while (change.pressed)
                    val delta = last - down.position
                    onKey.value(touchpadKey(delta.x, delta.y, minSwipePx))
                }
            },
        shape = RoundedCornerShape(TouchpadCorner),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(ControlBorder, MaterialTheme.colorScheme.outline)
    ) {
        Box(Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
            val color = MaterialTheme.colorScheme.onSurface
            val style = MaterialTheme.typography.bodyLarge.merge(TextStyle(textAlign = TextAlign.Center))
            val max = if (style.fontSize.isSp && style.fontSize > MinKeyLabelSize) style.fontSize else MinKeyLabelSize
            // Shrinks on a small pad with a big font rather than spilling past the border.
            BasicText(
                "Swipe to move. Tap for OK.",
                style = style,
                color = { color },
                autoSize = TextAutoSize.StepBased(minFontSize = MinKeyLabelSize, maxFontSize = max)
            )
        }
    }
}

/** D-pad or touchpad, with a toggle; both send the same keys. The caller owns and persists [touchpad]. */
@Composable
internal fun NavPad(
    press: (RemoteKey) -> Unit,
    touchpad: Boolean,
    onTouchpadChange: (Boolean) -> Unit,
    padSize: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (touchpad) {
            Touchpad(press, Modifier.size(padSize).testTag(TOUCHPAD_TAG))
        } else {
            DPad(press, padSize)
        }
        RitmotuButton(
            if (touchpad) "Use D-pad" else "Use touchpad",
            onClick = { onTouchpadChange(!touchpad) },
            modifier = Modifier.semantics { stateDescription = if (touchpad) "Touchpad on" else "D-pad on" }
        )
    }
}

internal const val TOUCHPAD_TAG = "touchpad"
