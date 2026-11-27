/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.core.ui.component

import coil3.Image
import coil3.request.ImageRequest
import coil3.toBitmap

internal actual fun ImageRequest.Builder.hafaraReadableBitmap(): ImageRequest.Builder = this

internal actual fun Image.hafaraSamplePixels(): IntArray? {
    val bmp = toBitmap()
    val w = bmp.width; val h = bmp.height
    if (w <= 0 || h <= 0) return null
    val n = 16
    return IntArray(n * n) { i -> bmp.getColor((i % n) * w / n, (i / n) * h / n) }
}
