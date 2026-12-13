package com.ritmotu.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Default key label size; labels shrink below it only when the word would not fit, never under 12 dp. */
val MinKeyLabelSize = 16.sp

private const val KEY_LABEL_FLOOR_DP = 12f

/**
 * A remote-control key: bordered like [RitmotuButton], but the label can be a symbol, so the
 * spoken name is passed separately. The label wraps, and shrinks
 * only when the key has a fixed size it cannot grow out of.
 *
 * @param label what the key shows, a word or a clear symbol.
 * @param spoken what TalkBack reads.
 * @param onClick called on tap.
 * @param modifier layout modifier; the key is at least [MinTouchHeight] tall.
 * @param primary filled with the brand colour, for Power and OK.
 * @param shape key outline.
 * @param style label style; defaults to titleMedium.
 */
@Composable
fun RitmotuKey(
    label: String,
    spoken: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    shape: Shape = MaterialTheme.shapes.medium,
    style: TextStyle = MaterialTheme.typography.titleMedium
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = MinTouchHeight)
            .semantics {
                contentDescription = spoken
                role = Role.Button
            },
        shape = shape,
        color = if (primary) colors.primary else colors.surface,
        contentColor = if (primary) colors.onPrimary else colors.onSurface,
        border = BorderStroke(ControlBorder, if (primary) colors.primary else colors.outline)
    ) {
        Box(Modifier.padding(horizontal = 6.dp, vertical = 4.dp), contentAlignment = Alignment.Center) {
            val color = LocalContentColor.current
            val max = if (style.fontSize.isSp && style.fontSize > MinKeyLabelSize) style.fontSize else MinKeyLabelSize
            // sp grows with font scale, so at 2x a 16 sp floor is 32 dp and "Keyboard" overflows a
            // narrow key. A fixed 12 dp floor keeps the word whole at any font scale.
            val floor = (KEY_LABEL_FLOOR_DP / LocalDensity.current.fontScale).sp
            BasicText(
                label,
                Modifier.clearAndSetSemantics {},
                style = style.merge(TextStyle(fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)),
                color = { color },
                // One word on one line: shrink it rather than split "Key/board" at large font sizes.
                maxLines = if (' ' in label) 2 else 1,
                autoSize = TextAutoSize.StepBased(minFontSize = floor, maxFontSize = max)
            )
        }
    }
}
