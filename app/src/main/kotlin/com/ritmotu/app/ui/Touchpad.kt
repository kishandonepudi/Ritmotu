package com.ritmotu.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.dp
import com.ritmotu.core.data.connection.RemoteKey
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
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                "Swipe to move · Tap for OK",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** D-pad or touchpad, with a toggle; both send the same keys. */
@Composable
internal fun NavPad(press: (RemoteKey) -> Unit) {
    var touchpad by rememberSaveable { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (touchpad) {
            Touchpad(press, Modifier.size(DPadSize).testTag(TOUCHPAD_TAG))
        } else {
            DPad(press)
        }
        TextButton(
            onClick = { touchpad = !touchpad },
            modifier = Modifier.semantics { stateDescription = if (touchpad) "Touchpad on" else "D-pad on" }
        ) {
            Text(if (touchpad) "Use D-pad" else "Use touchpad")
        }
    }
}

internal const val TOUCHPAD_TAG = "touchpad"
