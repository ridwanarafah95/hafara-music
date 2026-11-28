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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composeunstyled.Text
import org.jetbrains.compose.resources.stringResource
import org.spotube.millennium.composables.MillenniumButton
import org.spotube.spotube.core.ui.theming.AppTheme
import spotube.composeapp.generated.resources.*

/** Genre words stacked in the hero; every other one is drawn as an outline. */
private val heroWords = listOf("Pop.", "Dangdut.", "Indie.", "K-Pop.", "Galau.")

/** Hafara 2.0: typographic sign-in screen for screens whose metadata plugin needs an account. */
@Composable
fun LoginRequiredDisplay(
    pluginName: String?,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier,
    isLoggingIn: Boolean = false) {
    val provider = pluginName?.takeIf { it.isNotBlank() } ?: "Spotify"
    val ink = AppTheme.colors.onSurface
    val muted = AppTheme.colors.onSurfaceVariant
    val line = AppTheme.colors.onSurface.copy(alpha = 0.10f)
    val big = AppTheme.typography.displaySmall.copy(
        fontSize = 50.sp,
        lineHeight = 50.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-2).sp
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)) {
        heroWords.forEachIndexed { i, word ->
            Text(
                text = word,
                style = if (i % 2 == 0) big else big.copy(drawStyle = Stroke(width = 3f)),
                color = if (i % 2 == 0) ink else muted.copy(alpha = 0.75f),
                maxLines = 1)
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(Res.string.hafara_login_subtitle, provider),
            style = AppTheme.typography.bodyLarge,
            color = muted)

        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(line))
        NumberedRow("01", stringResource(Res.string.hafara_login_feature_songs), line)
        NumberedRow("02", stringResource(Res.string.hafara_login_feature_library), line)
        NumberedRow("03", stringResource(Res.string.hafara_login_feature_lyrics), line)

        Spacer(Modifier.height(28.dp))
        MillenniumButton(
            onClick = onLogin,
            loading = isLoggingIn,
            modifier = Modifier.fillMaxWidth().height(54.dp)) {
            Text(
                stringResource(Res.string.hafara_login_action, provider),
                fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.hafara_login_note, provider),
            style = AppTheme.typography.bodySmall,
            color = muted.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun NumberedRow(number: String, text: String, line: androidx.compose.ui.graphics.Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = number,
                style = AppTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = AppTheme.colors.onSurfaceVariant,
                modifier = Modifier.width(30.dp))
            Text(
                text = text,
                style = AppTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = AppTheme.colors.onSurface)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(line))
    }
}
