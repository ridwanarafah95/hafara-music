/*
 * Hafara: platform hooks for problem reports and in-app updates.
 * Based on Spotube, licensed under the GNU Affero General Public License v3 or later.
 */

package org.spotube.spotube

/** Opens the share sheet with app/device info, the last crash and recent warnings/errors. */
expect fun hafaraReportProblem()

/** True when the app can download and hand an update straight to the system installer. */
expect val hafaraSupportsSelfUpdate: Boolean

/**
 * Downloads the best-matching asset from [assets] (name to URL) and opens the system installer.
 * [onProgress] gets 0..1. Returns false when nothing suitable could be installed.
 */
expect suspend fun hafaraDownloadAndInstall(
    assets: List<Pair<String, String>>,
    onProgress: (Float) -> Unit
): Boolean

const val HAFARA_ISSUES_URL = "https://github.com/ridwanarafah95/hafara-music/issues/new"
