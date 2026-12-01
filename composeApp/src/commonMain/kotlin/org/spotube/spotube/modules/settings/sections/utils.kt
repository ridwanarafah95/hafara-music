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

package org.spotube.spotube.modules.settings.sections


import org.spotube.millennium.composables.MillenniumIcon
import org.spotube.millennium.composables.MillenniumSeparator
import org.spotube.millennium.theme.MillenniumTheme
import org.spotube.millennium.theme.millenniumPanelBrush
import org.spotube.millennium.theme.millenniumSurface
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape

import org.spotube.spotube.core.ui.theming.AppTheme

import com.composeunstyled.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.spotube.plugin_interfaces.plugin_apis.audio.AudioFormat
import org.spotube.plugin_interfaces.plugin_apis.audio.AudioQuality
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import spotube.composeapp.generated.resources.Res
import spotube.composeapp.generated.resources.settings_audio_format_label
import spotube.composeapp.generated.resources.settings_audio_quality_lossless
import spotube.composeapp.generated.resources.settings_audio_quality_lossy

private val standardLossyQualities = listOf(
    AudioQuality.Lossy(bitrate = 44_000),
    AudioQuality.Lossy(bitrate = 96_000),
    AudioQuality.Lossy(bitrate = 128_000),
    AudioQuality.Lossy(bitrate = 256_000))

internal val streamingFormatPresets = listOf(
    AudioFormat(
        codec = "opus",
        container = "webm",
        qualities = standardLossyQualities),
    AudioFormat(
        codec = "aac",
        container = "mp4",
        qualities = standardLossyQualities),
    AudioFormat(
        codec = "vorbis",
        container = "ogg",
        qualities = standardLossyQualities)
)

internal val downloadFormatPresets = listOf(
    AudioFormat(
        codec = "aac",
        container = "mp4",
        qualities = standardLossyQualities),
    AudioFormat(
        codec = "mp3",
        container = "mp3",
        qualities = standardLossyQualities),
    AudioFormat(
        codec = "opus",
        container = "webm",
        qualities = standardLossyQualities),
    AudioFormat(
        codec = "flac",
        container = "flac",
        qualities = listOf(
            AudioQuality.Lossless(sampleRate = 44_100, channels = 2),
            AudioQuality.Lossless(sampleRate = 48_000, channels = 2))))

/** Hafara: header with a literal title (Hafara sections are Indonesian-only). */
internal fun LazyListScope.settingsSectionHeaderText(title: String) {
    item {
        Text(
            text = title.uppercase(),
            style = AppTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            fontWeight = FontWeight.Bold,
            color = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 4.dp)
        )
    }
}

internal fun LazyListScope.settingsSectionHeader(title: StringResource) {
    item {
        Text(
            text = stringResource(title).uppercase(),
            style = AppTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            fontWeight = FontWeight.Bold,
            color = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 4.dp)
        )
    }
}

/**
 * A page-level title for a settings destination (used by the large-screen sidebar
 * layout, where each section is its own page rather than one entry in a long list).
 */
@Composable
internal fun SettingsPageTitle(title: StringResource) {
    Text(
        text = stringResource(title),
        style = AppTheme.typography.headlineSmall,
        fontWeight = FontWeight.SemiBold,
        color = AppTheme.colors.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
internal fun SettingsItemIcon(
    imageVector: ImageVector,
    contentDescription: String,
    tint: Color = AppTheme.colors.primary) {
    // Hafara 2.0: a quiet monochrome icon, no tinted box.
    Box(modifier = Modifier.padding(4.dp)) {
        MillenniumIcon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = AppTheme.colors.onSurfaceVariant)
    }
}

internal fun availableAudioFormats(current: AudioFormat, presets: List<AudioFormat>): List<AudioFormat> {
    val options = mutableListOf(current)
    presets.forEach { preset ->
        val alreadyIncluded = options.any {
            it.codec.equals(preset.codec, ignoreCase = true) &&
                it.container.equals(preset.container, ignoreCase = true)
        }
        if (!alreadyIncluded) {
            options += preset
        }
    }
    return options
}

internal fun availableAudioQualities(format: AudioFormat, current: AudioQuality): List<AudioQuality> {
    val options = format.qualities.toMutableList()
    if (options.none { it == current }) {
        options += current
    }
    return options
}

@Composable
internal fun AudioFormat.displayLabel(): String {
    return stringResource(Res.string.settings_audio_format_label, codec.uppercase(), container.uppercase())
}

internal fun AudioFormat.preferredQuality(): AudioQuality {
    return qualities.lastOrNull() ?: AudioQuality.Lossy(bitrate = 256_000)
}

internal fun AudioFormat.resolveQuality(preferred: AudioQuality): AudioQuality {
    return qualities.firstOrNull { it == preferred } ?: preferredQuality()
}

@Composable
internal fun AudioQuality.displayLabel(): String {
    return when (this) {
        is AudioQuality.Lossy -> stringResource(Res.string.settings_audio_quality_lossy, bitrate / 1000)
        is AudioQuality.Lossless -> {
            val sampleRateLabel = if (sampleRate % 1000 == 0) {
                "${sampleRate / 1000}"
            } else {
                "${sampleRate / 1000.0}"
            }
            stringResource(Res.string.settings_audio_quality_lossless, sampleRateLabel, channels)
        }
    }
}

internal fun normalizePath(path: String): String {
    return path.trim().trimEnd('/', '\\')
}

internal fun LazyListScope.settingsSectionCard(
    items: List<@Composable () -> Unit>) {
    item {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // Hafara 2.0: plain rows with hairlines, no card, border or shadow.
                .padding(horizontal = 6.dp)
        ) {
            items.forEachIndexed { index, content ->
                if (index > 0) {
                    MillenniumSeparator()
                }
                content()
            }
        }
    }
}

