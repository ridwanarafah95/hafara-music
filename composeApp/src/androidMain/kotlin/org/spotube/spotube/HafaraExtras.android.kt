/*
 * Hafara: Android side of the 2.2 features.
 * Based on Spotube, licensed under the GNU Affero General Public License v3 or later.
 */

package org.spotube.spotube

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Bundle
import android.text.TextPaint
import android.text.TextUtils
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

private fun ctx(): Context = GlobalContext.get().get<Context>().applicationContext

// ------------------------------------------------------------------ share card

actual suspend fun hafaraShareTrackCard(title: String, artist: String, coverUrl: String?): Boolean =
    withContext(Dispatchers.IO) {
        runCatching {
            val context = ctx()
            val cover = coverUrl?.let { loadBitmap(it) }
            val card = drawCard(title, artist, cover)
            val dir = File(context.cacheDir, "share").apply { mkdirs() }
            val file = File(dir, "hafara-lagu.png")
            file.outputStream().use { card.compress(Bitmap.CompressFormat.PNG, 100, it) }
            card.recycle()
            cover?.recycle()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.hafara.update", file)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "Lagi dengerin \"$title\" – $artist di Hafara 🎧\nUnduh gratis: $HAFARA_DOWNLOAD_URL")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(send, "Bagikan lagu").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            true
        }.onFailure { Log.w("Hafara", "share card failed", it) }.getOrDefault(false)
    }

private fun loadBitmap(url: String): Bitmap? = runCatching {
    val conn = URL(url).openConnection() as HttpURLConnection
    conn.connectTimeout = 8000
    conn.readTimeout = 8000
    conn.inputStream.use { BitmapFactory.decodeStream(it) }
}.getOrNull()

private fun averageColor(bmp: Bitmap?): Int {
    if (bmp == null) return Color.rgb(14, 59, 58)
    val one = Bitmap.createScaledBitmap(bmp, 1, 1, true)
    val c = one.getPixel(0, 0)
    one.recycle()
    // darken so white text stays readable
    return Color.rgb(Color.red(c) * 6 / 10, Color.green(c) * 6 / 10, Color.blue(c) * 6 / 10)
}

private fun drawCard(title: String, artist: String, cover: Bitmap?): Bitmap {
    val w = 1080
    val h = 1920
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val top = averageColor(cover)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), top, Color.rgb(15, 21, 25), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
    paint.shader = null

    // cover
    val size = 760f
    val left = (w - size) / 2f
    val topY = 300f
    val rect = RectF(left, topY, left + size, topY + size)
    paint.color = Color.argb(90, 0, 0, 0)
    c.drawRoundRect(RectF(rect.left + 10, rect.top + 24, rect.right + 10, rect.bottom + 24), 48f, 48f, paint)
    if (cover != null) {
        c.save()
        c.clipPath(Path().apply { addRoundRect(rect, 48f, 48f, Path.Direction.CW) })
        c.drawBitmap(cover, null, rect, Paint(Paint.FILTER_BITMAP_FLAG))
        c.restore()
    } else {
        paint.color = Color.rgb(34, 211, 197)
        c.drawRoundRect(rect, 48f, 48f, paint)
    }

    // texts
    val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textSize = 72f
    }
    val maxW = w - 160f
    c.drawText(TextUtils.ellipsize(title, tp, maxW, TextUtils.TruncateAt.END).toString(), w / 2f, 1200f, tp)
    tp.typeface = Typeface.DEFAULT
    tp.textSize = 46f
    tp.color = Color.argb(210, 255, 255, 255)
    c.drawText(TextUtils.ellipsize(artist, tp, maxW, TextUtils.TruncateAt.END).toString(), w / 2f, 1275f, tp)

    // logo + caption
    val cx = w / 2f
    val cy = 1560f
    paint.color = Color.rgb(91, 98, 112); c.drawCircle(cx, cy, 70f, paint)
    paint.color = Color.rgb(174, 180, 190); c.drawCircle(cx, cy, 65f, paint)
    paint.color = Color.rgb(34, 211, 197); c.drawCircle(cx, cy, 59f, paint)
    paint.color = Color.rgb(20, 24, 31)
    c.drawRoundRect(RectF(cx - 37, cy - 39, cx - 22, cy + 39), 8f, 8f, paint)
    c.drawRoundRect(RectF(cx + 22, cy - 39, cx + 37, cy + 39), 8f, 8f, paint)
    listOf(12f, 24f, 36f, 24f, 12f).forEachIndexed { i, bh ->
        val x = cx - 18 + i * 8
        c.drawRoundRect(RectF(x - 2.5f, cy - bh / 2, x + 2.5f, cy + bh / 2), 3f, 3f, paint)
    }
    tp.color = Color.WHITE
    tp.textSize = 44f
    tp.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    c.drawText("Diputar di Hafara", cx, 1700f, tp)
    tp.typeface = Typeface.DEFAULT
    tp.textSize = 34f
    tp.color = Color.argb(190, 255, 255, 255)
    c.drawText("Musik gratis tanpa iklan", cx, 1752f, tp)
    return bmp
}

// ------------------------------------------------------------------ audio effects

