package com.ritmotu.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Every tappable thing is at least this tall, well above the 48 dp minimum, for older hands. */
val MinTouchHeight = 64.dp

/** Smaller touch height for normal (medium) theme. */
val MinTouchHeightNormal = 32.dp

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
    enabled: Boolean = true
) {
    val shape = MaterialTheme.shapes.medium
    val scheme = MaterialTheme.colorScheme
    // Material dims a disabled label to 38% alpha, unreadable on white; use muted text instead.
    val border = if (primary && enabled) scheme.primary else scheme.outline
    val padding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    val label = @Composable {
        Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
    val minTouchHeight = if (MaterialTheme.typography.bodyLarge.fontSize.value >= 18f) MinTouchHeight else MinTouchHeightNormal

    if (primary) {
        Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = minTouchHeight),
            enabled = enabled,
            shape = shape,
            border = BorderStroke(ControlBorder, border),
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = scheme.surface,
                disabledContentColor = scheme.onSurfaceVariant
            ),
            contentPadding = padding
        ) { label() }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.heightIn(min = minTouchHeight),
            enabled = enabled,
            shape = shape,
            border = BorderStroke(ControlBorder, border),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = scheme.onSurface,
                disabledContentColor = scheme.onSurfaceVariant
            ),
            contentPadding = padding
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
    content: @Composable ColumnScope.() -> Unit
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

/** One button in a [RitmotuButtonRow]. */
data class RowButton(
    val text: String,
    val onClick: () -> Unit,
    val primary: Boolean = false,
    val enabled: Boolean = true
)

private val RowGap = 12.dp

// Rough width of one character of titleMedium, as a share of the font size, plus the button's
// padding and border. Erring wide only means stacking a little early.
private const val CHAR_WIDTH_EM = 0.62f
private val ButtonChrome = 40.dp

/**
 * Buttons side by side, each as wide as its label needs plus a share of the rest, or stacked full
 * width when the labels wouldn't fit,
 * for example at font scale 2 on a 320 dp phone. Stacking beats a label broken mid-word.
 */
@Composable
fun RitmotuButtonRow(buttons: List<RowButton>, modifier: Modifier = Modifier) {
    val fontSp = MaterialTheme.typography.titleMedium.fontSize.value
    val scale = LocalDensity.current.fontScale
    val widths = buttons.map { ButtonChrome + (it.text.length * fontSp * scale * CHAR_WIDTH_EM).dp }
    val needed = widths.fold(RowGap * (buttons.size - 1)) { sum, w -> sum + w }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth >= needed) {
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(RowGap)
            ) {
                buttons.forEachIndexed { i, button ->
                    val share = Modifier.weight(widths[i].value).fillMaxHeight()
                    RitmotuButton(button.text, button.onClick, share, button.primary, button.enabled)
                }
            }
        } else {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(RowGap)) {
                buttons.forEach { RitmotuButton(it.text, it.onClick, Modifier.fillMaxWidth(), it.primary, it.enabled) }
            }
        }
    }
}
