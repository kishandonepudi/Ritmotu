package com.ritmotu.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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

private val HeaderButtonsMaxWidth = 560.dp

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
    val latestOnKey by rememberUpdatedState(onKey)
    val press: (RemoteKey) -> Unit = remember(haptics) {
        { key ->
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            latestOnKey(key)
        }
    }
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        // Sized from the window rather than one phone; scrolls only when a large font makes it taller.
        BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding()) {
            val layout = remember(maxWidth, maxHeight) { remoteLayout(maxWidth, maxHeight) }
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = layout.gutter, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Header(status, showRetry, onFind, onRetry, onAbout)
                if (layout.twoPane) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = KeyGap),
                        horizontalArrangement = Arrangement.spacedBy(PaneGap),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NavPad(press, touchpad, onTouchpadChange, layout.padSize, Modifier.weight(1f))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(KeyGap)) {
                            KeyPanel(press, onKeyboard, layout.keyHeight, withPad = null)
                        }
                    }
                } else {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = KeyGap),
                        verticalArrangement = Arrangement.spacedBy(KeyGap),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        KeyPanel(press, onKeyboard, layout.keyHeight) {
                            NavPad(press, touchpad, onTouchpadChange, layout.padSize)
                        }
                    }
                }
                // Part of the scrolling column, so it can never sit on top of a key.
                VersionStamp(Modifier.align(Alignment.End))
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
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            Modifier.widthIn(max = HeaderButtonsMaxWidth).fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(KeyGap)
        ) {
            val cell = Modifier.weight(1f).fillMaxHeight()
            if (showRetry) RitmotuButton("Retry", onRetry, cell, primary = true)
            RitmotuButton("TVs", onFind, cell)
            RitmotuButton(stringResource(R.string.about_open), onAbout, cell)
        }
    }
}
