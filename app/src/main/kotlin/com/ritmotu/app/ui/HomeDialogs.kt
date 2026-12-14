package com.ritmotu.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ritmotu.app.remote.SavedTv
import com.ritmotu.core.data.connection.TvPlatform
import com.ritmotu.core.discovery.DiscoveredTv
import com.ritmotu.core.ui.component.RitmotuButton
import com.ritmotu.core.ui.component.RitmotuButtonRow
import com.ritmotu.core.ui.component.RitmotuCard
import com.ritmotu.core.ui.component.RowButton

internal const val MAX_NICKNAME = 30

@Composable
internal fun ManualEntryDialog(onManual: (String, TvPlatform) -> Boolean, onCancel: () -> Unit) {
    var ip by rememberSaveable { mutableStateOf("") }
    var ipError by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Add a TV by IP address") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("The TV shows its IP address in its network settings.", style = MaterialTheme.typography.bodyLarge)
                OutlinedTextField(
                    value = ip,
                    onValueChange = {
                        ip = it
                        ipError = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("IP address") },
                    isError = ipError,
                    supportingText = { if (ipError) Text("Enter an address like 192.168.1.20") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                )
                Text("Then choose the type of TV:", style = MaterialTheme.typography.bodyLarge)
                TvPlatform.entries.forEach { platform ->
                    RitmotuButton(
                        platformLabel(platform),
                        { ipError = !onManual(ip, platform) },
                        Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = { RitmotuButton("Cancel", onCancel) }
    )
}

@Composable
internal fun RenameDialog(tv: SavedTv, onSave: (String) -> Unit, onCancel: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(tv.nickname.orEmpty().take(MAX_NICKNAME)) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Rename TV") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pick a name you will recognise, like Bedroom TV. Leave it empty to use the TV's own name.")
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(MAX_NICKNAME) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("TV name") },
                    supportingText = { Text("${name.length} of $MAX_NICKNAME letters") },
                    singleLine = true
                )
            }
        },
        confirmButton = { RitmotuButton("Save", { onSave(name) }, primary = true) },
        dismissButton = { RitmotuButton("Cancel", onCancel) }
    )
}

/** F11 / D-013: "Clear all" leaves no app data behind. */
@Composable
internal fun ClearAllDialog(onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Clear all data?") },
        text = { Text("This removes every saved TV, pairing and key from this phone. Ritmotu will close.") },
        confirmButton = { RitmotuButton("Clear all", onConfirm) },
        dismissButton = { RitmotuButton("Cancel", onCancel, primary = true) }
    )
}

/** Forgetting drops the pairing, so the TV asks for a new code next time. Easy to tap by mistake. */
@Composable
internal fun ForgetDialog(name: String, onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Forget $name?") },
        text = { Text("To use this TV again you will need to pair it again with the code on the TV.") },
        confirmButton = { RitmotuButton("Forget", onConfirm) },
        dismissButton = { RitmotuButton("Keep", onCancel, primary = true) }
    )
}
