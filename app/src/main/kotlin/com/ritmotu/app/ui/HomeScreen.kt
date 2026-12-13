package com.ritmotu.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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

/** Keeps lines readable on tablets; phones use the full width. */
private val MaxContentWidth = 560.dp

private const val MAX_NICKNAME = 30

/** What the home screen can ask for. One holder, so the screen keeps a short parameter list. */
@Suppress("LongParameterList") // One callback per control on the screen; grouping them is the point.
class HomeActions(
    val onConnect: (TvEntry) -> Unit,
    val onRename: (SavedTv, String) -> Unit,
    val onForget: (SavedTv) -> Unit,
    val onManual: (String, TvPlatform) -> Boolean,
    val onSearchAgain: () -> Unit,
    val onAbout: () -> Unit,
    val onClearAll: () -> Unit
)

/** The TV list: saved TVs (F8/F11), TVs found on the Wi-Fi (F1) and a manual IP address (F2). */
@Composable
fun HomeScreen(
    scanning: Boolean,
    found: List<DiscoveredTv>,
    saved: List<SavedTv>,
    connectedId: String?,
    actions: HomeActions
) {
    val lists = remember(saved, found, connectedId) { tvLists(saved, found, connectedId) }
    var renamingId by rememberSaveable { mutableStateOf<String?>(null) }
    var forgettingId by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val item = Modifier.widthIn(max = MaxContentWidth).fillMaxWidth()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            Modifier.fillMaxSize().systemBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "title") { Heading("Choose your TV", item, MaterialTheme.typography.headlineSmall) }
            if (lists.saved.isNotEmpty()) {
                item(key = "saved-title") { Heading("Your TVs", item) }
                tvCards(lists.saved, item, actions, onRename = {
                    renamingId = it.id
                }, onForget = { forgettingId = it.id })
            }
            item(key = "found-title") { Heading("TVs found on your Wi-Fi", item) }
            item(key = "scan") { ScanStatus(scanning, lists.found.isEmpty(), actions.onSearchAgain, item) }
            tvCards(lists.found, item, actions, onRename = {}, onForget = {})
            item(key = "manual") { ManualEntry(actions.onManual, item) }
            item(key = "about") { RitmotuButton("About and privacy", actions.onAbout, item) }
            item(key = "clear") { RitmotuButton("Clear all data", { confirmClear = true }, item) }
        }
    }
    saved.firstOrNull { it.id == renamingId }?.let { tv ->
        RenameDialog(
            tv = tv,
            onSave = { name ->
                actions.onRename(tv, name)
                renamingId = null
            },
            onCancel = { renamingId = null }
        )
    }
    saved.firstOrNull { it.id == forgettingId }?.let { tv ->
        ForgetDialog(
            name = tv.label,
            onConfirm = {
                actions.onForget(tv)
                forgettingId = null
            },
            onCancel = { forgettingId = null }
        )
    }
    if (confirmClear) ClearAllDialog(onConfirm = actions.onClearAll, onCancel = { confirmClear = false })
}

private fun LazyListScope.tvCards(
    entries: List<TvEntry>,
    modifier: Modifier,
    actions: HomeActions,
    onRename: (SavedTv) -> Unit,
    onForget: (SavedTv) -> Unit
) {
    items(entries, key = { it.key }) { entry -> TvCard(entry, modifier, actions, onRename, onForget) }
}

@Composable
private fun Heading(text: String, modifier: Modifier, style: TextStyle = MaterialTheme.typography.titleLarge) {
    Text(text, modifier.semantics { heading() }, style = style, fontWeight = FontWeight.Bold)
}

/** Name first and large; type, address and status on their own lines, so same-named TVs differ by IP. */
@Composable
private fun TvCard(
    entry: TvEntry,
    modifier: Modifier,
    actions: HomeActions,
    onRename: (SavedTv) -> Unit,
    onForget: (SavedTv) -> Unit
) {
    val saved = entry.saved
    RitmotuCard(
        modifier = modifier,
        selected = entry.status == TvStatus.CONNECTED,
        onClick = { actions.onConnect(entry) }
    ) {
        Text(entry.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(entry.type, style = MaterialTheme.typography.bodyLarge)
        Text(entry.ip, style = MaterialTheme.typography.bodyLarge)
        Text(entry.status.text, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        if (saved != null) {
            RitmotuButtonRow(
                listOf(RowButton("Rename", { onRename(saved) }), RowButton("Forget", { onForget(saved) })),
                Modifier.padding(top = 12.dp)
            )
        }
    }
}

/** The progress bar's row is always there, so cards below don't move when a scan starts or ends. */
@Composable
private fun ScanStatus(scanning: Boolean, noneFound: Boolean, onSearchAgain: () -> Unit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.fillMaxWidth().height(4.dp)) {
            if (scanning) LinearProgressIndicator(Modifier.fillMaxSize())
        }
        Text(
            when {
                scanning -> "Looking for TVs on your Wi-Fi…"
                noneFound -> "No new TVs found. Make sure the TV is on and on the same Wi-Fi."
                else -> "Tap a TV to connect."
            },
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodyLarge
        )
        RitmotuButton(
            if (scanning) "Searching…" else "Search again",
            onSearchAgain,
            Modifier.fillMaxWidth(),
            enabled = !scanning
        )
    }
}

@Composable
private fun ManualEntry(onManual: (String, TvPlatform) -> Boolean, modifier: Modifier) {
    var ip by rememberSaveable { mutableStateOf("") }
    var ipError by rememberSaveable { mutableStateOf(false) }
    RitmotuCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Heading("Add a TV by IP address", Modifier)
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
    }
}

@Composable
private fun RenameDialog(tv: SavedTv, onSave: (String) -> Unit, onCancel: () -> Unit) {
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
private fun ClearAllDialog(onConfirm: () -> Unit, onCancel: () -> Unit) {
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
private fun ForgetDialog(name: String, onConfirm: () -> Unit, onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Forget $name?") },
        text = { Text("To use this TV again you will need to pair it again with the code on the TV.") },
        confirmButton = { RitmotuButton("Forget", onConfirm) },
        dismissButton = { RitmotuButton("Keep", onCancel, primary = true) }
    )
}
