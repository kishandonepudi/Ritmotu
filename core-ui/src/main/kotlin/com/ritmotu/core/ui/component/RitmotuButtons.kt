package com.ritmotu.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Every tappable thing is at least this tall, well above the 48 dp minimum, for older hands. */
val MinTouchHeight = 64.dp

/** Borders stay visible on light backgrounds, so every control reads as a button at a glance. */
val ControlBorder = 2.dp

/**
 * The one button style in the app: big, bordered, with a text label.
 *
 * @param text the label. Always a word or two, never an icon alone.
 * @param onClick called on tap.
 * @param modifier layout modifier.
 * @param primary filled with the brand colour for the main action on a screen; outlined otherwise.
 * @param enabled false greys the button out.
 */
@Composable
fun RitmotuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
) {
    val shape = MaterialTheme.shapes.medium
    val padding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    val label = @Composable {
        Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
    if (primary) {
        Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = MinTouchHeight),
            enabled = enabled,
            shape = shape,
            border = BorderStroke(ControlBorder, MaterialTheme.colorScheme.primary),
            contentPadding = padding,
        ) { label() }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.heightIn(min = MinTouchHeight),
            enabled = enabled,
            shape = shape,
            border = BorderStroke(ControlBorder, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            contentPadding = padding,
        ) { label() }
    }
}

/**
 * A bordered card. Pass [onClick] to make the whole card one big tap target.
 *
 * @param modifier layout modifier.
 * @param selected draws a thicker border in the brand colour, for the TV in use.
 * @param onClick makes the card tappable; null for a plain panel.
 * @param content the card body, already padded.
 */
@Composable
fun RitmotuCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val border = if (selected) {
        BorderStroke(ControlBorder * 2, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(ControlBorder, MaterialTheme.colorScheme.outline)
    }
    val colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    val body: @Composable ColumnScope.() -> Unit = {
        Column(Modifier.padding(16.dp), content = content)
    }
    val shape = MaterialTheme.shapes.large
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, colors = colors, border = border, content = body)
    } else {
        Card(modifier = modifier, shape = shape, colors = colors, border = border, content = body)
    }
}
