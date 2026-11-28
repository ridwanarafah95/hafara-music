/*
 * Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.spotube.spotube.core.ui.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import org.spotube.millennium.composables.MillenniumTopAppBar
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable

@Composable
actual fun ApplicationMainBar(
    title: @Composable (() -> Unit),
    subtitle: @Composable () -> Unit,
    actions: @Composable (RowScope.() -> Unit),
    backButton: Boolean,
    transparent: Boolean) {
    // Hafara 2.0: top-level tabs (no back button) get a big bold title on a transparent bar so
    // the screen's colour wash shows through.
    val topLevel = !backButton
    return MillenniumTopAppBar(
        title = {
            if (topLevel) {
                val base = com.composeunstyled.LocalTextStyle.current
                androidx.compose.runtime.CompositionLocalProvider(
                    com.composeunstyled.LocalTextStyle provides base.copy(
                        fontSize = 28.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.6).sp
                    )
                ) { title() }
            } else title()
        },
        subtitle = subtitle,
        actions = actions,
        background = if (topLevel || transparent) SolidColor(Color.Transparent) else null,
        separatorColor = if (topLevel || transparent) Color.Transparent else null,
        windowInsets = WindowInsets.statusBars,
        navigationIcon = {
            if (backButton) {
                ApplicationBackButton()
            }
        }
    )
}
