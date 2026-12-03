package app.talevane.reader.speech

import android.media.AudioManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioInterruptionPolicyTest {
    @Test fun permanentLossPauses() {
        assertTrue(AudioInterruptionPolicy.shouldPause(AudioManager.AUDIOFOCUS_LOSS))
    }

    @Test fun transientLossPauses() {
        assertTrue(AudioInterruptionPolicy.shouldPause(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT))
    }

    @Test fun duckRequestPausesSpokenBookInsteadOfLoweringVolume() {
        assertTrue(AudioInterruptionPolicy.shouldPause(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK))
    }

    @Test fun focusGainDoesNotTriggerPause() {
        assertFalse(AudioInterruptionPolicy.shouldPause(AudioManager.AUDIOFOCUS_GAIN))
        assertFalse(AudioInterruptionPolicy.shouldPause(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT))
    }

    @Test fun unrelatedEventsDoNotTriggerPause() {
        assertFalse(AudioInterruptionPolicy.shouldPause(0))
        assertFalse(AudioInterruptionPolicy.shouldPause(999))
    }
}
