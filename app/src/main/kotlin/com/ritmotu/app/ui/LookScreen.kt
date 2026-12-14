package com.ritmotu.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ritmotu.core.ui.component.ControlBorder
import com.ritmotu.core.ui.component.RitmotuButton
import com.ritmotu.core.ui.component.RitmotuKey
import com.ritmotu.core.ui.theme.RitmotuLook
import com.ritmotu.core.ui.theme.RitmotuTheme

private val LookContentMaxWidth = 720.dp

// The chosen card has a border three times the usual width, easy to tell apart at a glance.
private const val SELECTED_BORDER_SCALE = 3

/**
 * First-launch choice between the two looks, also reachable from About. The screen itself is drawn in
 * [selected], so tapping a card shows the whole look at once. Fits any window without scrolling.
 */
@Composable
fun LookScreen(selected: RitmotuLook, onSelect: (RitmotuLook) -> Unit, onDone: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp)) {
            val wide = maxWidth > maxHeight
            Column(
                Modifier.fillMaxSize().widthIn(max = LookContentMaxWidth).align(Alignment.Center),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Pick a look",
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text("You can change it any time in About.", style = MaterialTheme.typography.bodyLarge)
                val cards: @Composable (Modifier) -> Unit = { cell ->
                    LookCard(RitmotuLook.COLORFUL, "Colorful", selected, onSelect, cell)
                    LookCard(RitmotuLook.LIGHT, "Light", selected, onSelect, cell)
                }
                val group = Modifier.weight(1f).fillMaxWidth().selectableGroup()
                if (wide) {
                    Row(group, horizontalArrangement = Arrangement.spacedBy(16.dp)) { cards(Modifier.weight(1f)) }
                } else {
                    Column(group, verticalArrangement = Arrangement.spacedBy(16.dp)) { cards(Modifier.weight(1f)) }
                }
                RitmotuButton("Continue", onDone, Modifier.fillMaxWidth(), primary = true)
            }
        }
    }
}

/** A card painted in its own look, with a sample of the remote keys so the choice is concrete. */
@Composable
private fun LookCard(
    look: RitmotuLook,
    name: String,
    selected: RitmotuLook,
    onSelect: (RitmotuLook) -> Unit,
    modifier: Modifier
) {
    val isSelected = look == selected
    RitmotuTheme(look) {
        val colors = MaterialTheme.colorScheme
        Surface(
            modifier.fillMaxSize().selectable(isSelected, role = Role.RadioButton) { onSelect(look) },
            shape = MaterialTheme.shapes.large,
            color = colors.background,
            contentColor = colors.onBackground,
            border = BorderStroke(
                if (isSelected) ControlBorder * SELECTED_BORDER_SCALE else ControlBorder,
                if (isSelected) colors.primary else colors.outline
            )
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (isSelected) "$name (chosen)" else name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                SampleKeys { onSelect(look) }
            }
        }
    }
}

@Composable
private fun ColumnScope.SampleKeys(onClick: () -> Unit) {
    // Only a picture of the look: TalkBack reads the card, and a tap on a key picks the look, never a TV.
    Row(
        Modifier.fillMaxWidth().weight(1f).clearAndSetSemantics {
        },
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val key = Modifier.weight(1f).fillMaxSize()
        RitmotuKey("Power", "Power sample", onClick, key, primary = true)
        RitmotuKey("Home", "Home sample", onClick, key)
        RitmotuKey("OK", "OK sample", onClick, key, primary = true)
    }
}
