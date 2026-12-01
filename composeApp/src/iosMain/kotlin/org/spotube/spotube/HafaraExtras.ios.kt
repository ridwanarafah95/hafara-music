package org.spotube.spotube

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

actual suspend fun hafaraShareTrackCard(title: String, artist: String, coverUrl: String?): Boolean = false
actual fun hafaraEqBandsHz(): List<Int> = emptyList()
actual fun hafaraEqRange(): IntRange = -1500..1500
actual fun hafaraApplyAudioFx(enabled: Boolean, bands: List<Int>, bassBoost: Int) {}
actual fun hafaraSetCrossfade(seconds: Int) {}
actual val hafaraOnline: StateFlow<Boolean> = MutableStateFlow(true)
actual fun hafaraIsMetered(): Boolean = false
actual fun hafaraSdkInt(): Int = 0
actual suspend fun hafaraWriteBackup(json: String): String? = null
actual suspend fun hafaraReadBackup(): String? = null
