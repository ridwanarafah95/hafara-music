/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.modules.settings.sections

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.composeunstyled.Text
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.koin.compose.koinInject
import org.spotube.millennium.composables.MillenniumButton
import org.spotube.millennium.composables.MillenniumButtonStyle
import org.spotube.spotube.core.ui.theming.AppTheme
import org.spotube.spotube.hafaraEqBandsHz
import org.spotube.spotube.hafaraEqRange
import org.spotube.spotube.hafaraReadBackup
import org.spotube.spotube.hafaraWriteBackup
import org.spotube.spotube.modules.history.HafaraHistory
import org.spotube.spotube.modules.settings.SettingsRepository
import org.spotube.spotube.modules.settings.SettingsViewModel
import org.spotube.spotube.modules.settings.UserSettings
import org.spotube.spotube.modules.settings.components.SelectionSettingCard
import org.spotube.spotube.modules.settings.components.SettingCardItem
import org.spotube.spotube.modules.settings.components.SwitchSettingCard
import org.spotube.spotube.resources.iconsax.Iconsax
import org.spotube.spotube.resources.iconsax.IconsaxMusic
import org.spotube.spotube.resources.iconsax.IconsaxRefreshArrow2
import org.spotube.spotube.resources.iconsax.IconsaxDirectboxReceive
import kotlin.math.ln

/** Hafara: equalizer presets as gain (dB) over frequency; mapped onto the device's bands. */
object HafaraAudio {
    val PRESETS: List<Pair<String, String>> = listOf(
        "off" to "Mati",
        "bass" to "Bass",
        "vocal" to "Vokal",
        "pop" to "Pop",
        "rock" to "Rock",
        "acoustic" to "Akustik",
        "night" to "Malam (pelan & lembut)",
    )

    private fun gainDb(preset: String, hz: Int): Double {
        val o = ln(hz.coerceAtLeast(20) / 1000.0) / ln(2.0) // octaves from 1 kHz
        return when (preset) {
            "bass" -> if (o < -2) 6.0 else if (o < -1) 3.0 else 0.0
            "vocal" -> if (o < -2.5) -2.0 else if (o in -0.5..2.0) 4.0 else 0.0
            "pop" -> if (o < -2) 2.0 else if (o in -1.0..1.5) 3.0 else -1.0
            "rock" -> if (o < -1.5) 5.0 else if (o > 1.5) 4.0 else -1.0
            "acoustic" -> if (o < -2) 3.0 else if (o > 1) 3.0 else 1.0
            "night" -> if (o < -2) -3.0 else if (o > 2) -4.0 else 0.0
            else -> 0.0
        }
    }

    /** Band levels in millibels for [preset], clamped to the device range. */
    fun levels(preset: String): List<Int> {
        val range = hafaraEqRange()
        return hafaraEqBandsHz().map { hz ->
            (gainDb(preset, hz) * 100).toInt().coerceIn(range.first, range.last)
        }
    }

    val BASS = listOf(0 to "Mati", 300 to "Ringan", 600 to "Sedang", 1000 to "Kuat")
    val FADE = listOf(0 to "Mati", 3 to "3 detik", 6 to "6 detik", 10 to "10 detik")
}

