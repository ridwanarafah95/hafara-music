/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.core.ui.component

import android.graphics.Bitmap
import coil3.Image
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap

internal actual fun ImageRequest.Builder.hafaraReadableBitmap(): ImageRequest.Builder =
    allowHardware(false)

internal actual fun Image.hafaraSamplePixels(): IntArray? {
    var bmp = toBitmap()
    if (bmp.config == Bitmap.Config.HARDWARE) bmp = bmp.copy(Bitmap.Config.ARGB_8888, false)
    val small = Bitmap.createScaledBitmap(bmp, 16, 16, true)
    val out = IntArray(16 * 16)
    small.getPixels(out, 0, 16, 0, 0, 16, 16)
    return out
}
