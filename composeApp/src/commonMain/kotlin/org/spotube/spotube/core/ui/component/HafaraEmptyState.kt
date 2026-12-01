/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.core.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.composeunstyled.Text
import org.spotube.millennium.theme.MillenniumTheme
import org.spotube.spotube.core.ui.theming.AppTheme

/** Hafara: static empty-state illustration (drawn logo, no image asset, no animation). */
@Composable
fun HafaraEmptyState(text: String, modifier: Modifier = Modifier, hint: String? = null) {
    val colors = MillenniumTheme.colors
    Column(
        modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Canvas(Modifier.size(96.dp)) { drawHafaraMark(colors.accent, colors.muted) }
        Text(text, style = AppTheme.typography.titleMedium.copy(color = colors.text), textAlign = TextAlign.Center)
        if (hint != null) {
            Text(hint, style = AppTheme.typography.bodyMedium.copy(color = colors.muted), textAlign = TextAlign.Center)
        }
    }
}

/** The Hafara logo: soft ring, accent disc, two bars with a waveform between them. */
fun DrawScope.drawHafaraMark(accent: Color, ring: Color) {
    val r = size.minDimension / 2
    val c = Offset(size.width / 2, size.height / 2)
    drawCircle(ring.copy(alpha = 0.25f), r, c)
    drawCircle(ring.copy(alpha = 0.5f), r * 0.86f, c, style = Stroke(r * 0.05f))
    drawCircle(accent, r * 0.72f, c)
    val ink = Color(0xFF14181F)
    val barW = r * 0.13f
    val barH = r * 0.78f
    for (x in listOf(c.x - r * 0.42f, c.x + r * 0.42f - barW)) {
        drawRoundRect(ink, Offset(x, c.y - barH / 2), Size(barW, barH), CornerRadius(barW / 2))
    }
    val heights = floatArrayOf(0.2f, 0.4f, 0.6f, 0.4f, 0.2f)
    val w = r * 0.07f
    val step = r * 0.11f
    heights.forEachIndexed { i, h ->
        val hh = r * h
        val x = c.x + (i - 2) * step - w / 2
        drawRoundRect(ink, Offset(x, c.y - hh / 2), Size(w, hh), CornerRadius(w / 2))
    }
}
