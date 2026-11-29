/*
 * Hafara: home-screen widget (now playing + previous / play-pause / next).
 * Plain RemoteViews, no extra library; updated by PlaybackService on player changes.
 * Based on Spotube, licensed under the GNU Affero General Public License v3 or later.
 */

package org.spotube.spotube.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.RemoteViews
import androidx.media3.common.Player
import org.koin.core.context.GlobalContext
import org.spotube.spotube.MainActivity
import org.spotube.spotube.R
import org.spotube.spotube.core.audioplayer.AudioPlayer
import org.spotube.spotube.core.audioplayer.AudioPlayerInterface

class HafaraWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        update(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action !in setOf(ACTION_TOGGLE, ACTION_NEXT, ACTION_PREV)) return
        Handler(Looper.getMainLooper()).post {
            val player = player() ?: return@post openApp(context)
            if (player.mediaItemCount == 0) return@post openApp(context)
            when (action) {
                ACTION_TOGGLE -> if (player.isPlaying) player.pause() else player.play()
                ACTION_NEXT -> player.seekToNext()
                ACTION_PREV -> player.seekToPrevious()
            }
            update(context)
        }
    }

    companion object {
        private const val ACTION_TOGGLE = "com.hafara.music.widget.TOGGLE"
        private const val ACTION_NEXT = "com.hafara.music.widget.NEXT"
        private const val ACTION_PREV = "com.hafara.music.widget.PREV"

        private fun player(): Player? = runCatching {
            (GlobalContext.get().get<AudioPlayerInterface>() as AudioPlayer).player
        }.getOrNull()

        private fun openApp(context: Context) {
            // May be blocked as a background activity start; the widget body still opens the app.
            runCatching {
                context.startActivity(
                    Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }

        private fun broadcast(context: Context, action: String, code: Int): PendingIntent =
            PendingIntent.getBroadcast(
                context, code,
                Intent(context, HafaraWidget::class.java).setAction(action),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        /** Redraws every placed widget from the current player state. Cheap; call on changes. */
        fun update(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, HafaraWidget::class.java))
            if (ids.isEmpty()) return
            val player = player()
            val meta = player?.mediaMetadata
            val title = meta?.title?.toString()?.takeIf { it.isNotBlank() }
            val artist = meta?.artist?.toString()?.takeIf { it.isNotBlank() }
            val playing = player?.isPlaying == true

            val views = RemoteViews(context.packageName, R.layout.hafara_widget).apply {
                setTextViewText(R.id.hafara_widget_title, title ?: "Hafara")
                setTextViewText(R.id.hafara_widget_artist, artist ?: "Ketuk untuk mulai mendengarkan")
                setImageViewResource(
                    R.id.hafara_widget_toggle,
                    if (playing) R.drawable.hafara_widget_pause else R.drawable.hafara_widget_play
                )
                setOnClickPendingIntent(
                    R.id.hafara_widget_root,
                    PendingIntent.getActivity(
                        context, 0,
                        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
                setOnClickPendingIntent(R.id.hafara_widget_toggle, broadcast(context, ACTION_TOGGLE, 1))
                setOnClickPendingIntent(R.id.hafara_widget_next, broadcast(context, ACTION_NEXT, 2))
                setOnClickPendingIntent(R.id.hafara_widget_prev, broadcast(context, ACTION_PREV, 3))
            }
            manager.updateAppWidget(ids, views)
        }
    }
}
