package app.talevane.reader.data

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.io.StringReader
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Document
import org.xml.sax.InputSource
import org.xml.sax.SAXException

/** Provisional import limits; tune against the Android baseline before release. */
internal object ImportSafety {
    const val MAX_FILE_BYTES = 128L * 1024 * 1024
    const val MAX_ENTRY_BYTES = 8L * 1024 * 1024
    const val MAX_EXPANDED_BYTES = 32L * 1024 * 1024
    const val MAX_ZIP_ENTRIES = 10_000

    fun copyBounded(input: InputStream, output: OutputStream, limit: Long = MAX_FILE_BYTES): Long {
        require(limit >= 0)
        val buffer = ByteArray(8192)
        var total = 0L
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            if (count == 0) continue
            check(count.toLong() <= limit - total) {
                "El documento supera el tamaño máximo de importación."
            }
            output.write(buffer, 0, count)
            total += count
        }
        return total
    }

    fun readBounded(input: InputStream, limit: Long = MAX_ENTRY_BYTES): ByteArray {
        val output = ByteArrayOutputStream()
        copyBounded(input, output, limit)
        return output.toByteArray()
    }

    /** Counts actual decompressed bytes, even when ZIP metadata is absent or incorrect. */
    class Archive(private val zip: ZipFile) {
        private var remaining = MAX_EXPANDED_BYTES

        init {
            check(zip.size() <= MAX_ZIP_ENTRIES) { "El documento contiene demasiadas entradas." }
        }

        fun read(name: String): ByteArray {
            val entry = zip.getEntry(name) ?: error("Falta una parte del documento.")
            check(!entry.isDirectory) { "Parte del documento no válida." }
            val limit = minOf(MAX_ENTRY_BYTES, remaining)
            check(entry.size < 0 || entry.size <= limit) {
                "El contenido descomprimido supera el límite de importación."
            }
            val bytes = zip.getInputStream(entry).use { readBounded(it, limit) }
            remaining -= bytes.size
            return bytes
        }
    }

    /** EPUB and OOXML metadata use UTF-8 or UTF-16. Decode before checking declarations,
     * so a UTF-16 document cannot bypass the DTD guard. No external entity is resolved. */
    fun parseXml(bytes: ByteArray): Document {
        check(bytes.size.toLong() <= MAX_ENTRY_BYTES) { "XML demasiado grande." }
        val xml = decodeXml(bytes)
        check(!xml.contains("<!DOCTYPE") && !xml.contains("<!ENTITY")) {
            "El documento contiene declaraciones XML no permitidas."
        }
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
            isExpandEntityReferences = false
            // Some Android XML factories do not implement all desktop JAXP features.
            // The decoded-input guard above and rejecting resolver below are mandatory.
            runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
            runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
            runCatching { setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) }
        }
        val builder = factory.newDocumentBuilder()
        builder.setEntityResolver { _, _ -> throw SAXException("Entidad XML externa no permitida.") }
        return builder.parse(InputSource(StringReader(xml)))
    }

    private fun decodeXml(bytes: ByteArray): String {
        fun has(vararg prefix: Int): Boolean = bytes.size >= prefix.size &&
            prefix.indices.all { (bytes[it].toInt() and 255) == prefix[it] }

        val (charset, skip) = when {
            has(0x00, 0x00, 0xfe, 0xff) || has(0xff, 0xfe, 0x00, 0x00) ->
                error("Codificación XML no compatible.")
            has(0xef, 0xbb, 0xbf) -> Charsets.UTF_8 to 3
            has(0xfe, 0xff) -> Charsets.UTF_16BE to 2
            has(0xff, 0xfe) -> Charsets.UTF_16LE to 2
            has(0x00, 0x3c) -> Charsets.UTF_16BE to 0
            has(0x3c, 0x00) -> Charsets.UTF_16LE to 0
            else -> Charsets.UTF_8 to 0
        }
        return charset.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes, skip, bytes.size - skip)).toString()
            .also { check('\u0000' !in it) { "XML no válido." } }
    }
}
