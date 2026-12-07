package app.talevane.reader.speech

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import app.talevane.reader.application.narration.NarrationGateway
import app.talevane.reader.application.narration.NarrationPreferences
import app.talevane.reader.application.narration.NarrationState
import app.talevane.reader.language.BookLanguage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class AndroidNarrationGateway(context: Context) : NarrationGateway {
    private val appContext = context.applicationContext

    override val states: Flow<NarrationState> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                if (intent?.action != NarrationService.ACTION_STATE) return
                trySend(intent.toNarrationState())
            }
        }

        ContextCompat.registerReceiver(
            appContext,
            receiver,
            IntentFilter(NarrationService.ACTION_STATE),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        NarrationClient.query(appContext)

        awaitClose {
            runCatching { appContext.unregisterReceiver(receiver) }
        }
    }

    override fun preferences(bookId: Long): NarrationPreferences = NarrationPreferences(
        spellingCorrectionEnabled = SpeechCorrectionPreference.get(appContext),
        voiceMode = VoicePreferenceStore.get(appContext, bookId),
        bookLanguage = BookLanguagePreferenceStore.get(appContext, bookId)
    )

    override fun start(bookId: Long, position: Int, rate: Float) {
        NarrationClient.start(appContext, bookId, position, rate)
    }

    override fun pause() {
        NarrationClient.pause(appContext)
    }

    override fun stop() {
        NarrationClient.stop(appContext)
    }

    override fun setRate(rate: Float) {
        NarrationClient.setRate(appContext, rate)
    }

    override fun setVoiceVolume(volume: Float) {
        NarrationClient.setVoiceVolume(appContext, volume)
    }

    override fun setMusic(enabled: Boolean, volume: Float) {
        NarrationClient.setMusic(appContext, enabled, volume)
    }

    override fun refreshMusic() {
        NarrationClient.refreshMusic(appContext)
    }

    override fun setVoiceMode(bookId: Long, mode: VoiceMode, effectiveLanguage: BookLanguage) {
        NarrationClient.setVoiceMode(appContext, bookId, mode, effectiveLanguage)
    }

    override fun setBookLanguage(bookId: Long, language: BookLanguage) {
        NarrationClient.setBookLanguage(appContext, bookId, language)
    }

    override fun setSpellingCorrection(enabled: Boolean) {
        NarrationClient.setSpellingCorrection(appContext, enabled)
    }

    private fun Intent.toNarrationState(): NarrationState {
        val voiceMode = getStringExtra(NarrationService.EXTRA_VOICE_MODE)?.let { raw ->
            runCatching { VoiceMode.valueOf(raw) }.getOrNull()
        }
        val bookLanguage = getStringExtra(NarrationService.EXTRA_BOOK_LANGUAGE)?.let { raw ->
            runCatching { BookLanguage.valueOf(raw) }.getOrNull()
        }

        return NarrationState(
            bookId = getLongExtra(NarrationService.EXTRA_BOOK_ID, -1L),
            position = getIntExtra(NarrationService.EXTRA_POSITION, 0),
            highlightStart = getIntExtra(NarrationService.EXTRA_HIGHLIGHT_START, -1),
            highlightEnd = getIntExtra(NarrationService.EXTRA_HIGHLIGHT_END, -1),
            rate = getFloatExtra(NarrationService.EXTRA_RATE, 1.0f),
            speaking = getBooleanExtra(NarrationService.EXTRA_SPEAKING, false),
            ready = getBooleanExtra(NarrationService.EXTRA_READY, false),
            error = getStringExtra(NarrationService.EXTRA_ERROR),
            voiceVolume = getFloatExtra(NarrationService.EXTRA_VOICE_VOLUME, 1f),
            musicEnabled = getBooleanExtra(NarrationService.EXTRA_MUSIC_ENABLED, false),
            musicVolume = getFloatExtra(NarrationService.EXTRA_MUSIC_VOLUME, 0.15f),
            musicAvailable = getBooleanExtra(NarrationService.EXTRA_MUSIC_AVAILABLE, false),
            musicError = getStringExtra(NarrationService.EXTRA_MUSIC_ERROR),
            spellingCorrectionEnabled = getBooleanExtra(NarrationService.EXTRA_CORRECT_OBVIOUS_TYPOS, true),
            bookLanguage = bookLanguage,
            languageLabel = getStringExtra(NarrationService.EXTRA_LANGUAGE_LABEL) ?: "Auto · Español",
            voiceLabel = getStringExtra(NarrationService.EXTRA_VOICE_LABEL) ?: "Auto · sistema",
            voiceMode = voiceMode
        )
    }
}
