package app.talevane.reader.data

import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(AndroidJUnit4::class)
class DocumentImportSafetyRegressionTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun epubPreservesMetadataAndReadingOrder() {
        val entries = linkedMapOf(
            "mimetype" to "application/epub+zip",
            "META-INF/container.xml" to """<container xmlns="urn:oasis:names:tc:opendocument:xmlns:container"><rootfiles><rootfile full-path="OEBPS/book.opf"/></rootfiles></container>""",
            "OEBPS/book.opf" to """<package xmlns="http://www.idpf.org/2007/opf"><metadata xmlns:dc="http://purl.org/dc/elements/1.1/"><dc:title>Historia</dc:title><dc:creator>Autor</dc:creator></metadata><manifest><item id="one" href="one.xhtml"/><item id="two" href="two.xhtml"/></manifest><spine><itemref idref="one"/><itemref idref="two"/></spine></package>""",
            "OEBPS/one.xhtml" to "<html><body><p>Primera historia.</p></body></html>",
            "OEBPS/two.xhtml" to "<html><body><p>Segunda historia.</p></body></html>"
        )
        withArchive(".epub", entries) { file ->
            val book = BookFileImporter.import(context, Uri.fromFile(file))
            assertEquals("Historia", book.title)
            assertEquals("Autor", book.author)
            assertTrue(book.content.indexOf("Primera historia.") >= 0)
            assertTrue(book.content.indexOf("Segunda historia.") > book.content.indexOf("Primera historia."))
        }
    }

    @Test
    fun docxPreservesTextAndAccents() {
        withArchive(".docx", mapOf(
            "[Content_Types].xml" to """<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"/>""",
            "word/document.xml" to """<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body><w:p><w:r><w:t>El corazón y el árbol.</w:t></w:r></w:p><w:p><w:r><w:t>Segundo párrafo.</w:t></w:r></w:p></w:body></w:document>"""
        )) { file ->
            val book = BookFileImporter.import(context, Uri.fromFile(file))
            assertEquals("DOCX", book.format)
            assertEquals("El corazón y el árbol.\n\nSegundo párrafo.", book.content)
        }
    }

    @Test
    fun malformedEpubFailsAndDeletesItsTemporaryCopy() {
        withArchive(".epub", mapOf("META-INF/container.xml" to "<container>")) { file ->
            val before = tempEpubs()
            assertTrue(runCatching { BookFileImporter.import(context, Uri.fromFile(file)) }.isFailure)
            assertEquals(before, tempEpubs())
        }
    }

    private fun tempEpubs(): Set<String> =
        context.cacheDir.listFiles().orEmpty()
            .filter { it.name.startsWith("talevane-") && it.name.endsWith(".epub") }
            .map { it.name }.toSet()

    private fun withArchive(suffix: String, entries: Map<String, String>, test: (File) -> Unit) {
        val file = File.createTempFile("fixture-", suffix, context.cacheDir)
        try {
            ZipOutputStream(file.outputStream()).use { zip ->
                entries.forEach { (name, content) ->
                    zip.putNextEntry(ZipEntry(name))
                    zip.write(content.toByteArray(Charsets.UTF_8))
                    zip.closeEntry()
                }
            }
            test(file)
        } finally {
            file.delete()
        }
    }
}
