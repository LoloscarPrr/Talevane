package app.talevane.reader.speech

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler

/** All calls and callbacks are confined to the service's main thread (minSdk 26). */
internal class NarrationAudioFocus(
    context: Context,
    private val handler: Handler,
    private val onInterrupted: () -> Unit
) {
    private val manager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var request: AudioFocusRequest? = null
    private var generation = 0L

    fun acquire(): Boolean {
        if (request != null) return true
        val token = ++generation
        val candidate = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAcceptsDelayedFocusGain(false)
            .setWillPauseWhenDucked(true)
            .setOnAudioFocusChangeListener({ change ->
                if (token == generation && request != null && AudioInterruptionPolicy.shouldPause(change)) {
                    onInterrupted()
                }
            }, handler)
            .build()
        request = candidate
        val result = try {
            manager.requestAudioFocus(candidate)
        } catch (_: RuntimeException) {
            AudioManager.AUDIOFOCUS_REQUEST_FAILED
        }
        if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return true
        release()
        return false
    }

    fun release() {
        // Invalidate callbacks from the abandoned request before releasing it.
        generation++
        val previous = request
        request = null
        if (previous != null) {
            runCatching { manager.abandonAudioFocusRequest(previous) }
        }
    }
}

/** Spoken books pause rather than duck; focus gain never auto-resumes playback. */
internal object AudioInterruptionPolicy {
    fun shouldPause(change: Int): Boolean = when (change) {
        AudioManager.AUDIOFOCUS_LOSS,
        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> true
        else -> false
    }
}
