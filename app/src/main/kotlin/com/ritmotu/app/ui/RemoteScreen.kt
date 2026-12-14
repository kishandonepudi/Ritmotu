package com.ritmotu.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ritmotu.app.BuildConfig
import com.ritmotu.app.R
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.ConnectionState
import com.ritmotu.core.data.connection.RemoteKey
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.ui.component.RitmotuButton
import com.ritmotu.core.ui.component.RitmotuButtonRow
import com.ritmotu.core.ui.component.RowButton

private val HeaderButtonsMaxWidth = 560.dp

// Brand guide §2.2: 30 dp tile, gap 40% of the tile, wordmark tracking -0.5%.
private val BrandTileSize = 30.dp
private val BrandTileGap = 12.dp
private const val WORDMARK_TRACKING_EM = -0.005f
internal val WordmarkTracking = WORDMARK_TRACKING_EM.em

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
    val latestOnKey by rememberUpdatedState(onKey)
    val press: (RemoteKey) -> Unit = remember(haptics) {
        { key ->
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            latestOnKey(key)
        }
    }
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding()) {
            val layout = remember(maxWidth, maxHeight) { remoteLayout(maxWidth, maxHeight) }
            Column(
                Modifier.fillMaxSize().padding(horizontal = layout.gutter, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Header(status, showRetry, onFind, onRetry, onAbout, wide = layout.twoPane)
                // The keys get whatever the header leaves, so the remote fits the screen without scrolling.
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val body = remoteBody(layout.twoPane, maxWidth, maxHeight)
                    Column(Modifier.verticalScroll(rememberScrollState()).height(body.height)) {
                        if (layout.twoPane) {
                            Row(
                                Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(PaneGap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    NavPad(press, touchpad, body.padSize)
                                }
                                Column(Modifier.weight(1f).fillMaxHeight(), Arrangement.spacedBy(KeyGap)) {
                                    KeyPanel(press, onKeyboard, touchpad, onTouchpadChange, withPad = null)
                                }
                            }
                        } else {
                            Column(
                                Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(KeyGap),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                KeyPanel(press, onKeyboard, touchpad, onTouchpadChange) {
                                    NavPad(press, touchpad, body.padSize)
                                }
                            }
                        }
                    }
                }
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

/** Brand guide §7: versionName then versionCode in muted text, hidden from TalkBack. */
@Composable
internal fun VersionStamp(modifier: Modifier = Modifier) {
    Text(
        "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
        modifier.clearAndSetSemantics {},
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium
    )
}

/** Wordmark, status and buttons; one row on wide windows, so a landscape phone keeps its height for keys. */
@Suppress("LongParameterList")
@Composable
private fun Header(
    status: String,
    showRetry: Boolean,
    onFind: () -> Unit,
    onRetry: () -> Unit,
    onAbout: () -> Unit,
    wide: Boolean
) {
    val buttons = listOfNotNull(
        RowButton("Retry", onRetry, primary = true).takeIf { showRetry },
        RowButton("TVs", onFind),
        RowButton(stringResource(R.string.about_open), onAbout)
    )
    if (wide) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Wordmark()
                    Spacer(Modifier.width(16.dp))
                    VersionStamp()
                }
                StatusLine(status)
            }
            RitmotuButtonRow(buttons, Modifier.weight(1f).widthIn(max = HeaderButtonsMaxWidth))
        }
    } else {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Wordmark()
                Spacer(Modifier.weight(1f))
                VersionStamp()
            }
            StatusLine(status)
            RitmotuButtonRow(buttons, Modifier.widthIn(max = HeaderButtonsMaxWidth))
        }
    }
}

@Composable
private fun Wordmark() {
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
}

@Composable
private fun StatusLine(status: String, modifier: Modifier = Modifier) {
    Text(
        status,
        // Polite live region: TalkBack reads each connection change, without the decorative dot.
        modifier.testTag(STATUS_TAG).semantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = status.removePrefix("● ")
        },
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface
    )
}
