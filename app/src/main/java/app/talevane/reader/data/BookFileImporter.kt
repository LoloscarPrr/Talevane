package app.talevane.reader.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.util.zip.ZipFile
import java.util.zip.ZipException

internal object BookFileImporter {
    fun import(context: Context, uri: Uri): ImportedBook {
        val name = displayName(context, uri)
        val mimeType = runCatching { context.contentResolver.getType(uri) }.getOrNull()
        val isDocx = SupportedBookFiles.isDeclaredDocx(name, mimeType) ||
            (SupportedBookFiles.extensionOf(name) !in setOf("pdf", "epub", "txt") &&
                SupportedBookFiles.shouldInspectAsPossibleDocx(name, mimeType) &&
                containsDocxDocument(context, uri))

        return when {
            isDocx -> DocxImporter.import(context, uri, name)
            SupportedBookFiles.isLegacyDoc(name, mimeType) -> error(
                "Este archivo usa el formato Word antiguo (.doc). " +
                    "Talevane puede leer documentos Word guardados como .docx."
            )
            else -> Importers.import(context, uri)
        }
    }

    /**
     * Verifies the OOXML package instead of trusting MIME metadata supplied by the file manager.
     * This is needed on older Huawei/Android providers that report a DOCX as application/msword.
     */
    private fun containsDocxDocument(context: Context, uri: Uri): Boolean {
        // Inspect the ZIP central directory rather than expanding unknown entries.
        val tmp = File.createTempFile("talevane-probe-", ".zip", context.cacheDir)
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                tmp.outputStream().use { output -> ImportSafety.copyBounded(input, output) }
            } ?: return false
            return try {
                ZipFile(tmp).use { zip ->
                    check(zip.size() <= ImportSafety.MAX_ZIP_ENTRIES) {
                        "El documento contiene demasiadas entradas."
                    }
                    val names = zip.entries().asSequence().filterNot { it.isDirectory }
                        .map { it.name.lowercase() }.toSet()
                    "[content_types].xml" in names && "word/document.xml" in names
                }
            } catch (_: ZipException) {
                false
            }
        } finally {
            tmp.delete()
        }
    }

    private fun displayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() }?.let { return it }
        return uri.lastPathSegment ?: "Libro"
    }
}
