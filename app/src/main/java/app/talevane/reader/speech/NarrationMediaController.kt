package app.talevane.reader.speech

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.media.app.NotificationCompat.MediaStyle
import app.talevane.reader.MainActivity
import app.talevane.reader.R

/** Immutable presentation data: no TTS engine, book text or database access. */
internal data class NarrationMediaSnapshot(
    val hasBook: Boolean,
    val title: String,
    val author: String,
    val speaking: Boolean,
    val languageLabel: String,
    val voiceLabel: String,
    val rate: Float,
    val error: String?
) {
    fun statusText(): String = when {
        error != null -> error
        speaking -> "$languageLabel · $voiceLabel · ${"%.1f".format(rate)}×"
        hasBook -> "En pausa · $languageLabel · $voiceLabel"
        else -> "Preparando narración…"
    }

    val sessionActive: Boolean get() = hasBook || speaking
}

/** Owns the notification and media session. Called on the service main thread. */
internal class NarrationMediaController(
    context: Context,
    playCommand: () -> Unit,
    pauseCommand: () -> Unit,
    stopCommand: () -> Unit
) {
    companion object {
        private const val CHANNEL_ID = "talevane_narration"
        const val NOTIFICATION_ID = 4104
    }

    private val appContext = context.applicationContext
    private val mediaSession: MediaSessionCompat

    init {
        val manager = appContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Narración de Talevane",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Controles para narración de Talevane."
            }
        )

        mediaSession = MediaSessionCompat(appContext, "TalevaneNarration").apply {
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() = playCommand()
                override fun onPause() = pauseCommand()
                override fun onStop() = stopCommand()
            })
            isActive = true
        }
    }

    fun notification(state: NarrationMediaSnapshot): Notification {
        val openAppIntent = Intent(appContext, MainActivity::class.java)
        val contentIntent = PendingIntent.getActivity(
            appContext,
            20,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPauseAction = if (state.speaking) {
            NotificationCompat.Action(
                android.R.drawable.ic_media_pause,
                "Pausar",
                servicePendingIntent(NarrationService.ACTION_PAUSE, 21)
            )
        } else {
            NotificationCompat.Action(
                android.R.drawable.ic_media_play,
                "Reanudar",
                servicePendingIntent(NarrationService.ACTION_RESUME, 22)
            )
        }

        val stopAction = NotificationCompat.Action(
            android.R.drawable.ic_menu_close_clear_cancel,
            "Detener",
            servicePendingIntent(NarrationService.ACTION_STOP, 23)
        )

        return NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_talevane_logo)
            .setContentTitle(state.title)
            .setContentText(state.statusText())
            .setSubText(state.author.takeIf { it.isNotBlank() })
            .setContentIntent(contentIntent)
            .setOnlyAlertOnce(true)
            .setOngoing(state.speaking)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(playPauseAction)
            .addAction(stopAction)
            .setStyle(
                MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(0, 1)
            )
            .build()
    }

    fun refresh(state: NarrationMediaSnapshot) {
        if (!state.hasBook) return
        runCatching {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification(state))
        }
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(appContext, NarrationService::class.java).setAction(action)
        return PendingIntent.getService(
            appContext,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun updateMetadata(state: NarrationMediaSnapshot) {
        mediaSession.setMetadata(
            MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, state.title)
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, state.author)
                .build()
        )
    }

    fun updatePlaybackState(state: NarrationMediaSnapshot) {
        val playback = if (state.speaking) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED
        mediaSession.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setActions(
                    PlaybackStateCompat.ACTION_PLAY or
                        PlaybackStateCompat.ACTION_PAUSE or
                        PlaybackStateCompat.ACTION_PLAY_PAUSE or
                        PlaybackStateCompat.ACTION_STOP
                )
                .setState(playback, PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN, if (state.speaking) 1f else 0f)
                .build()
        )
        mediaSession.isActive = state.sessionActive
    }

    fun release() {
        mediaSession.release()
    }
}
