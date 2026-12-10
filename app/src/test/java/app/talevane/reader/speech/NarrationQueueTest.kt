package app.talevane.reader.speech

import org.junit.Assert.*
import org.junit.Test

class NarrationQueueTest {
    private fun chunk(token: Long, start: Int, end: Int) = SpeechChunk(
        requestedStart = start, start = start, end = end,
        text = "a".repeat(end - start),
        sourceBoundaries = IntArray(end - start + 1) { it },
        generation = token
    )

    @Test fun duplicateReservationIsRejected() {
        val queue = NarrationQueue()
        val token = queue.reset(10)
        assertTrue(queue.reserve(token, 10))
        assertFalse(queue.reserve(token, 10))
        assertFalse(queue.reserve(token, 11))
    }

    @Test fun capacityCountsPreparingAndRegisteredChunks() {
        val queue = NarrationQueue(3)
        val token = queue.reset(0)
        for (start in listOf(0, 10, 20)) {
            assertTrue(queue.reserve(token, start))
            assertTrue(queue.register(token, "id-$start", chunk(token, start, start + 10)))
            queue.advance(token, start + 10)
        }
        assertFalse(queue.canFill(token, 100))
        assertFalse(queue.reserve(token, 30))
        assertNotNull(queue.complete("id-0"))
        assertTrue(queue.canFill(token, 100))
        assertTrue(queue.reserve(token, 30))
    }

    @Test fun resetRejectsStalePreparationAndCallbacks() {
        val queue = NarrationQueue()
        val old = queue.reset(0)
        assertTrue(queue.reserve(old, 0))
        assertTrue(queue.register(old, "old", chunk(old, 0, 10)))
        val next = queue.reset(0)
        assertTrue(queue.reserve(next, 0))
        queue.discard(old, 0)
        queue.advance(old, 100)
        assertEquals(0, queue.tail)
        assertFalse(queue.register(old, "late", chunk(old, 0, 10)))
        assertNull(queue.lookup("old"))
        assertNull(queue.complete("old"))
        assertTrue(queue.register(next, "new", chunk(next, 0, 10)))
        assertFalse(queue.isEmpty)
    }

    @Test fun completionIsIdempotentAndClearsReservation() {
        val queue = NarrationQueue()
        val token = queue.reset(0)
        assertTrue(queue.reserve(token, 0))
        assertTrue(queue.register(token, "id", chunk(token, 0, 10)))
        assertNotNull(queue.complete("id"))
        assertNull(queue.complete("id"))
        assertNull(queue.complete(null))
        assertTrue(queue.isEmpty)
    }

    @Test fun cannotRegisterTwoUtterancesForSameReservation() {
        val queue = NarrationQueue()
        val token = queue.reset(0)
        assertTrue(queue.reserve(token, 0))
        assertTrue(queue.register(token, "first", chunk(token, 0, 10)))
        assertFalse(queue.register(token, "duplicate", chunk(token, 0, 10)))
    }

    @Test fun exhaustedBufferDoesNotRequestMoreText() {
        val queue = NarrationQueue()
        val token = queue.reset(10)
        queue.advance(token, 50)
        queue.advance(token, 20)
        assertEquals(50, queue.tail)
        assertFalse(queue.canFill(token, 50))
        assertTrue(queue.isEmpty)
    }

    @Test fun currentDiscardRemovesRegisteredUtteranceAndReservation() {
        val queue = NarrationQueue()
        val token = queue.reset(0)
        assertTrue(queue.reserve(token, 0))
        assertTrue(queue.register(token, "id", chunk(token, 0, 10)))
        queue.discard(token, 0)
        assertNull(queue.lookup("id"))
        assertTrue(queue.isEmpty)
    }
}
