package app.talevane.reader.speech

import app.talevane.reader.language.BookLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechChunkPlannerTest {
    @Test fun paragraphBeforeHardLimit() {
        val text = "Primera oración.\n\nSegunda oración muy larga."
        assertEquals(text.indexOf("Segunda"), SpeechChunkPlanner.end(text, 0, 26, 8))
    }

    @Test fun sentenceBeforeHardLimit() {
        val text = "Primera oración. Segunda oración muy larga."
        assertEquals(text.indexOf(' ') + "oración.".length + 1,
            SpeechChunkPlanner.end(text, 0, 26, 8))
    }

    @Test fun avoidsSplittingOrdinaryWords() {
        val text = "Uno dos extraordinario cuatro"
        assertEquals("Uno dos ", text.substring(0, SpeechChunkPlanner.end(text, 0, 15, 10)))
    }

    @Test fun handlesLongUnbrokenToken() {
        val text = "a".repeat(50)
        assertEquals(12, SpeechChunkPlanner.end(text, 0, 12, 5))
    }

    @Test fun doesNotSplitSurrogatePair() {
        val text = "abc😀def"
        assertEquals(3, SpeechChunkPlanner.end(text, 0, 4, 2))
    }

    @Test fun allChunksReconstructSource() {
        val text = "Una frase.\n\nOtra frase con corazón. ".repeat(80)
        val output = StringBuilder()
        var cursor = 0
        while (cursor < text.length) {
            val end = SpeechChunkPlanner.end(text, cursor, 31, 12)
            assertTrue(end > cursor && end - cursor <= 31)
            output.append(text.substring(cursor, end))
            cursor = end
        }
        assertEquals(text, output.toString())
    }

    @Test fun layoutWrapDoesNotBecomePunctuationAndParagraphSurvives() {
        val source = "Una\nfrase.\r\n\r\nOtro párrafo."
        val result = SpeechTextNormalizer.normalize(source, emptySet(), false, BookLanguage.SPANISH)
        assertEquals("Una frase.\n\n  Otro párrafo.", result.text)
        assertEquals((0..source.length).toList(), result.sourceBoundaries.toList())
    }
}
