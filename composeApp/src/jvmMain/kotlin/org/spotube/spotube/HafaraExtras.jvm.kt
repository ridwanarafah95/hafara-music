package org.spotube.spotube

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

actual suspend fun hafaraShareTrackCard(title: String, artist: String, coverUrl: String?): Boolean = false
actual fun hafaraEqBandsHz(): List<Int> = emptyList()
actual fun hafaraEqRange(): IntRange = -1500..1500
actual fun hafaraApplyAudioFx(enabled: Boolean, bands: List<Int>, bassBoost: Int) {}
actual fun hafaraSetCrossfade(seconds: Int) {}
actual val hafaraOnline: StateFlow<Boolean> = MutableStateFlow(true)
actual fun hafaraIsMetered(): Boolean = false
actual fun hafaraSdkInt(): Int = 0

private val backupFile get() = File(System.getProperty("user.home"), "hafara-cadangan.json")
actual suspend fun hafaraWriteBackup(json: String): String? =
    runCatching { backupFile.writeText(json); backupFile.absolutePath }.getOrNull()
actual suspend fun hafaraReadBackup(): String? =
    runCatching { backupFile.takeIf { it.exists() }?.readText() }.getOrNull()
