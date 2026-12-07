package app.talevane.reader.audio

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** One private audio file; failed imports leave the previous selection intact. */
internal object LocalMusicFile {
    private val importMutex = Mutex()
    private const val MAX_BYTES = 64L * 1024 * 1024

    fun file(context: Context): File = File(context.filesDir, "relaxing-music.audio")

    suspend fun importAudio(context: Context, uri: Uri): Unit = importMutex.withLock {
        withContext(Dispatchers.IO) {
            require(uri.scheme == "content") { "Selecciona un archivo de audio." }
            val temporary = File.createTempFile("music-", ".tmp", context.filesDir)
            try {
                val source = context.contentResolver.openInputStream(uri)
                    ?: error("No se pudo abrir el audio.")
                source.use { input ->
                    temporary.outputStream().use { output ->
                        val buffer = ByteArray(32 * 1024)
                        var total = 0L
                        while (true) {
                            coroutineContext.ensureActive()
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            require(total <= MAX_BYTES) { "El audio supera 64 MB." }
                            output.write(buffer, 0, count)
                        }
                        require(total > 0) { "El archivo está vacío." }
                    }
                }
                val metadata = MediaMetadataRetriever()
                try {
                    metadata.setDataSource(temporary.absolutePath)
                    require(metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) == "yes" &&
                        (metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L) > 0
                    ) { "Selecciona una grabación de audio válida." }
                } finally {
                    metadata.release()
                }
                coroutineContext.ensureActive()
                Files.move(temporary.toPath(), file(context).toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                Unit
            } finally {
                temporary.delete()
            }
        }
    }
}
