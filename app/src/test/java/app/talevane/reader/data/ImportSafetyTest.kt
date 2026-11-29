package app.talevane.reader.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class ImportSafetyTest {
    @Test
    fun acceptsExactByteLimit() {
        val source = byteArrayOf(1, 2, 3, 4)
        assertArrayEquals(source, ImportSafety.readBounded(ByteArrayInputStream(source), 4))
    }

    @Test
    fun rejectsOversizedStreamWithoutWritingBeyondLimit() {
        val output = ByteArrayOutputStream()
        assertThrows(IllegalStateException::class.java) {
            ImportSafety.copyBounded(ByteArrayInputStream(ByteArray(9000)), output, 8192)
        }
        assertEquals(8192, output.size())
    }

    @Test
    fun parsesUtf8AndUtf16WithAccents() {
        val xml = "<root><title>El corazón</title></root>"
        for (bytes in listOf(xml.toByteArray(), xml.toByteArray(Charsets.UTF_16))) {
            assertEquals("El corazón", ImportSafety.parseXml(bytes).documentElement.textContent)
        }
    }

    @Test
    fun rejectsExternalEntitiesAndDtdInBothEncodings() {
        val xml = """<!DOCTYPE root [<!ENTITY external SYSTEM "file:///never-read">]><root>&external;</root>"""
        for (bytes in listOf(xml.toByteArray(), xml.toByteArray(Charsets.UTF_16))) {
            assertThrows(IllegalStateException::class.java) { ImportSafety.parseXml(bytes) }
        }
    }

    @Test
    fun rejectsInvalidEncoding() {
        assertThrows(java.nio.charset.CharacterCodingException::class.java) {
            ImportSafety.parseXml(byteArrayOf(0xc3.toByte(), 0x28))
        }
    }

    @Test
    fun rejectsCompressedEntryOverExpansionLimit() {
        val file = File.createTempFile("import-limit-", ".zip")
        try {
            ZipOutputStream(file.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("large.xml"))
                val block = ByteArray(8192)
                repeat((ImportSafety.MAX_ENTRY_BYTES / block.size).toInt() + 1) { zip.write(block) }
                zip.closeEntry()
            }
            ZipFile(file).use { zip ->
                assertThrows(IllegalStateException::class.java) { ImportSafety.Archive(zip).read("large.xml") }
            }
        } finally {
            file.delete()
        }
    }
}
