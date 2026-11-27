/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.core.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import coil3.Image
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import kotlin.math.max
import kotlin.math.min

/** Platform hook: decode into a CPU-readable bitmap (Android: no hardware bitmaps). */
internal expect fun ImageRequest.Builder.hafaraReadableBitmap(): ImageRequest.Builder

/** Platform hook: sample ARGB pixels from a decoded coil image (small, a few hundred max). */
internal expect fun Image.hafaraSamplePixels(): IntArray?

/**
 * Hafara: Spotify-like cover tint. Returns a dark, saturated colour taken from the cover art,
 * or null while loading / when there is no cover.
 */
@Composable
fun rememberCoverColor(model: Any?): Color? {
    val context = LocalPlatformContext.current
    var color by remember(model) { mutableStateOf<Color?>(null) }
    LaunchedEffect(model) {
        if (model == null) return@LaunchedEffect
        runCatching {
            val request = ImageRequest.Builder(context)
                .data(model)
                .size(24, 24)
                .hafaraReadableBitmap()
                .build()
            val result = SingletonImageLoader.get(context).execute(request) as? SuccessResult
            val pixels = result?.image?.hafaraSamplePixels()
            if (pixels != null && pixels.isNotEmpty()) color = pickColor(pixels)
        }
    }
    return color
}

/** Saturation-weighted average, then pushed into a dark range so white text stays readable. */
private fun pickColor(pixels: IntArray): Color {
    var r = 0.0; var g = 0.0; var b = 0.0; var w = 0.0
    for (p in pixels) {
        val pr = (p shr 16 and 0xFF) / 255f
        val pg = (p shr 8 and 0xFF) / 255f
        val pb = (p and 0xFF) / 255f
        val mx = max(pr, max(pg, pb)); val mn = min(pr, min(pg, pb))
        val sat = if (mx == 0f) 0f else (mx - mn) / mx
        val weight = 0.15 + sat * sat * 3.0
        r += pr * weight; g += pg * weight; b += pb * weight; w += weight
    }
    var cr = (r / w).toFloat(); var cg = (g / w).toFloat(); var cb = (b / w).toFloat()
    // Boost saturation a little.
    val avg = (cr + cg + cb) / 3f
    cr = (avg + (cr - avg) * 1.35f).coerceIn(0f, 1f)
    cg = (avg + (cg - avg) * 1.35f).coerceIn(0f, 1f)
    cb = (avg + (cb - avg) * 1.35f).coerceIn(0f, 1f)
    // Cap the brightness of the strongest channel.
    val peak = max(cr, max(cg, cb))
    val target = 0.42f
    if (peak > target) {
        val k = target / peak
        cr *= k; cg *= k; cb *= k
    } else if (peak < 0.18f && peak > 0f) {
        val k = 0.18f / peak
        cr *= k; cg *= k; cb *= k
    }
    return Color(cr, cg, cb)
}
