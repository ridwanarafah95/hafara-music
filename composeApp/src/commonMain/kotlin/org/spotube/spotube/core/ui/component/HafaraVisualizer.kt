/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.core.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.sin

/**
 * Hafara: decorative equalizer bars (not a real FFT, so no audio capture or permission).
 * Runs at ~24 fps only while [playing] and composed; settles flat when paused.
 */
@Composable
fun HafaraVisualizer(playing: Boolean, color: Color, modifier: Modifier = Modifier, bars: Int = 32) {
    var t by remember { mutableFloatStateOf(0f) }
    var level by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(playing) {
        var last = 0L
        while (true) {
            val now = withFrameNanos { it }
            if (now - last < 41_000_000L) continue // ~24 fps
            val dt = if (last == 0L) 0f else (now - last) / 1e9f
            last = now
            t += dt
            level += ((if (playing) 1f else 0f) - level) * (dt * 4f).coerceAtMost(1f)
            if (!playing && level < 0.02f) {
                level = 0f
                break
            }
        }
    }
    Canvas(modifier) {
        val gap = size.width / bars
        val w = gap * 0.55f
        for (i in 0 until bars) {
            val n = abs(sin(t * 3.1f + i * 0.73f) * sin(t * 1.7f + i * 0.31f)) * 0.8f + 0.2f
            val h = size.height * (0.12f + 0.88f * n * level)
            drawRoundRect(
                color = color.copy(alpha = 0.35f + 0.4f * level),
                topLeft = Offset(i * gap + (gap - w) / 2, size.height - h),
                size = Size(w, h),
                cornerRadius = CornerRadius(w / 2, w / 2))
        }
    }
}
