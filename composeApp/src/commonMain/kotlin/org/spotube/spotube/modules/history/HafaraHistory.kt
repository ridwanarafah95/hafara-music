/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.modules.history

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.spotube.plugin_interfaces.plugin_apis.metadata.track.MetadataTrack
import org.spotube.spotube.core.audioplayer.AudioPlayerQueue
import org.spotube.spotube.core.audioplayer.QueueEntry
import org.spotube.spotube.core.db.Database
import kotlin.time.Clock

/**
 * Hafara: local play history. One small write per song change; nothing runs while idle.
 * Kept on the device only.
 */
class HafaraHistory(private val database: Database, queue: AudioPlayerQueue) {
    @Serializable
    data class Entry(
        val id: String,
        val title: String,
        val artist: String,
        val cover: String? = null,
        val at: Long,
        /** Full track JSON so "Lanjutkan putar" can start it again. */
        val track: String? = null)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val key = stringPreferencesKey("history")
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(Entry.serializer())

    private val _entries = MutableStateFlow<List<Entry>>(emptyList())
    val entries: StateFlow<List<Entry>> = _entries.asStateFlow()

    init {
        scope.launch {
            val stored = runCatching {
                database.hafaraHistoryDataStore.data.first()[key]?.let { json.decodeFromString(serializer, it) }
            }.getOrNull().orEmpty()
            _entries.value = stored
            queue.currentQueueEntryFlow
                .mapNotNull { (it as? QueueEntry.StreamingTrack)?.track }
                .distinctUntilChangedBy { it.id }
                .collect { record(it) }
        }
    }

    private suspend fun record(track: MetadataTrack) {
        val last = _entries.value.firstOrNull()
        if (last?.id == track.id) return
        val entry = Entry(
            id = track.id,
            title = track.title,
            artist = track.artists.joinToString(", ") { it.name },
            cover = (track.thumbnails ?: track.album?.thumbnails)?.maxByOrNull { it.width }?.url,
            at = Clock.System.now().toEpochMilliseconds(),
            track = runCatching { json.encodeToString(MetadataTrack.serializer(), track) }.getOrNull())
        save((listOf(entry) + _entries.value).take(MAX))
    }

    private suspend fun save(list: List<Entry>) {
        _entries.value = list
        runCatching {
            database.hafaraHistoryDataStore.edit { it[key] = json.encodeToString(serializer, list) }
        }
    }

    fun restore(list: List<Entry>) {
        scope.launch { save(list.sortedByDescending { it.at }.take(MAX)) }
    }

    fun clear() {
        scope.launch { save(emptyList()) }
    }

    /** Unique recent tracks (newest first) that can be played again. */
    fun recentTracks(limit: Int = 12): List<MetadataTrack> =
        _entries.value.asSequence().distinctBy { it.id }.mapNotNull { e ->
            e.track?.let { runCatching { json.decodeFromString(MetadataTrack.serializer(), it) }.getOrNull() }
        }.take(limit).toList()

    data class Recap(val plays: Int, val topSongs: List<Pair<Entry, Int>>, val topArtists: List<Pair<String, Int>>)

    /** Plays since [sinceMs]. */
    fun recap(sinceMs: Long): Recap {
        val list = _entries.value.filter { it.at >= sinceMs }
        val songs = list.groupBy { it.id }.map { (_, v) -> v.first() to v.size }.sortedByDescending { it.second }.take(5)
        val artists = list.flatMap { e -> e.artist.split(", ").filter { it.isNotBlank() } }
            .groupingBy { it }.eachCount().toList().sortedByDescending { it.second }.take(5)
        return Recap(list.size, songs, artists)
    }

    private companion object {
        const val MAX = 500
    }
}
