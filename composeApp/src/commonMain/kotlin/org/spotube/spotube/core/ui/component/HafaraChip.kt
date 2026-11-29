/*
 * Hafara: text tab (Hafara 2.0). Muted label; selected = bright label with a short
 * underline. No pill, no accent fill.
 * Based on Spotube, licensed under the GNU Affero General Public License v3 or later.
 */

package org.spotube.spotube.core.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.composeunstyled.Text
import org.spotube.millennium.theme.MillenniumTheme
import org.spotube.spotube.core.ui.theming.AppTheme

@Composable
fun HafaraChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MillenniumTheme.colors
    val lineColor = colors.text
    val interaction = remember { MutableInteractionSource() }
    // Underline grows out from the centre when the tab becomes selected.
    val line by androidx.compose.animation.core.animateFloatAsState(
        if (selected) 1f else 0f,
        androidx.compose.animation.core.spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "chip-line"
    )
    Box(
        modifier = modifier
            .hafaraPress(interaction, pressedScale = 0.92f)
            .defaultMinSize(minHeight = 34.dp)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 7.dp)
            .drawBehind {
                if (line > 0.01f) {
                    val y = size.height + 5.dp.toPx()
                    val half = size.width / 2f * line
                    drawLine(
                        lineColor.copy(alpha = line.coerceIn(0f, 1f)),
                        Offset(size.width / 2f - half, y), Offset(size.width / 2f + half, y), 2.dp.toPx()
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = AppTheme.typography.labelLarge.copy(fontSize = AppTheme.typography.bodyMedium.fontSize),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (selected) colors.text else AppTheme.colors.onSurfaceVariant,
            maxLines = 1
        )
    }
}