/** Holds the effects for the player's audio session; created only while enabled. */
object HafaraAudioFx {
    @Volatile var sessionId: Int = 0
        set(value) {
            if (field == value) return
            field = value
            release()
            apply()
        }
    private var eq: Equalizer? = null
    private var bass: BassBoost? = null
    private var enabled = false
    private var bands: List<Int> = emptyList()
    private var bassLevel = 0
    @Volatile var crossfadeMs: Long = 0

    fun set(enabled: Boolean, bands: List<Int>, bassLevel: Int) {
        this.enabled = enabled
        this.bands = bands
        this.bassLevel = bassLevel
        apply()
    }

    @Synchronized
    private fun apply() {
        if (!enabled || sessionId == 0) {
            release(); return
        }
        runCatching {
            val e = eq ?: Equalizer(0, sessionId).also { eq = it }
            bands.forEachIndexed { i, mb ->
                if (i < e.numberOfBands) e.setBandLevel(i.toShort(), mb.toShort())
            }
            e.enabled = true
        }.onFailure { Log.w("Hafara", "equalizer", it) }
        runCatching {
            if (bassLevel > 0) {
                val b = bass ?: BassBoost(0, sessionId).also { bass = it }
                if (b.strengthSupported) b.setStrength(bassLevel.coerceIn(0, 1000).toShort())
                b.enabled = true
            } else {
                bass?.release(); bass = null
            }
        }.onFailure { Log.w("Hafara", "bass boost", it) }
    }

    @Synchronized
    fun release() {
        runCatching { eq?.release() }; eq = null
        runCatching { bass?.release() }; bass = null
    }

    /** Band info read once from a throwaway equalizer (session 0 is refused for normal apps). */
    val info: Pair<List<Int>, IntRange> by lazy {
        runCatching {
            val probe = sessionId.takeIf { it != 0 }
                ?: ctx().getSystemService(android.media.AudioManager::class.java).generateAudioSessionId()
            val e = Equalizer(0, probe)
            val n = e.numberOfBands.toInt()
            val hz = (0 until n).map { e.getCenterFreq(it.toShort()) / 1000 }
            val r = e.bandLevelRange
            e.release()
            hz to (r[0].toInt()..r[1].toInt())
        }.getOrDefault(emptyList<Int>() to (-1500..1500))
    }
}

actual fun hafaraEqBandsHz(): List<Int> = HafaraAudioFx.info.first
actual fun hafaraEqRange(): IntRange = HafaraAudioFx.info.second
actual fun hafaraApplyAudioFx(enabled: Boolean, bands: List<Int>, bassBoost: Int) =
    HafaraAudioFx.set(enabled, bands, bassBoost)
actual fun hafaraSetCrossfade(seconds: Int) {
    HafaraAudioFx.crossfadeMs = seconds.coerceIn(0, 12) * 1000L
}

// ------------------------------------------------------------------ network

private val onlineState = MutableStateFlow(true).also { state ->
    runCatching {
        val cm = ctx().getSystemService(ConnectivityManager::class.java)
        state.value = cm.activeNetwork != null
        cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { state.value = true }
            override fun onLost(network: Network) { state.value = cm.activeNetwork != null }
        })
    }
}

actual val hafaraOnline: StateFlow<Boolean> get() = onlineState

actual fun hafaraSdkInt(): Int = android.os.Build.VERSION.SDK_INT

actual fun hafaraIsMetered(): Boolean = runCatching {
    val cm = ctx().getSystemService(ConnectivityManager::class.java)
    val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
    !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
}.getOrDefault(false)

// ------------------------------------------------------------------ backup (Storage Access Framework)

/** Invisible activity that asks the system file picker for a place to save / a file to open. */
class HafaraFileActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return
        val save = intent.getBooleanExtra("save", false)
        val pick = if (save) {
            Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "hafara-cadangan.json")
            }
        } else {
            Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
        }
        runCatching { startActivityForResult(pick, 1) }.onFailure { finishWith(null) }
    }

    @Deprecated("Activity result API is enough for this tiny helper")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        finishWith(if (resultCode == RESULT_OK) data?.data else null)
    }

    private fun finishWith(uri: android.net.Uri?) {
        pending?.complete(uri)
        pending = null
        finish()
    }

    companion object {
        @Volatile var pending: CompletableDeferred<android.net.Uri?>? = null

        suspend fun pick(save: Boolean): android.net.Uri? {
            val d = CompletableDeferred<android.net.Uri?>()
            pending?.complete(null)
            pending = d
            val context = ctx()
            context.startActivity(
                Intent(context, HafaraFileActivity::class.java)
                    .putExtra("save", save)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            return d.await()
        }
    }
}

actual suspend fun hafaraWriteBackup(json: String): String? {
    val uri = HafaraFileActivity.pick(save = true) ?: return null
    return withContext(Dispatchers.IO) {
        runCatching {
            ctx().contentResolver.openOutputStream(uri, "wt")!!.use { it.write(json.toByteArray()) }
            uri.lastPathSegment ?: "hafara-cadangan.json"
        }.getOrNull()
    }
}

actual suspend fun hafaraReadBackup(): String? {
    val uri = HafaraFileActivity.pick(save = false) ?: return null
    return withContext(Dispatchers.IO) {
        runCatching {
            ctx().contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
        }.getOrNull()
    }
}
