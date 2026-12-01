/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.modules.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.composeunstyled.Text
import org.spotube.millennium.composables.MillenniumAlertDialog
import org.spotube.millennium.composables.MillenniumButton

/** Hafara: in-app changelog (no network). Newest first; keep entries short. */
object HafaraChangelog {
    val entries: List<Pair<String, List<String>>> = listOf(
        "2.2.0" to listOf(
            "Kartu bagikan lagu ke Story IG/WA",
            "Equalizer, bass boost, dan crossfade antarlagu",
            "Riwayat putar, \"Lanjutkan putar\", dan Recap bulanan",
            "Mode hemat kuota di data seluler + penanda offline",
            "Cadangkan & pulihkan pengaturan dan riwayat putar",
            "Lirik layar penuh dan tampilan baru",
        ),
        "2.1.2" to listOf(
            "Tombol \"Cek update\" di Pengaturan",
            "Layar \"Apa yang baru\" setelah update",
        ),
    )

    /** Notes for [version] (exact match on major.minor.patch), or null. */
    fun notesFor(version: String): List<String>? =
        entries.firstOrNull { version.startsWith(it.first) }?.second
}

@Composable
fun HafaraWhatsNewDialog(version: String, notes: List<String>, onDismiss: () -> Unit) {
    MillenniumAlertDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = { Text("Apa yang baru di $version") },
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                notes.forEach { Text("•  $it") }
            }
        }) {
        MillenniumButton(onClick = onDismiss) { Text("Mantap") }
    }
}
