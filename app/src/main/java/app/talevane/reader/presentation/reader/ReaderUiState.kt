package app.talevane.reader.presentation.reader

import app.talevane.reader.chapters.BookStructure
import app.talevane.reader.data.BookEntity
import app.talevane.reader.language.BookLanguage
import app.talevane.reader.reading.ReadingChunk
import app.talevane.reader.speech.VoiceMode

data class NarrationUiState(
    val bookId: Long = -1L,
    val position: Int = 0,
    val highlightStart: Int = -1,
    val highlightEnd: Int = -1,
    val rate: Float = 1.0f,
    val speaking: Boolean = false,
    val ready: Boolean = false,
    val error: String? = null,
    val voiceVolume: Float = 1f,
    val spellingCorrectionEnabled: Boolean = true,
    val languageLabel: String = "Auto · Español",
    val voiceLabel: String = "Auto · sistema"
)

data class ReaderUiState(
    val loadingBook: Boolean = true,
    val book: BookEntity? = null,
    val loadError: String? = null,
    val chunks: List<ReadingChunk> = emptyList(),
    val structure: BookStructure? = null,
    val preparationError: String? = null,
    val narration: NarrationUiState = NarrationUiState(),
    val manualPosition: Int = 0,
    val speechRate: Float = 1.0f,
    val voiceVolume: Float = 1f,
    val musicEnabled: Boolean = false,
    val musicVolume: Float = 0.15f,
    val musicAvailable: Boolean = false,
    val musicError: String? = null,
    val spellingCorrectionEnabled: Boolean = true,
    val bookLanguage: BookLanguage = BookLanguage.AUTO,
    val voiceMode: VoiceMode = VoiceMode.AUTO
)
