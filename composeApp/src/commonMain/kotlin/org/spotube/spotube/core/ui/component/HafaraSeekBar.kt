/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.core.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Hafara: Spotify-like seek bar – thin rounded track, accent fill, small white thumb that grows
 * while dragging. [value] is 0..1.
 */
@Composable
fun HafaraSeekBar(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
    activeColor: Color,
    inactiveColor: Color,
    thumbColor: Color = Color.White
) {
    val change by rememberUpdatedState(onValueChange)
    val finished by rememberUpdatedState(onValueChangeFinished)
    var dragging by remember { mutableStateOf(false) }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .semantics { if (label != null) contentDescription = label }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { pos ->
                    change((pos.x / size.width).coerceIn(0f, 1f))
                    finished()
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { pos ->
                        dragging = true
                        change((pos.x / size.width).coerceIn(0f, 1f))
                    },
                    onDragEnd = { dragging = false; finished() },
                    onDragCancel = { dragging = false; finished() }
                ) { c, _ ->
                    c.consume()
                    change((c.position.x / size.width).coerceIn(0f, 1f))
                }
            }
    ) {
        val v = value.coerceIn(0f, 1f).takeIf { it.isFinite() } ?: 0f
        val track = 4.dp.toPx()
        val thumbR = (if (dragging) 8.dp else 6.dp).toPx()
        val left = thumbR
        val usable = size.width - thumbR * 2
        val cy = size.height / 2
        val r = CornerRadius(track / 2, track / 2)
        drawRoundRect(inactiveColor, Offset(left, cy - track / 2), Size(usable, track), r)
        drawRoundRect(activeColor, Offset(left, cy - track / 2), Size(usable * v, track), r)
        if (enabled) drawCircle(thumbColor, thumbR, Offset(left + usable * v, cy))
    }
}
