package com.ritmotu.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ritmotu.app.BuildConfig
import com.ritmotu.app.R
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

// Brand guide §2.2: 30 dp tile, gap 40% of the tile, wordmark tracking -0.5%.
private val BrandTileSize = 30.dp
private val BrandTileGap = 12.dp
private const val WORDMARK_TRACKING_EM = -0.005f
internal val WordmarkTracking = WORDMARK_TRACKING_EM.em
private const val VERSION_STAMP_ALPHA = 0.45f

/** Test tag of the connection status line. */
internal const val STATUS_TAG = "status"

/**
 * Main remote screen. Every key gives haptic feedback and is passed to [onKey].
 * [touchpad] picks the touchpad over the D-pad; the caller keeps it across launches.
 */
@Composable
fun RemoteScreen(
    status: String,
    showRetry: Boolean,
    onFind: () -> Unit,
    onAbout: () -> Unit,
    onRetry: () -> Unit,
    onKey: (RemoteKey) -> Unit,
    onKeyboard: () -> Unit,
    touchpad: Boolean,
    onTouchpadChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val press: (RemoteKey) -> Unit = { key ->
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onKey(key)
    }
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        // Fills the screen as before; scrolls only when large fonts (up to 200%) make it taller.
        BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding()) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Header(status, showRetry, onFind, onRetry, onAbout)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val share = Modifier.weight(1f, fill = false)
                    val power = MaterialTheme.colorScheme.primaryContainer
                    PadButton("Power", "Power", { press(RemoteKey.POWER) }, share, power)
                    PadButton("Keyboard", "Keyboard", onKeyboard, share)
                    PadButton("Mute", "Mute", { press(RemoteKey.MUTE) }, share)
                }
                NavPad(press, touchpad, onTouchpadChange)
                KeyRows.forEach { KeyRow(it, press) }
                // Part of the scrolling column, so it can never sit on top of a key.
                VersionStamp(Modifier.align(Alignment.End).offset(x = 24.dp))
            }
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

/** Brand guide §7: versionName then versionCode, muted at 45% alpha, hidden from TalkBack. */
@Composable
internal fun VersionStamp(modifier: Modifier = Modifier) {
    Text(
        "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
        modifier.padding(end = 24.dp, bottom = 8.dp).clearAndSetSemantics {},
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = VERSION_STAMP_ALPHA),
        fontSize = 12.sp
    )
}

@Composable
private fun Header(status: String, showRetry: Boolean, onFind: () -> Unit, onRetry: () -> Unit, onAbout: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Decorative: TalkBack reads the wordmark next to it.
                Image(painterResource(R.drawable.ic_brand_mark), null, Modifier.size(BrandTileSize))
                Spacer(Modifier.width(BrandTileGap))
                Text(
                    "Ritmotu",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = WordmarkTracking
                )
            }
            Text(
                status,
                // Polite live region: TalkBack reads each connection change, without the decorative dot.
                Modifier.testTag(STATUS_TAG).semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = status.removePrefix("● ")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (showRetry) TextButton(onClick = onRetry) { Text("Retry") }
        }
        // About is rarely used, so a text button under Find TV keeps the header uncluttered.
        Column(horizontalAlignment = Alignment.End) {
            FilledTonalButton(onClick = onFind) { Text("Find TV") }
            TextButton(onClick = onAbout) { Text(stringResource(R.string.about_open)) }
        }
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
                modifier = Modifier.size(OkSize).align(Alignment.Center).semantics {
                    contentDescription = "OK"
                    role = Role.Button
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "OK",
                        Modifier.clearAndSetSemantics {},
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxScope.Arrow(glyph: String, label: String, alignment: Alignment, tap: () -> Unit) {
    Surface(
        onClick = tap,
        modifier = Modifier.size(ArrowSize).align(alignment).semantics {
            contentDescription = label
            role = Role.Button
        },
        shape = CircleShape,
        color = Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                glyph,
                Modifier.clearAndSetSemantics {},
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/** A remote key: the glyph shown and the name TalkBack reads. */
private class Key(val label: String, val key: RemoteKey, val spoken: String = label)

@Composable
private fun KeyRow(keys: List<Key>, press: (RemoteKey) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        keys.forEach { PadButton(it.label, it.spoken, { press(it.key) }, Modifier.weight(1f, fill = false)) }
    }
}

/** Grows with the font scale but not past its share of the row, so large text wraps instead of clipping. */
@Composable
private fun PadButton(
    label: String,
    spoken: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .sizeIn(minWidth = KeyWidth, minHeight = KeyHeight)
            .semantics {
                contentDescription = spoken
                role = Role.Button
            },
        shape = RoundedCornerShape(KeyCorner),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = container,
        contentColor = if (container == MaterialTheme.colorScheme.primaryContainer) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                Modifier.padding(horizontal = 8.dp).clearAndSetSemantics {},
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Rows below the navigation pad. Glyph keys carry a spoken name for TalkBack. */
private val KeyRows = listOf(
    listOf(Key("Back", RemoteKey.BACK), Key("Home", RemoteKey.HOME), Key("Menu", RemoteKey.MENU)),
    listOf(Key("Vol −", RemoteKey.VOL_DOWN, "Volume down"), Key("Vol +", RemoteKey.VOL_UP, "Volume up")),
    listOf(
        Key("◀◀", RemoteKey.REWIND, "Rewind"),
        Key("▶ ❚❚", RemoteKey.PLAY_PAUSE, "Play or pause"),
        Key("▶▶", RemoteKey.FAST_FORWARD, "Fast forward")
    )
)
