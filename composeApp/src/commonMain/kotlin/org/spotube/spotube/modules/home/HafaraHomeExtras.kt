/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.modules.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composeunstyled.Text
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.koinInject
import org.spotube.millennium.theme.MillenniumTheme
import org.spotube.spotube.core.audioplayer.AudioPlayerQueue
import org.spotube.spotube.core.audioplayer.QueueEntry
import org.spotube.spotube.core.ui.theming.AppTheme
import org.spotube.spotube.modules.history.HafaraHistory
import kotlin.time.Clock

/** Hafara: horizontal row of recently played songs; tap to play from there. */
@Composable
fun HafaraContinueListening() {
    val history: HafaraHistory = koinInject()
    val queue: AudioPlayerQueue = koinInject()
    val entries by history.entries.collectAsStateWithLifecycle()
    val tracks = remember(entries) { history.recentTracks(12) }
    if (tracks.size < 2) return
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Text(
            "Lanjutkan putar",
            style = AppTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = AppTheme.colors.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(tracks, key = { _, t -> t.id }) { index, t ->
                Column(
                    Modifier.width(120.dp).clickable {
                        scope.launch {
                            queue.load(
                                entries = tracks.map { QueueEntry.StreamingTrack(track = it, url = "") },
                                autoPlay = true,
                                startPosition = index)
                        }
                    }
                ) {
                    coil3.compose.AsyncImage(
                        model = (t.thumbnails ?: t.album?.thumbnails)?.maxByOrNull { it.width }?.url,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(120.dp).clip(RoundedCornerShape(8.dp))
                            .background(MillenniumTheme.colors.inset))
                    Spacer(Modifier.height(6.dp))
                    Text(t.title, style = AppTheme.typography.labelLarge, color = AppTheme.colors.onSurface,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(t.artists.joinToString(", ") { it.name }, style = AppTheme.typography.labelSmall,
                        color = AppTheme.colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Hafara: "Recap bulan ini" card with top songs/artists, shareable as a story card. */
@Composable
fun HafaraRecapCard() {
    val history: HafaraHistory = koinInject()
    val entries by history.entries.collectAsStateWithLifecycle()
    val recap = remember(entries) {
        val now = Clock.System.now()
        val dt = now.toLocalDateTime(TimeZone.currentSystemDefault())
        // start of this month (approximate by subtracting elapsed days)
        val since = now.toEpochMilliseconds() - (dt.day - 1L) * 86_400_000L -
            (dt.hour * 3600L + dt.minute * 60L + dt.second) * 1000L
        history.recap(since)
    }
    if (recap.plays < 5) return
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF0E3B3A), Color(0xFF14181F))))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Recap bulan ini", style = AppTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = Color.White, modifier = Modifier.weight(1f))
            Text("Bagikan", style = AppTheme.typography.labelLarge, color = Color(0xFF22D3C5),
                modifier = Modifier.clickable {
                    val top = recap.topSongs.firstOrNull()?.first ?: return@clickable
                    scope.launch {
                        org.spotube.spotube.hafaraShareTrackCard(
                            title = "Lagu teratasku: ${top.title}",
                            artist = "${recap.plays} lagu diputar bulan ini · ${top.artist}",
                            coverUrl = top.cover)
                    }
                }.padding(4.dp))
        }
        Text("${recap.plays} kali putar", style = AppTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
        recap.topSongs.take(3).forEachIndexed { i, (e, n) ->
            Text("${i + 1}. ${e.title} – ${e.artist} ($n×)", style = AppTheme.typography.labelLarge,
                color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (recap.topArtists.isNotEmpty()) {
            Text("Artis favorit: " + recap.topArtists.take(3).joinToString(", ") { it.first },
                style = AppTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f),
                maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}
