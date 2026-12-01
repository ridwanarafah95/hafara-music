/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.modules.stats

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import co.touchlab.kermit.Logger
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.spotube.spotube.AppBuildInfo
import org.spotube.spotube.core.audioplayer.AudioPlayerInterface
import org.spotube.spotube.core.audioplayer.PlayerState
import org.spotube.spotube.core.db.Database
import org.spotube.spotube.core.network.HttpClientFactory
import org.spotube.spotube.hafaraSdkInt
import org.spotube.spotube.modules.settings.SettingsRepository
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

/** Hafara: Worker that receives the anonymous pings (blank = stats off). */
const val HAFARA_STATS_URL = "https://hafara-stats.ridwanarafah95.workers.dev"

/** Set by the UI while the app window is in the foreground. */
object HafaraAppVisible {
    val state = MutableStateFlow(false)
}

/**
 * Anonymous "device active" ping: a random install id, app version, Android version and whether
 * music is playing. Sent only while the app is visible or playing, at most once per 5 minutes,
 * and never when the user turns "Statistik anonim" off. No account, track or IP data is sent.
 */
class HafaraStats(
    private val database: Database,
    settingsRepository: SettingsRepository,
    player: AudioPlayerInterface,
    httpClientFactory: HttpClientFactory) {
    private val logger = Logger.withTag("HafaraStats")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val http = httpClientFactory.json
    private val idKey = stringPreferencesKey("stats_id")
    private var lastPing = 0L
    private val playing = MutableStateFlow(false)

    init {
        if (HAFARA_STATS_URL.isNotBlank()) {
            scope.launch {
                player.playerStateFlow.collect { playing.value = it == PlayerState.PLAYING }
            }
            scope.launch {
                combine(HafaraAppVisible.state, playing, settingsRepository.userSettings) { v, p, s ->
                    s.hafaraStats && (v || p)
                }.distinctUntilChanged().collectLatest { active ->
                    while (active) {
                        val now = Clock.System.now().toEpochMilliseconds()
                        if (now - lastPing >= 60_000) send()
                        delay(5.minutes)
                    }
                }
            }
        }
    }

    private suspend fun installId(): String {
        database.hafaraHistoryDataStore.data.first()[idKey]?.let { return it }
        val id = (0 until 16).joinToString("") { Random.nextInt(256).toString(16).padStart(2, '0') }
        database.hafaraHistoryDataStore.edit { it[idKey] = id }
        return id
    }

    private suspend fun send() {
        runCatching {
            val body = buildJsonObject {
                put("id", JsonPrimitive(installId()))
                put("v", JsonPrimitive(AppBuildInfo.VERSION))
                put("sdk", JsonPrimitive(hafaraSdkInt()))
                put("play", JsonPrimitive(playing.value))
            }
            http.post("$HAFARA_STATS_URL/ping") {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.UserAgent, "HafaraMusic/${AppBuildInfo.VERSION}")
                setBody(body.toString())
            }
            lastPing = Clock.System.now().toEpochMilliseconds()
        }.onFailure { logger.d { "ping skipped: ${it.message}" } }
    }
}
