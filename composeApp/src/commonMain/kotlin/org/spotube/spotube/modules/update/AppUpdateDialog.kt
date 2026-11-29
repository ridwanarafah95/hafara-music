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

package org.spotube.spotube.modules.update

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import com.composeunstyled.Text
import com.mikepenz.markdown.m3.Markdown
import org.jetbrains.compose.resources.stringResource
import org.spotube.millennium.composables.MillenniumAlertDialog
import org.spotube.millennium.composables.MillenniumButton
import org.spotube.millennium.composables.MillenniumButtonStyle
import spotube.composeapp.generated.resources.Res
import spotube.composeapp.generated.resources.app_update_dialog_no_notes
import spotube.composeapp.generated.resources.app_update_dialog_title
import spotube.composeapp.generated.resources.update_action_ignore
import spotube.composeapp.generated.resources.update_action_update

/**
 * Prompts the user that a newer Spotube release is available on GitHub. [onUpdate]
 * should take the user to the downloads page; [onIgnore] persistently silences this
 * specific release tag so the check moves on to the next newer one.
 */
@Composable
fun AppUpdateDialog(
    update: AvailableAppUpdate,
    onDismiss: () -> Unit,
    onIgnore: () -> Unit,
    onUpdate: () -> Unit,
    progress: Float? = null,
    failed: Boolean = false,
    onOpenPage: () -> Unit = {}) {
    MillenniumAlertDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.app_update_dialog_title, update.tag)) },
        content = {
            androidx.compose.foundation.layout.Column(
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
            ) {
                if (update.releaseNotesMarkdown.isNotBlank()) {
                    SelectionContainer {
                        Markdown(content = update.releaseNotesMarkdown)
                    }
                } else {
                    Text(stringResource(Res.string.app_update_dialog_no_notes))
                }
                // Hafara: in-app download progress
                if (progress != null) {
                    Text("Mengunduh pembaruan… ${(progress * 100).toInt()}%")
                    val colors = org.spotube.millennium.theme.MillenniumTheme.colors
                    androidx.compose.foundation.layout.Box(
                        Modifier.fillMaxWidth().height(6.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(3.dp))
                            .background(colors.border)
                    ) {
                        androidx.compose.foundation.layout.Box(
                            Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(6.dp)
                                .background(colors.accent)
                        )
                    }
                }
                if (failed) {
                    Text("Unduhan gagal. Coba lagi, atau buka halaman unduhan.")
                }
            }
        }) {
        if (failed) {
            MillenniumButton(onClick = onOpenPage, style = MillenniumButtonStyle.Secondary) {
                Text("Buka halaman")
            }
        } else {
            MillenniumButton(
                onClick = onIgnore,
                enabled = progress == null,
                style = MillenniumButtonStyle.Secondary) {
                Text(stringResource(Res.string.update_action_ignore))
            }
        }
        MillenniumButton(onClick = onUpdate, enabled = progress == null) {
            Text(if (failed) "Coba lagi" else stringResource(Res.string.update_action_update))
        }
    }
}
