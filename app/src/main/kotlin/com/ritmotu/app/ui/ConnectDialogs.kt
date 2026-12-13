package com.ritmotu.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ritmotu.app.remote.PairingUi
import com.ritmotu.core.data.connection.ConnectionError

private const val CODE_LENGTH = 6

/** Both protocols accept up to 500 characters at once. */
private const val MAX_TEXT = 500

/** Asks for the 6-character code the TV shows (F3). */
@Composable
fun PairingDialog(pairing: PairingUi, onSubmit: (String) -> Unit, onRetry: () -> Unit, onCancel: () -> Unit) {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Pair with your TV") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    TextButton(onClick = { onSubmit(code) }, enabled = code.length == CODE_LENGTH) { Text("Pair") }

                pairing.error != null -> TextButton(onClick = onRetry) { Text("Try again") }
            }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } }
    )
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
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. On the TV, open Settings > My Fire TV > Developer options.")
                Text("2. Turn on ADB debugging.")
                Text("3. Tap Connect here. When the TV asks \"Allow debugging?\", choose Allow.")
                Text(
                    "Fire TV connections aren't encrypted. Use only on a home network you trust.",
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        confirmButton = { TextButton(onClick = onContinue) { Text("Connect") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } }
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
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            TextButton(onClick = { onSend(text) }, enabled = text.isNotBlank()) { Text("Send") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
