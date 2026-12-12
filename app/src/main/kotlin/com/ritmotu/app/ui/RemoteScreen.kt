package com.ritmotu.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.data.connection.TvPlatform

internal val DPadSize = 264.dp
private val OkSize = 104.dp
private val ArrowSize = 72.dp
private val KeyWidth = 96.dp
private val KeyHeight = 56.dp
private val KeyCorner = 20.dp

/** Main remote screen. Every key gives haptic feedback and is passed to [onKey]. */
@Composable
fun RemoteScreen(
    status: String,
    showRetry: Boolean,
    onFind: () -> Unit,
    onRetry: () -> Unit,
    onKey: (RemoteKey) -> Unit,
    onKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val press: (RemoteKey) -> Unit = { key ->
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onKey(key)
    }
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Header(status, showRetry, onFind, onRetry)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                KeyButton("Power", RemoteKey.POWER, press, MaterialTheme.colorScheme.primaryContainer)
                PadButton("Keyboard", onKeyboard)
                KeyButton("Mute", RemoteKey.MUTE, press)
            }
            NavPad(press)
            KeyRow(listOf("Back" to RemoteKey.BACK, "Home" to RemoteKey.HOME, "Menu" to RemoteKey.MENU), press)
            KeyRow(listOf("Vol −" to RemoteKey.VOL_DOWN, "Vol +" to RemoteKey.VOL_UP), press)
            KeyRow(
                listOf("◀◀" to RemoteKey.REWIND, "▶ ❚❚" to RemoteKey.PLAY_PAUSE, "▶▶" to RemoteKey.FAST_FORWARD),
                press
            )
        }
    }
}

/** Status line text for a connection state. Never includes an address. */
fun statusText(
    tvName: String?,
    state: ConnectionState,
    platform: TvPlatform? = null,
    reconnecting: Boolean = false
): String = when {
    reconnecting -> "● Reconnecting to ${tvName.orEmpty()}…"
    else -> stateText(tvName, state, platform)
}

private fun stateText(tvName: String?, state: ConnectionState, platform: TvPlatform?): String = when (state) {
    ConnectionState.Disconnected -> "● Not connected"

    ConnectionState.Connecting ->
        if (platform == TvPlatform.FIRE_TV) {
            "● Waiting for ${tvName.orEmpty()}. If the TV asks \"Allow debugging?\", choose Allow."
        } else {
            "● Connecting to ${tvName.orEmpty()}…"
        }

    ConnectionState.PairingRequired -> "● Pairing needed"

    ConnectionState.Connected -> "● Connected to ${tvName.orEmpty()}"

    is ConnectionState.Error -> "● " + errorText(tvName, state.reason, platform)
}

/** Plain-text compatibility line (Brand/Legal: product names in text only, never logos). */
private const val SUPPORTED_DEVICES = "Ritmotu works with Android TV, Google TV and Fire OS Fire TV devices."

private fun errorText(tvName: String?, reason: ConnectionError, platform: TvPlatform?): String = when {
    platform == TvPlatform.FIRE_TV && reason == ConnectionError.ACCESS_DENIED ->
        "The TV didn't allow debugging. Retry, then choose Allow on the TV."

    // F10: a refused :5555 is either ADB debugging off or a Fire TV on Vega OS, which has no ADB.
    platform == TvPlatform.FIRE_TV && reason == ConnectionError.NOT_SUPPORTED ->
        "Can't control ${tvName ?: "this TV"}. Turn on ADB debugging in the TV's Developer options, " +
            "then retry. Fire TV devices running Vega OS aren't supported."

    reason == ConnectionError.NOT_SUPPORTED ->
        "${tvName ?: "This TV"} isn't supported. $SUPPORTED_DEVICES"

    platform == TvPlatform.FIRE_TV && reason == ConnectionError.TIMEOUT ->
        "No answer from the TV. Check it's on, choose Allow if it asks, then retry."

    reason == ConnectionError.TLS_FAILURE ->
        "Couldn't set up a secure connection to ${tvName ?: "the TV"}. Retry, or pair again if it keeps failing."

    else -> "Can't reach the TV (${reason.name.lowercase().replace('_', ' ')})"
}

@Composable
private fun Header(status: String, showRetry: Boolean, onFind: () -> Unit, onRetry: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Ritmotu", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                status,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (showRetry) TextButton(onClick = onRetry) { Text("Retry") }
        }
        FilledTonalButton(onClick = onFind) { Text("Find TV") }
    }
}

@Composable
internal fun DPad(press: (RemoteKey) -> Unit) {
    Surface(
        Modifier.size(DPadSize),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(Modifier.fillMaxSize()) {
            Arrow("▲", "Up", Alignment.TopCenter) { press(RemoteKey.UP) }
            Arrow("▼", "Down", Alignment.BottomCenter) { press(RemoteKey.DOWN) }
            Arrow("◀", "Left", Alignment.CenterStart) { press(RemoteKey.LEFT) }
            Arrow("▶", "Right", Alignment.CenterEnd) { press(RemoteKey.RIGHT) }
            Surface(
                onClick = { press(RemoteKey.OK) },
                modifier = Modifier.size(OkSize).align(Alignment.Center),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("OK", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BoxScope.Arrow(glyph: String, label: String, alignment: Alignment, tap: () -> Unit) {
    Surface(
        onClick = tap,
        modifier = Modifier.size(ArrowSize).align(alignment).semantics { contentDescription = label },
        shape = CircleShape,
        color = Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(glyph, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun KeyRow(keys: List<Pair<String, RemoteKey>>, press: (RemoteKey) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        keys.forEach { (label, key) -> KeyButton(label, key, press) }
    }
}

@Composable
private fun KeyButton(
    label: String,
    key: RemoteKey,
    press: (RemoteKey) -> Unit,
    container: Color = MaterialTheme.colorScheme.surfaceVariant
) = PadButton(label, { press(key) }, container)

@Composable
private fun PadButton(label: String, onClick: () -> Unit, container: Color = MaterialTheme.colorScheme.surfaceVariant) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(width = KeyWidth, height = KeyHeight),
        shape = RoundedCornerShape(KeyCorner),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = container
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
