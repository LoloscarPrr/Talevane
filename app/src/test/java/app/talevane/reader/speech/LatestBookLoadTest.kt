package app.talevane.reader.speech

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LatestBookLoadTest {
    @Test fun newerBookInvalidatesEarlierLoad() {
        val gate = LatestBookLoad()
        val old = gate.begin()
        val latest = gate.begin()
        assertFalse(gate.complete(old))
        assertTrue(gate.pending)
        assertTrue(gate.complete(latest))
        assertFalse(gate.pending)
    }

    @Test fun pauseOrStopInvalidatesPendingLoad() {
        val gate = LatestBookLoad()
        val token = gate.begin()
        gate.cancel()
        assertFalse(gate.pending)
        assertFalse(gate.complete(token))
    }

    @Test fun completedLoadCannotBeAppliedTwice() {
        val gate = LatestBookLoad()
        val token = gate.begin()
        assertTrue(gate.complete(token))
        assertFalse(gate.complete(token))
    }

    @Test fun canceledLoadCannotAffectNextRequest() {
        val gate = LatestBookLoad()
        val old = gate.begin()
        gate.cancel()
        val next = gate.begin()
        assertFalse(gate.complete(old))
        assertTrue(gate.complete(next))
    }
}
