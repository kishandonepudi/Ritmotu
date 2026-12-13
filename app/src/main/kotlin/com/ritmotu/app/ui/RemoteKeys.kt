package com.ritmotu.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.ui.component.ControlBorder
import com.ritmotu.core.ui.component.MinTouchHeight
import com.ritmotu.core.ui.component.RitmotuKey

internal val KeyGap = 12.dp
private val DPadInset = 4.dp

// Arrow and OK sizes as a share of the pad, so the three keys down the middle never overlap.
private const val ARROW_SHARE = 0.28f
private const val OK_SHARE = 0.34f

/** Power, Keyboard and Mute, then [withPad] if given (the phone layout), then the other key rows. */
@Composable
internal fun KeyPanel(
    press: (RemoteKey) -> Unit,
    onKeyboard: () -> Unit,
    keyHeight: Dp,
    withPad: (@Composable () -> Unit)?
) {
    KeyRow {
        PadKey(PowerKey, press, Modifier.weight(1f).keyCell(keyHeight), primary = true)
        RitmotuKey("Keyboard", "Keyboard", onKeyboard, Modifier.weight(1f).keyCell(keyHeight))
        PadKey(MuteKey, press, Modifier.weight(1f).keyCell(keyHeight))
    }
    withPad?.invoke()
    KeyRows.forEach { keys ->
        KeyRow {
            keys.forEach { PadKey(it, press, Modifier.weight(1f).keyCell(keyHeight)) }
        }
    }
}

/** Round pad sized by the caller; arrows and OK scale with it and stay at least a touch target. */
@Composable
internal fun DPad(press: (RemoteKey) -> Unit, size: Dp, modifier: Modifier = Modifier) {
    val arrow = max(MinTouchHeight, size * ARROW_SHARE)
    val ok = max(MinTouchHeight, size * OK_SHARE)
    Surface(
        modifier.size(size),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(ControlBorder, MaterialTheme.colorScheme.outline)
    ) {
        Box(Modifier.fillMaxSize().padding(DPadInset)) {
            val arrowStyle = MaterialTheme.typography.titleLarge
            PadKey(UpKey, press, Modifier.size(arrow).align(Alignment.TopCenter), CircleShape, arrowStyle)
            PadKey(DownKey, press, Modifier.size(arrow).align(Alignment.BottomCenter), CircleShape, arrowStyle)
            PadKey(LeftKey, press, Modifier.size(arrow).align(Alignment.CenterStart), CircleShape, arrowStyle)
            PadKey(RightKey, press, Modifier.size(arrow).align(Alignment.CenterEnd), CircleShape, arrowStyle)
            PadKey(OkKey, press, Modifier.size(ok).align(Alignment.Center), CircleShape, arrowStyle, primary = true)
        }
    }
}

/** A remote key: the label shown (a word or a clear symbol) and the name TalkBack reads. */
private class Key(val label: String, val key: RemoteKey, val spoken: String = label)

@Composable
private fun PadKey(
    key: Key,
    press: (RemoteKey) -> Unit,
    modifier: Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    primary: Boolean = false
) {
    RitmotuKey(key.label, key.spoken, { press(key.key) }, modifier, primary, shape, style)
}

/** Keys share the row equally; the row takes the height of its tallest key, so wrapped labels line up. */
@Composable
private fun KeyRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(KeyGap),
        content = content
    )
}

private fun Modifier.keyCell(keyHeight: Dp): Modifier = this.heightIn(min = keyHeight).fillMaxHeight()

private val PowerKey = Key("Power", RemoteKey.POWER)
private val MuteKey = Key("Mute", RemoteKey.MUTE)
private val UpKey = Key("▲", RemoteKey.UP, "Up")
private val DownKey = Key("▼", RemoteKey.DOWN, "Down")
private val LeftKey = Key("◀", RemoteKey.LEFT, "Left")
private val RightKey = Key("▶", RemoteKey.RIGHT, "Right")
private val OkKey = Key("OK", RemoteKey.OK)

/** Rows below the navigation pad. Symbol keys carry a spoken name for TalkBack. */
private val KeyRows = listOf(
    listOf(Key("Back", RemoteKey.BACK), Key("Home", RemoteKey.HOME), Key("Menu", RemoteKey.MENU)),
    listOf(Key("Vol −", RemoteKey.VOL_DOWN, "Volume down"), Key("Vol +", RemoteKey.VOL_UP, "Volume up")),
    listOf(
        Key("◀◀", RemoteKey.REWIND, "Rewind"),
        Key("▶ ❚❚", RemoteKey.PLAY_PAUSE, "Play or pause"),
        Key("▶▶", RemoteKey.FAST_FORWARD, "Fast forward")
    )
)
