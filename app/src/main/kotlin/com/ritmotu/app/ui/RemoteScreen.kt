package com.ritmotu.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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

private val DPadSize = 264.dp
private val OkSize = 104.dp
private val ArrowSize = 72.dp
private val KeyWidth = 96.dp
private val KeyHeight = 56.dp
private val KeyCorner = 20.dp

/** Main remote screen. Keys give haptic feedback; they are wired to a TvConnection in Phase 2. */
@Composable
fun RemoteScreen(modifier: Modifier = Modifier) {
    val haptics = LocalHapticFeedback.current
    val tap: () -> Unit = { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Header(onFind = tap)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                RemoteKey("Power", tap, MaterialTheme.colorScheme.primaryContainer)
                RemoteKey("Mute", tap)
            }
            DPad(tap)
            KeyRow(listOf("Back", "Home", "Menu"), tap)
            KeyRow(listOf("Vol −", "Vol +"), tap)
            KeyRow(listOf("◀◀", "▶ ❚❚", "▶▶"), tap)
        }
    }
}

@Composable
private fun Header(onFind: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text("Ritmotu", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "● Not connected",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FilledTonalButton(onClick = onFind) { Text("Find TV") }
    }
}

@Composable
private fun DPad(tap: () -> Unit) {
    Surface(
        Modifier.size(DPadSize),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(Modifier.fillMaxSize()) {
            Arrow("▲", "Up", Alignment.TopCenter, tap)
            Arrow("▼", "Down", Alignment.BottomCenter, tap)
            Arrow("◀", "Left", Alignment.CenterStart, tap)
            Arrow("▶", "Right", Alignment.CenterEnd, tap)
            Surface(
                onClick = tap,
                modifier = Modifier.size(OkSize).align(Alignment.Center),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("OK", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.Arrow(
    glyph: String,
    label: String,
    alignment: Alignment,
    tap: () -> Unit,
) {
    Surface(
        onClick = tap,
        modifier = Modifier.size(ArrowSize).align(alignment).semantics { contentDescription = label },
        shape = CircleShape,
        color = Color.Transparent,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(glyph, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun KeyRow(labels: List<String>, tap: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        labels.forEach { RemoteKey(it, tap) }
    }
}

@Composable
private fun RemoteKey(
    label: String,
    tap: () -> Unit,
    container: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    Surface(
        onClick = tap,
        modifier = Modifier.size(width = KeyWidth, height = KeyHeight),
        shape = RoundedCornerShape(KeyCorner),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = container,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
