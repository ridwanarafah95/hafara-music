/*
 * Hafara: Android side of problem reports and in-app updates.
 * Based on Spotube, licensed under the GNU Affero General Public License v3 or later.
 */

package org.spotube.spotube

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Keeps the stack trace of the last crash so the next problem report can include it. */
object HafaraCrash {
    private const val FILE = "hafara-last-crash.txt"

    fun install(context: Context) {
        val app = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                File(app.filesDir, FILE).writeText(
                    "Waktu: ${java.util.Date()}\nVersi: ${AppBuildInfo.VERSION}\nThread: ${thread.name}\n\n" +
                        error.stackTraceToString().take(20_000)
                )
            }
            previous?.uncaughtException(thread, error)
        }
    }

    fun lastCrash(context: Context): String? =
        runCatching { File(context.filesDir, FILE).takeIf { it.exists() }?.readText() }.getOrNull()
}

private fun appContext(): Context = GlobalContext.get().get()

/** Tokens or cookies must never leave the phone in a report. */
private val secretPatterns = listOf(
    Regex("(?i)(bearer\\s+)[A-Za-z0-9._\\-]+"),
    Regex("(?i)((?:access|refresh|client)_?token[\"'=:\\s]+)[A-Za-z0-9._\\-]+"),
    Regex("(?i)(sp_dc[\"'=:\\s]+(?:sp_dc=)?)[A-Za-z0-9._\\-%]+"),
    Regex("(?i)(sp_[a-z]+=)[^\\s;]+"),
    Regex("(?i)(cookie[\"'=:\\s]+)[^\\s;]+"),
    Regex("(?i)(authorization[\"'=:\\s]+)[^\\s]+")
)

private fun String.redacted(): String =
    secretPatterns.fold(this) { acc, re -> re.replace(acc) { it.groupValues[1] + "[disembunyikan]" } }

/** Android/ART/GPU chatter that every app prints and that says nothing about Hafara. */
private val noiseTags = setOf(
    "OpenGLRenderer", "HWUI", "EGL_emulation", "libEGL", "Gralloc4", "AdrenoGLES", "qdgralloc",
    "ViewRootImpl", "InputMethodManager", "ImeTracker", "InsetsController", "Choreographer",
    "SurfaceView", "BLASTBufferQueue", "ResourcesManager", "ApkAssets", "VRI", "WindowOnBackDispatcher",
    "ActivityThread", "ziparchive", "nativeloader", "NetworkSecurityConfig", "System.err", "Looper",
    "OplusCustomizeRestrictionManager", "AudioTrack", "AudioCapabilities", "VideoCapabilities",
    "MediaCodecList", "CCodec", "Codec2Client", "TrafficStats", "ProfileInstaller", "Compatibility"
)
private val noiseText = listOf(
    "Missing inline cache", "Unable to match the desired swap", "failed lock verification",
    "Common causes for lock verification", "incorrect proguard optimizations", "non-optimized dex code",
    "Unexpected CPU variant", "Known variants", "jdwp agent", "SLF4J", "Accessing hidden",
    "hiddenapi", "Verification of", "Reducing the number of considered missed Gc"
)
// "11-29 22:45:17.752 E/OpenGLRenderer(27337): message"
private val logLine = Regex("^\\S+ \\S+ ([VDIWEF])/([^(]+)\\(\\s*\\d+\\): ?(.*)$")

private fun recentLogs(): String = runCatching {
    val proc = ProcessBuilder(
        "logcat", "-d", "-t", "1500", "-v", "time", "--pid=${Process.myPid()}", "*:W"
    ).redirectErrorStream(true).start()
    val raw = proc.inputStream.bufferedReader().use { it.readLines() }

    val kept = ArrayList<String>()
    var lastMessage: String? = null
    var repeats = 0
    for (line in raw) {
        val m = logLine.find(line) ?: continue // headers such as "--------- beginning of main"
        val (_, tag, msg) = m.destructured
        if (tag.trim() in noiseTags || noiseText.any { msg.contains(it) }) continue
        val key = tag.trim() + msg
        if (key == lastMessage) { repeats++; continue }
        if (repeats > 0) kept += "    (diulang $repeats kali)"
        repeats = 0
        lastMessage = key
        kept += line.substringAfter(' ') // drop the date, keep time
    }
    if (repeats > 0) kept += "    (diulang $repeats kali)"
    if (kept.isEmpty()) "(tidak ada error tercatat)" else kept.takeLast(200).joinToString("\n").takeLast(30_000)
}.getOrDefault("(log tidak bisa dibaca)")

actual fun hafaraReportProblem() {
    val context = appContext()
    Thread {
        val report = buildString {
            appendLine("Laporan masalah Hafara")
            appendLine("Versi aplikasi: ${AppBuildInfo.VERSION}")
            appendLine("Perangkat: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("ABI: ${Build.SUPPORTED_ABIS.joinToString()}")
            appendLine()
            appendLine("Ceritakan masalahnya di sini:")
            appendLine()
            appendLine()
            HafaraCrash.lastCrash(context)?.let {
                appendLine("=== Crash terakhir ===")
                appendLine(it)
                appendLine()
            }
            appendLine("=== Log terbaru (peringatan & error) ===")
            append(recentLogs())
        }.redacted()
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Laporan masalah Hafara ${AppBuildInfo.VERSION}")
            putExtra(Intent.EXTRA_TEXT, report)
        }
        context.startActivity(
            Intent.createChooser(send, "Kirim laporan lewat").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.start()
}

actual val hafaraSupportsSelfUpdate: Boolean = true

actual suspend fun hafaraDownloadAndInstall(
    assets: List<Pair<String, String>>,
    onProgress: (Float) -> Unit
): Boolean = withContext(Dispatchers.IO) {
    val apks = assets.filter { it.first.endsWith(".apk", ignoreCase = true) }
    if (apks.isEmpty()) return@withContext false
    // The slim APK only carries arm64 libraries; anything else needs the universal one.
    val arm64 = Build.SUPPORTED_ABIS.firstOrNull() == "arm64-v8a"
    val pick = (if (arm64) apks.firstOrNull { !it.first.contains("universal", true) } else null)
        ?: apks.firstOrNull { it.first.contains("universal", true) }
        ?: apks.first()

    val context = appContext()
    val dir = File(context.cacheDir, "update").apply { mkdirs() }
    dir.listFiles()?.forEach { it.delete() }
    val file = File(dir, "hafara-update.apk")

    var url = URL(pick.second)
    var conn: HttpURLConnection
    var redirects = 0
    while (true) {
        conn = (url.openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", "Hafara/${AppBuildInfo.VERSION}")
        }
        val code = conn.responseCode
        if (code in 300..399 && redirects++ < 5) {
            url = URL(url, conn.getHeaderField("Location"))
            conn.disconnect()
            continue
        }
        if (code !in 200..299) {
            conn.disconnect()
            return@withContext false
        }
        break
    }
    val total = conn.contentLengthLong.takeIf { it > 0 }
    conn.inputStream.use { input ->
        file.outputStream().use { out ->
            val buf = ByteArray(64 * 1024)
            var done = 0L
            var lastStep = -1
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                out.write(buf, 0, n)
                done += n
                if (total != null) {
                    val step = (done * 100 / total).toInt()
                    if (step != lastStep) {
                        lastStep = step
                        onProgress(done.toFloat() / total)
                    }
                }
            }
        }
    }
    conn.disconnect()
    onProgress(1f)

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.hafara.update", file)
    val install = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    withContext(Dispatchers.Main) { context.startActivity(install) }
    true
}
