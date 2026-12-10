package app.talevane.reader.speech

import org.junit.Assert.*
import org.junit.Test

class NarrationMediaSnapshotTest {
    private val base = NarrationMediaSnapshot(
        hasBook = false, title = "Talevane", author = "",
        speaking = false, languageLabel = "Español",
        voiceLabel = "Sistema", rate = 1f, error = null
    )

    @Test fun initialStateDisplaysPreparation() {
        assertEquals("Preparando narración…", base.statusText())
        assertFalse(base.sessionActive)
    }

    @Test fun pausedBookRemainsActive() {
        val state = base.copy(hasBook = true)
        assertEquals("En pausa · Español · Sistema", state.statusText())
        assertTrue(state.sessionActive)
    }

    @Test fun playingStateShowsVoiceLanguageAndRate() {
        val state = base.copy(hasBook = true, speaking = true, rate = 1.5f)
        assertEquals("Español · Sistema · ${"%.1f".format(1.5f)}×", state.statusText())
        assertTrue(state.sessionActive)
    }

    @Test fun errorOverridesPlaybackStatus() {
        val state = base.copy(hasBook = true, speaking = true, error = "Error de voz")
        assertEquals("Error de voz", state.statusText())
    }

    @Test fun speakingKeepsSessionActiveEvenWithoutBookMetadata() {
        assertTrue(base.copy(speaking = true).sessionActive)
    }
}
