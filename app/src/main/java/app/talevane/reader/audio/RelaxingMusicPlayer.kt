package app.talevane.reader.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import java.io.File

/** Main-thread-only player. The narration service owns the single audio-focus request. */
internal class RelaxingMusicPlayer(private val onFailure: () -> Unit) {
    private var player: MediaPlayer? = null
    private var ready = false
    private var desiredVolume = 0f

    fun sync(file: File, enabled: Boolean, speaking: Boolean, volume: Float) {
        if (!MusicPlaybackPolicy.shouldPlay(enabled, speaking, file.isFile, volume)) {
            stop()
            return
        }
        desiredVolume = MusicPlaybackPolicy.volume(volume)
        player?.let {
            try {
                if (ready) it.setVolume(desiredVolume, desiredVolume)
            } catch (_: RuntimeException) {
                fail()
            }
            return
        }
        try {
            val next = MediaPlayer()
            player = next
            next.setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            next.setDataSource(file.absolutePath)
            next.setOnPreparedListener { prepared ->
                if (player === prepared) {
                    try {
                        ready = true
                        prepared.isLooping = true
                        prepared.setVolume(desiredVolume, desiredVolume)
                        prepared.start()
                    } catch (_: RuntimeException) { fail() }
                }
            }
            next.setOnErrorListener { failed, _, _ ->
                if (player === failed) fail()
                true
            }
            next.prepareAsync()
        } catch (_: Exception) {
            fail()
        }
    }

    private fun fail() {
        stop()
        onFailure()
    }

    fun stop() {
        val previous = player
        player = null
        ready = false
        previous?.let { runCatching { it.release() } }
    }
}

internal object MusicPlaybackPolicy {
    fun volume(value: Float): Float = if (value.isFinite()) value.coerceIn(0f, 1f) else 0f
    fun shouldPlay(enabled: Boolean, speaking: Boolean, hasFile: Boolean, volume: Float): Boolean =
        enabled && speaking && hasFile && volume(volume) > 0f
}
