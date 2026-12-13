package com.ritmotu.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ritmotu.app.remote.PairingUi
import com.ritmotu.app.remote.SavedTv
import com.ritmotu.core.data.connection.ConnectionError
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv
import com.ritmotu.core.ui.component.RitmotuButton

private const val CODE_LENGTH = 6

/** Both protocols accept up to 500 characters at once. */
private const val MAX_TEXT = 500

/** What the TV picker can ask for. One holder, so the dialog keeps a short parameter list. */
class TvPickerActions(
    val onChoose: (DiscoveredTv) -> Unit,
    val onSaved: (SavedTv) -> Unit,
    val onForget: (SavedTv) -> Unit,
    val onManual: (String, TvPlatform) -> Boolean,
    val onClearAll: () -> Unit,
    val onDismiss: () -> Unit
)

/** Saved TVs (F8/F11), TVs found on the Wi-Fi (F1) and a manual IP address (F2). */
@Composable
fun TvPickerDialog(scanning: Boolean, found: List<DiscoveredTv>, saved: List<SavedTv>, actions: TvPickerActions) {
    var ip by remember { mutableStateOf("") }
    var ipError by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    if (confirmClear) {
        ClearAllDialog(onConfirm = actions.onClearAll, onCancel = { confirmClear = false })
        return
    }
    AlertDialog(
        onDismissRequest = actions.onDismiss,
        title = { Text("Find your TV") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (saved.isNotEmpty()) {
                    Text("Saved TVs", style = MaterialTheme.typography.titleSmall)
                    saved.forEach { tv -> SavedRow(tv, actions) }
                    HorizontalDivider()
                }
                if (scanning) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (found.isEmpty() && !scanning) Text("No TVs found. Make sure the TV is on the same Wi-Fi.")
                found.forEach { tv ->
                    Text(
                        "${tv.name}  ·  ${platformLabel(tv.platform)}",
                        Modifier
                            .fillMaxWidth()
                            .clickable(onClickLabel = "Connect", role = Role.Button) { actions.onChoose(tv) }
                            .padding(vertical = 12.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                HorizontalDivider()
                OutlinedTextField(
                    value = ip,
                    onValueChange = {
                        ip = it
                        ipError = false
                    },
                    label = { Text("Or enter the TV's IP address") },
                    isError = ipError,
                    supportingText = { if (ipError) Text("Enter an address like 192.168.1.20") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TvPlatform.entries.forEach { platform ->
                        OutlinedButton(onClick = { ipError = !actions.onManual(ip, platform) }) {
                            Text(platformLabel(platform))
                        }
                    }
                }
                HorizontalDivider()
                TextButton(onClick = { confirmClear = true }) { Text("Clear all data") }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = actions.onDismiss) { Text("Close") } }
    )
}

@Composable
private fun SavedRow(tv: SavedTv, actions: TvPickerActions) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "${tv.name}  ·  ${platformLabel(tv.platform)}",
            Modifier
                .weight(1f)
                .clickable(onClickLabel = "Connect", role = Role.Button) { actions.onSaved(tv) }
                .padding(vertical = 12.dp),
            style = MaterialTheme.typography.bodyLarge
        )
        TextButton(onClick = { actions.onForget(tv) }) { Text("Forget") }
    }
}

/** F11 / D-013: "Clear all" leaves no app data behind. */
@Composable
private fun ClearAllDialog(onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Clear all data?") },
        text = { Text("This removes every saved TV, pairing and key from this phone. Ritmotu will close.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Clear all") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } }
    )
}

/** Asks for the 6-character code the TV shows (F3). */
@Composable
fun PairingDialog(pairing: PairingUi, onSubmit: (String) -> Unit, onRetry: () -> Unit, onCancel: () -> Unit) {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Pair with your TV") },
        text = {
            DialogBody {
                when {
                    pairing.awaitingCode -> {
                        Text("Type the code shown on your TV.")
                        OutlinedTextField(
                            value = code,
                            onValueChange = { code = it.take(CODE_LENGTH) },
                            label = { Text("Code") },
                            isError = pairing.error != null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                keyboardType = KeyboardType.Ascii
                            )
                        )
                    }

                    pairing.error == null -> {
                        Text("Asking the TV for a code…")
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }

                    else -> {}
                }
                pairing.error?.let {
                    Text(
                        pairingErrorText(it),
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            when {
                pairing.awaitingCode ->
                    RitmotuButton("Pair", { onSubmit(code) }, primary = true, enabled = code.length == CODE_LENGTH)

                pairing.error != null -> RitmotuButton("Try again", onRetry, primary = true)
            }
        },
        dismissButton = { RitmotuButton("Cancel", onCancel) }
    )
}

private fun platformLabel(platform: TvPlatform) = when (platform) {
    TvPlatform.ANDROID_TV -> "Android TV / Google TV"
    TvPlatform.FIRE_TV -> "Fire TV"
}

private fun pairingErrorText(error: ConnectionError) = when (error) {
    ConnectionError.PAIRING_REJECTED -> "That code didn't match. Check the TV and try again."
    ConnectionError.TIMEOUT -> "The code expired. Ask the TV for a new one."
    ConnectionError.UNREACHABLE -> "Can't reach the TV. Is it on and on the same Wi-Fi?"
    else -> "Pairing didn't work. Try again."
}

/** Fire TV guided setup (F4): what to turn on before connecting, plus the required no-encryption warning. */
@Composable
fun FireTvSetupDialog(tvName: String, onContinue: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Set up $tvName") },
        text = {
            DialogBody {
                Text("1. On the TV, open Settings > My Fire TV > Developer options.")
                Text("2. Turn on ADB debugging.")
                Text("3. Tap Connect here. When the TV asks \"Allow debugging?\", choose Allow.")
                Text(
                    "Fire TV connections aren't encrypted. Use only on a home network you trust.",
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        confirmButton = { RitmotuButton("Connect", onContinue, primary = true) },
        dismissButton = { RitmotuButton("Cancel", onCancel) }
    )
}

/** Keyboard text to the TV (F7): typed here, sent in one go to the TV's focused text field. */
@Composable
fun KeyboardDialog(onSend: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Type on the TV") },
        text = {
            DialogBody {
                Text("Select a text field on the TV first, such as search.")
                Text("Fire TV accepts plain letters and numbers best.")
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(MAX_TEXT).dropLastWhile(Char::isHighSurrogate) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { if (text.isNotBlank()) onSend(text) }),
                    singleLine = true,
                    label = { Text("Text") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            RitmotuButton("Send", { onSend(text) }, primary = true, enabled = text.isNotBlank())
        },
        dismissButton = { RitmotuButton("Close", onDismiss) }
    )
}

/** Dialog text at body size; scrolls when a large font makes it taller than the screen. */
@Composable
private fun DialogBody(content: @Composable ColumnScope.() -> Unit) {
    ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
        Column(
            Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}
