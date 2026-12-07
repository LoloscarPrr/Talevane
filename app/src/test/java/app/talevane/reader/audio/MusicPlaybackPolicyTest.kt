package app.talevane.reader.audio

import org.junit.Assert.*
import org.junit.Test

class MusicPlaybackPolicyTest {
    @Test fun disabledMusicNeverPlays() {
        assertFalse(MusicPlaybackPolicy.shouldPlay(false, true, true, 0.15f))
    }

    @Test fun musicStopsWhenNarrationPauses() {
        assertFalse(MusicPlaybackPolicy.shouldPlay(true, false, true, 0.15f))
    }

    @Test fun missingFileAndMutedVolumePreventPlayback() {
        assertFalse(MusicPlaybackPolicy.shouldPlay(true, true, false, 0.15f))
        assertFalse(MusicPlaybackPolicy.shouldPlay(true, true, true, 0f))
    }

    @Test fun enabledMusicWithFileAndNarrationPlays() {
        assertTrue(MusicPlaybackPolicy.shouldPlay(true, true, true, 0.15f))
    }

    @Test fun volumeClampsAndRejectsNonfiniteValues() {
        assertEquals(0f, MusicPlaybackPolicy.volume(-1f), 0f)
        assertEquals(1f, MusicPlaybackPolicy.volume(2f), 0f)
        assertEquals(0.15f, MusicPlaybackPolicy.volume(0.15f), 0f)
        assertEquals(0f, MusicPlaybackPolicy.volume(Float.NaN), 0f)
        assertEquals(0f, MusicPlaybackPolicy.volume(Float.POSITIVE_INFINITY), 0f)
    }
}
