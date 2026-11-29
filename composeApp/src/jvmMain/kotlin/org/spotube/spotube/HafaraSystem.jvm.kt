package org.spotube.spotube

actual fun hafaraReportProblem() {
    openUrlInBrowser(HAFARA_ISSUES_URL)
}

actual val hafaraSupportsSelfUpdate: Boolean = false

actual suspend fun hafaraDownloadAndInstall(
    assets: List<Pair<String, String>>,
    onProgress: (Float) -> Unit
): Boolean = false
