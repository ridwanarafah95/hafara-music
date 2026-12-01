/*
 * Hafara: platform hooks for the 2.2 features (share card, audio effects, network, backup).
 * Based on Spotube, licensed under the GNU Affero General Public License v3 or later.
 */

package org.spotube.spotube

import kotlinx.coroutines.flow.StateFlow

/** Renders a 1080x1920 "Diputar di Hafara" card and opens the share sheet. */
expect suspend fun hafaraShareTrackCard(title: String, artist: String, coverUrl: String?): Boolean

/** Equalizer band centre frequencies in Hz (empty when unsupported) and the level range in millibels. */
expect fun hafaraEqBandsHz(): List<Int>
expect fun hafaraEqRange(): IntRange

/** Applies equalizer/bass boost to the current audio session. Cheap; call on change only. */
expect fun hafaraApplyAudioFx(enabled: Boolean, bands: List<Int>, bassBoost: Int)

/** Fade length (seconds) at the end/start of each song; 0 = off. */
expect fun hafaraSetCrossfade(seconds: Int)

/** True while the device is online (event-driven, no polling). */
expect val hafaraOnline: StateFlow<Boolean>

/** True when the active network is metered (mobile data / hotspot). */
expect fun hafaraIsMetered(): Boolean
/** Android API level (0 elsewhere), for anonymous stats. */
expect fun hafaraSdkInt(): Int

/** Writes [json] to the backup file; returns its path or null. */
expect suspend fun hafaraWriteBackup(json: String): String?

/** Reads the backup file, or null when there is none. */
expect suspend fun hafaraReadBackup(): String?

const val HAFARA_DOWNLOAD_URL = "https://ridwanarafah95.github.io/hafara-music/"
