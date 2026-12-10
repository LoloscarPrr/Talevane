package app.talevane.reader.speech

import app.talevane.reader.language.BookLanguage
import org.junit.Assert.*
import org.junit.Test

class SpeechChunkFactoryTest {
    private fun build(text: String, start: Int = 0, fast: Boolean = true, correct: Boolean = false): SpeechChunk? =
        SpeechChunkFactory.build(text, start, 7L, fast, emptySet(), correct, BookLanguage.SPANISH)

    @Test fun blankOrExhaustedTextReturnsNoChunk() {
        assertNull(build(" \n\t "))
        assertNull(build("Hola", 4))
        assertNull(build("Hola", 100))
    }

    @Test fun preservesAbsoluteSourceOffsetsAndGeneration() {
        val source = "Inicio. Texto de prueba."
        val chunk = requireNotNull(build(source, 8))
        assertEquals(8, chunk.requestedStart)
        assertEquals(8, chunk.start)
        assertEquals(source.length, chunk.end)
        assertEquals("Texto de prueba.", chunk.text)
        assertEquals(7L, chunk.generation)
        assertEquals(0, chunk.sourceOffset(-1))
        assertEquals(chunk.end - chunk.start, chunk.sourceOffset(Int.MAX_VALUE))
    }

    @Test fun startupAndBufferedChunksUseTheirExistingLimits() {
        val source = "Una oración de prueba. ".repeat(150)
        val fast = requireNotNull(build(source))
        val buffered = requireNotNull(build(source, fast = false))
        assertTrue(fast.end in 1..550)
        assertTrue(buffered.end in 551..1800)
    }

    @Test fun correctedSpeechMapsBackToOriginalText() {
        val source = "voy al exepcion."
        val chunk = requireNotNull(build(source, correct = true))
        assertTrue(chunk.text.contains("excepción"))
        assertEquals(source.length, chunk.end)
        assertEquals(source.length, chunk.sourceOffset(chunk.text.length))
        assertEquals(chunk.text.length + 1, chunk.sourceBoundaries.size)
        assertTrue(chunk.sourceBoundaries.toList().zipWithNext().all { (a, b) -> a <= b })
    }

    @Test fun successiveChunksAdvanceThroughWholeSource() {
        val source = "Una oración larga para narrar.\n\n".repeat(100)
        var cursor = 0
        while (cursor < source.length) {
            val chunk = build(source, cursor, fast = false) ?: break
            assertEquals(cursor, chunk.requestedStart)
            assertTrue(chunk.end > cursor)
            assertTrue(chunk.end <= source.length)
            cursor = chunk.end
        }
        assertEquals(source.length, cursor)
    }
}
