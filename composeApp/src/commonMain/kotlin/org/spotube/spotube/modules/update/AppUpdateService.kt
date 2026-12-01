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

import org.spotube.spotube.core.network.HttpClientFactory
import co.touchlab.kermit.Logger
import org.spotube.spotube.AppBuildInfo
import org.spotube.spotube.modules.settings.SettingsRepository
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

data class AvailableAppUpdate(
    val tag: String,
    val releaseNotesMarkdown: String,
    /** Hafara: release files as name to download URL. */
    val assets: List<Pair<String, String>> = emptyList())

/**
 * Checks GitHub for a newer app release once on startup and exposes it for the UI to
 * surface via [org.spotube.spotube.modules.update.AppUpdateDialog]. This is an
 * app-scoped singleton (not a ViewModel) since the check runs once for the whole
 * process, independent of any screen's lifecycle.
 */
class AppUpdateService(
    private val settingsRepository: SettingsRepository,
    httpClientFactory: HttpClientFactory) : KoinComponent {
    private val logger = Logger.withTag("AppUpdateService")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val httpClient = httpClientFactory.json

    private val _availableUpdate = MutableStateFlow<AvailableAppUpdate?>(null)
    val availableUpdate: StateFlow<AvailableAppUpdate?> = _availableUpdate.asStateFlow()

    init {
        scope.launch {
            checkForUpdate()
        }
    }

    /** Hafara: state of the manual "Cek update" button in Settings. */
    enum class ManualCheck { Idle, Checking, UpToDate, Found, Failed }

    private val _manualCheck = MutableStateFlow(ManualCheck.Idle)
    val manualCheck: StateFlow<ManualCheck> = _manualCheck.asStateFlow()

    /** Hafara: check now from Settings; ignores a version the user skipped earlier. */
    fun checkNow() {
        if (_manualCheck.value == ManualCheck.Checking) return
        _manualCheck.value = ManualCheck.Checking
        scope.launch {
            _manualCheck.value = when (checkForUpdate(manual = true)) {
                true -> ManualCheck.Found
                false -> ManualCheck.UpToDate
                null -> ManualCheck.Failed
            }
        }
    }

    /** Returns true if an update was found, false if up to date, null on error. */
    private suspend fun checkForUpdate(manual: Boolean = false): Boolean? {
        try {
            // Read directly from DataStore so the check honors persisted preferences,
            // rather than the repository StateFlow's default value during startup.
            val settings = settingsRepository.getCurrentSettings()
            // Hafara: always check (the toggle is hidden); RELEASES_API_URL points at the Hafara repo.

            val currentVersion = AppReleaseSelector.parseTag(AppBuildInfo.VERSION)
                ?: run {
                    logger.w { "Ignoring update check for invalid app version: ${AppBuildInfo.VERSION}" }
                    return null
                }

            val releases = httpClient.get(AppBuildInfo.RELEASES_API_URL) {
                header(HttpHeaders.Accept, "application/vnd.github+json")
                header(HttpHeaders.UserAgent, "HafaraMusic/${AppBuildInfo.VERSION}")
            }.body<List<GitHubRelease>>()

            val ignored = if (manual) null else settings.ignoredAppUpdateVersion
            val release = AppReleaseSelector.select(currentVersion, releases, ignored)
            if (release != null) {
                _availableUpdate.value = AvailableAppUpdate(
                    tag = release.tagName,
                    releaseNotesMarkdown = release.body.orEmpty(),
                    assets = release.assets.map { it.name to it.downloadUrl })
                return true
            }
            return false
        } catch (e: Exception) {
            logger.w(e) { "Failed to check for app updates" }
            return null
        }
    }

    fun ignoreUpdate() {
        val update = _availableUpdate.value ?: return
        _availableUpdate.value = null
        scope.launch {
            runCatching {
                val settings = settingsRepository.getCurrentSettings()
                settingsRepository.updateSettings(settings.copy(ignoredAppUpdateVersion = update.tag))
            }.onFailure { e ->
                logger.e(e) { "Failed to persist ignored app version" }
            }
        }
    }

    fun dismissUpdate() {
        if (_installProgress.value != null) return
        _availableUpdate.value = null
    }

    /** Hafara: download progress 0..1 while an in-app update is being fetched, else null. */
    private val _installProgress = MutableStateFlow<Float?>(null)
    val installProgress: StateFlow<Float?> = _installProgress.asStateFlow()

    private val _installFailed = MutableStateFlow(false)
    val installFailed: StateFlow<Boolean> = _installFailed.asStateFlow()

    /** Hafara: download the APK and open the system installer; falls back to the releases page. */
    fun installUpdate() {
        val update = _availableUpdate.value ?: return
        if (_installProgress.value != null) return
        if (!org.spotube.spotube.hafaraSupportsSelfUpdate || update.assets.isEmpty()) {
            openReleasesPage()
            _availableUpdate.value = null
            return
        }
        _installFailed.value = false
        _installProgress.value = 0f
        scope.launch {
            val ok = runCatching {
                org.spotube.spotube.hafaraDownloadAndInstall(update.assets) { _installProgress.value = it }
            }.onFailure { logger.w(it) { "In-app update failed" } }.getOrDefault(false)
            _installProgress.value = null
            if (ok) _availableUpdate.value = null else _installFailed.value = true
        }
    }

    fun openReleasesPage() {
        runCatching { org.spotube.spotube.openUrlInBrowser(HAFARA_RELEASES_PAGE) }
    }

    companion object {
        const val HAFARA_RELEASES_PAGE = "https://github.com/ridwanarafah95/hafara-music/releases/latest"
    }
}