internal fun LazyListScope.hafaraAudioSection(settings: UserSettings, settingsViewModel: SettingsViewModel) {
    settingsSectionHeaderText("Suara")
    settingsSectionCard(
        items = buildList {
            if (hafaraEqBandsHz().isNotEmpty()) {
                add {
                    SelectionSettingCard(
                        title = "Equalizer",
                        subtitle = "Atur warna suara sesuai selera",
                        selectedOption = settings.hafaraEqPreset,
                        options = HafaraAudio.PRESETS.map { it.first },
                        optionLabel = { key -> HafaraAudio.PRESETS.first { it.first == key }.second },
                        onOptionSelected = { key -> settingsViewModel.updateSettings { copy(hafaraEqPreset = key) } },
                        icon = { SettingsItemIcon(Iconsax.IconsaxMusic, "Equalizer", Color(0xFF22D3C5)) })
                }
                add {
                    SelectionSettingCard(
                        title = "Bass boost",
                        selectedOption = settings.hafaraBassBoost,
                        options = HafaraAudio.BASS.map { it.first },
                        optionLabel = { v -> HafaraAudio.BASS.first { it.first == v }.second },
                        onOptionSelected = { v -> settingsViewModel.updateSettings { copy(hafaraBassBoost = v) } },
                        icon = { SettingsItemIcon(Iconsax.IconsaxMusic, "Bass boost", Color(0xFF7C5CFF)) })
                }
            }
            add {
                SelectionSettingCard(
                    title = "Transisi antarlagu",
                    subtitle = "Suara memudar halus di akhir dan awal lagu",
                    selectedOption = settings.hafaraCrossfadeSec,
                    options = HafaraAudio.FADE.map { it.first },
                    optionLabel = { v -> HafaraAudio.FADE.first { it.first == v }.second },
                    onOptionSelected = { v -> settingsViewModel.updateSettings { copy(hafaraCrossfadeSec = v) } },
                    icon = { SettingsItemIcon(Iconsax.IconsaxRefreshArrow2, "Transisi", Color(0xFFE0A33A)) })
            }
            add {
                SwitchSettingCard(
                    title = "Hemat kuota",
                    subtitle = "Kualitas audio lebih rendah saat memakai data seluler",
                    checked = settings.hafaraDataSaver,
                    onCheckedChange = { on -> settingsViewModel.updateSettings { copy(hafaraDataSaver = on) } },
                    icon = { SettingsItemIcon(Iconsax.IconsaxDirectboxReceive, "Hemat kuota", Color(0xFF3FB950)) })
            }
        })
    item(key = "hafara_backup") { HafaraBackupCard() }
}

private val backupJson = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = true }

@kotlinx.serialization.Serializable
private data class HafaraBackup(
    val version: Int = 1,
    val settings: UserSettings,
    val history: List<HafaraHistory.Entry> = emptyList())

/** Hafara: save / restore settings and play history to a file the user picks. */
@Composable
private fun HafaraBackupCard() {
    val repo: SettingsRepository = koinInject()
    val history: HafaraHistory = koinInject()
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Simpan pengaturan & riwayat ke file, atau pulihkan dari file.") }
    androidx.compose.foundation.layout.Box(
        androidx.compose.ui.Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        SettingCardItem(
            title = "Cadangkan & pulihkan",
            subtitle = status,
            icon = { SettingsItemIcon(Iconsax.IconsaxDirectboxReceive, "Cadangan", Color(0xFF8B949E)) },
            trailingContent = {
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
                ) {
                    MillenniumButton(onClick = {
                        scope.launch {
                            val data = HafaraBackup(settings = repo.getCurrentSettings(), history = history.entries.value)
                            val saved = hafaraWriteBackup(backupJson.encodeToString(HafaraBackup.serializer(), data))
                            status = if (saved != null) "Cadangan tersimpan." else "Batal atau gagal menyimpan."
                        }
                    }, style = MillenniumButtonStyle.Secondary) { Text("Simpan", style = AppTheme.typography.labelLarge) }
                    MillenniumButton(onClick = {
                        scope.launch {
                            val text = hafaraReadBackup()
                            val data = text?.let { runCatching { backupJson.decodeFromString(HafaraBackup.serializer(), it) }.getOrNull() }
                            status = if (data == null) "File cadangan tidak terbaca." else {
                                repo.updateSettings(data.settings)
                                history.restore(data.history)
                                "Cadangan dipulihkan."
                            }
                        }
                    }, style = MillenniumButtonStyle.Secondary) { Text("Pulihkan", style = AppTheme.typography.labelLarge) }
                }
            })
    }
}
