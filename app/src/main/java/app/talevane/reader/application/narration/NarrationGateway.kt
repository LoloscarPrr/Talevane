package app.talevane.reader.application.narration

import app.talevane.reader.language.BookLanguage
import app.talevane.reader.speech.VoiceMode
import kotlinx.coroutines.flow.Flow

data class NarrationState(
    val bookId: Long = -1L,
    val position: Int = 0,
    val highlightStart: Int = -1,
    val highlightEnd: Int = -1,
    val rate: Float = 1.0f,
    val speaking: Boolean = false,
    val ready: Boolean = false,
    val error: String? = null,
    val voiceVolume: Float = 1f,
    val musicEnabled: Boolean = false,
    val musicVolume: Float = 0.15f,
    val musicAvailable: Boolean = false,
    val musicError: String? = null,
    val spellingCorrectionEnabled: Boolean = true,
    val bookLanguage: BookLanguage? = null,
    val languageLabel: String = "Auto · Español",
    val voiceLabel: String = "Auto · sistema",
    val voiceMode: VoiceMode? = null
)

data class NarrationPreferences(
    val spellingCorrectionEnabled: Boolean,
    val voiceMode: VoiceMode,
    val bookLanguage: BookLanguage
)

interface NarrationGateway {
    val states: Flow<NarrationState>

    fun preferences(bookId: Long): NarrationPreferences
    fun start(bookId: Long, position: Int, rate: Float)
    fun pause()
    fun stop()
    fun setRate(rate: Float)
    fun setVoiceVolume(volume: Float)
    fun setMusic(enabled: Boolean, volume: Float)
    fun refreshMusic()
    fun setVoiceMode(bookId: Long, mode: VoiceMode, effectiveLanguage: BookLanguage)
    fun setBookLanguage(bookId: Long, language: BookLanguage)
    fun setSpellingCorrection(enabled: Boolean)
}
