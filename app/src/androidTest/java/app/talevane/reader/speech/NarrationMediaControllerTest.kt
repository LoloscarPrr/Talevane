package app.talevane.reader.speech

import android.app.Notification
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NarrationMediaControllerTest {
    @Test fun notificationPreservesPlaybackControlsAndBookMetadata() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        var result: Result<Unit>? = null
        instrumentation.runOnMainSync {
            result = runCatching {
                val controller = NarrationMediaController(
                    instrumentation.targetContext,
                    playCommand = {}, pauseCommand = {}, stopCommand = {}
                )
                try {
                    val playing = NarrationMediaSnapshot(
                        hasBook = true, title = "Libro de prueba", author = "Autor",
                        speaking = true, languageLabel = "Español",
                        voiceLabel = "Sistema", rate = 1f, error = null
                    )
                    controller.updateMetadata(playing)
                    controller.updatePlaybackState(playing)
                    val notification = controller.notification(playing)
                    assertEquals("talevane_narration", notification.channelId)
                    assertEquals("Libro de prueba", notification.extras.getCharSequence(Notification.EXTRA_TITLE).toString())
                    assertEquals("Autor", notification.extras.getCharSequence(Notification.EXTRA_SUB_TEXT).toString())
                    assertEquals(listOf("Pausar", "Detener"), notification.actions.map { it.title.toString() })
                    assertTrue(notification.flags and Notification.FLAG_ONGOING_EVENT != 0)
                    assertEquals(Notification.VISIBILITY_PUBLIC, notification.visibility)
                    val paused = playing.copy(speaking = false)
                    controller.updatePlaybackState(paused)
                    val pausedNotification = controller.notification(paused)
                    assertEquals(listOf("Reanudar", "Detener"), pausedNotification.actions.map { it.title.toString() })
                    assertEquals(0, pausedNotification.flags and Notification.FLAG_ONGOING_EVENT)
                } finally {
                    controller.release()
                }
            }
        }
        requireNotNull(result).getOrThrow()
    }
}
