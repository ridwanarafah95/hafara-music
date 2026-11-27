/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.core.ui.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Hafara: solid single-tone transport icons (the Iconsax ones are two-tone). */
object HafaraIcons {
    private fun icon(name: String, block: PathBuilder.() -> Unit) = ImageVector.Builder(
        name = name, defaultWidth = 24.dp, defaultHeight = 24.dp,
        viewportWidth = 24f, viewportHeight = 24f
    ).path(fill = SolidColor(Color.Black), strokeLineJoin = StrokeJoin.Round, pathBuilder = block).build()

    val Play: ImageVector by lazy {
        icon("HafaraPlay") {
            moveTo(7f, 4.5f); lineTo(19.5f, 12f); lineTo(7f, 19.5f); close()
        }
    }

    val Pause: ImageVector by lazy {
        icon("HafaraPause") {
            moveTo(6f, 4.5f); lineTo(10f, 4.5f); lineTo(10f, 19.5f); lineTo(6f, 19.5f); close()
            moveTo(14f, 4.5f); lineTo(18f, 4.5f); lineTo(18f, 19.5f); lineTo(14f, 19.5f); close()
        }
    }

    val Next: ImageVector by lazy {
        icon("HafaraNext") {
            moveTo(5f, 5f); lineTo(15.5f, 12f); lineTo(5f, 19f); close()
            moveTo(16.5f, 5f); lineTo(19f, 5f); lineTo(19f, 19f); lineTo(16.5f, 19f); close()
        }
    }

    val Previous: ImageVector by lazy {
        icon("HafaraPrevious") {
            moveTo(19f, 5f); lineTo(8.5f, 12f); lineTo(19f, 19f); close()
            moveTo(5f, 5f); lineTo(7.5f, 5f); lineTo(7.5f, 19f); lineTo(5f, 19f); close()
        }
    }
}
