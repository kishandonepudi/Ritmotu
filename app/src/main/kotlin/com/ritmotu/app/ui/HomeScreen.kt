package com.ritmotu.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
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

// Height (at 1x font) from which the title and buttons can stay fixed and still leave room for a TV card.
private val FixedLayoutMinHeight = 560.dp

/** What the home screen can ask for. One holder, so the screen keeps a short parameter list. */
@Suppress("LongParameterList") // One callback per control on the screen; grouping them is the point.
class HomeActions(
    val onConnect: (TvEntry) -> Unit,
    val onRename: (SavedTv, String) -> Unit,
    val onForget: (SavedTv) -> Unit,
    val onManual: (String, TvPlatform) -> Boolean,
    val onSearchAgain: () -> Unit,
    val onAbout: () -> Unit,
    val onClearAll: () -> Unit,
    val onInfo: (TvEntry) -> Unit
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
    var addingByIp by rememberSaveable { mutableStateOf(false) }
    val item = Modifier.widthIn(max = MaxContentWidth).fillMaxWidth()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        // Title and buttons stay put and only the TV list moves, when it is long. A huge font on a short
        // screen leaves no room for that, so everything goes into the one scrolling list instead.
        BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp)) {
            val fixed = maxHeight >= FixedLayoutMinHeight * LocalDensity.current.fontScale.coerceAtLeast(1f)
            val top: @Composable () -> Unit = {
                Heading("Choose your TV", item, MaterialTheme.typography.headlineSmall)
                ScanStatus(scanning, lists.entries.isEmpty(), item)
            }
            val buttons: @Composable () -> Unit = {
                HomeButtons(scanning, actions, item, onAdd = { addingByIp = true }, onClear = { confirmClear = true })
            }
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (fixed) top()
                LazyColumn(
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!fixed) {
                        item(key = "top") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { top() }
                        }
                    }
                    if (lists.entries.isNotEmpty()) {
                        // Show entries in unified sorted order (connected > available > saved > new)
                        items(lists.entries, key = { it.key }) { entry ->
                            TvCard(
                            entry,
                            item,
                            actions,
                            onRename = { renamingId = entry.saved?.id },
                            onForget = { forgettingId = entry.saved?.id }
                        )
                        }
                    }
                    if (!fixed) item(key = "buttons") { buttons() }
                }
                if (fixed) buttons()
            }
        }
    }
    HomeDialogs(
        addingByIp = addingByIp,
        onAddDone = { addingByIp = false },
        renaming = saved.firstOrNull { it.id == renamingId },
        forgetting = saved.firstOrNull { it.id == forgettingId },
        actions = actions,
        onRenameDone = { renamingId = null },
        onForgetDone = { forgettingId = null }
    )
    if (confirmClear) ClearAllDialog(onConfirm = actions.onClearAll, onCancel = { confirmClear = false })
}

@Composable
@Suppress("LongParameterList") // Each dialog brings its own close callback.
private fun HomeDialogs(
    addingByIp: Boolean,
    onAddDone: () -> Unit,
    renaming: SavedTv?,
    forgetting: SavedTv?,
    actions: HomeActions,
    onRenameDone: () -> Unit,
    onForgetDone: () -> Unit
) {
    if (addingByIp) {
        ManualEntryDialog(
            onManual = { ip, platform -> actions.onManual(ip, platform).also { ok -> if (ok) onAddDone() } },
            onCancel = onAddDone
        )
    }
    renaming?.let { tv ->
        RenameDialog(
            tv = tv,
            onSave = { name ->
                actions.onRename(tv, name)
                onRenameDone()
            },
            onCancel = onRenameDone
        )
    }
    forgetting?.let { tv ->
        ForgetDialog(
            name = tv.label,
            onConfirm = {
                actions.onForget(tv)
                onForgetDone()
            },
            onCancel = onForgetDone
        )
    }
}

@Composable
private fun Heading(text: String, modifier: Modifier, style: TextStyle = MaterialTheme.typography.titleLarge) {
    Text(text, modifier.semantics { heading() }, style = style, fontWeight = FontWeight.Bold)
}

/** Name first and large; a compact status chip. Full details (type, IP) are in the info popup. */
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Name only; truncate with ellipsis so the row stays compact.
            Text(
                text = entry.title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Status chip (color dot + text) without full details
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(start = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val badgeColor = when (entry.status) {
                    TvStatus.CONNECTED -> MaterialTheme.colorScheme.primary
                    TvStatus.AVAILABLE -> MaterialTheme.colorScheme.tertiary
                    TvStatus.SAVED -> MaterialTheme.colorScheme.outline
                    TvStatus.NEW -> MaterialTheme.colorScheme.secondary
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(badgeColor)
                    )
                    Text(
                        text = entry.status.text,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }
        }
        // Info popup for full details when needed
        if (saved != null) {
            RitmotuButtonRow(
                listOf(
                    RowButton("Info", onClick = { actions.onInfo(entry) }),
                    RowButton("Rename", onClick = { onRename(saved) }),
                    RowButton("Forget", onClick = { onForget(saved) })
                ),
                Modifier.padding(top = 8.dp)
            )
        }
    }
}

/** The progress bar's row is always there, so cards below don't move when a scan starts or ends. */
@Composable
private fun ScanStatus(scanning: Boolean, noneFound: Boolean, modifier: Modifier) {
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
    }
}

@Composable
private fun HomeButtons(
    scanning: Boolean,
    actions: HomeActions,
    modifier: Modifier,
    onAdd: () -> Unit,
    onClear: () -> Unit
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RitmotuButtonRow(
            listOf(
                RowButton(if (scanning) "Searching…" else "Search again", actions.onSearchAgain, enabled = !scanning),
                RowButton("Add by IP", onAdd)
            )
        )
        RitmotuButtonRow(listOf(RowButton("About", actions.onAbout), RowButton("Clear all data", onClear)))
    }
}
