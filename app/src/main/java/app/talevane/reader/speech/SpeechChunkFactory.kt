package app.talevane.reader.speech

import app.talevane.reader.language.BookLanguage

internal data class SpeechChunk(
    val requestedStart: Int,
    val start: Int,
    val end: Int,
    val text: String,
    val sourceBoundaries: IntArray,
    val generation: Long
) {
    fun sourceOffset(ttsBoundary: Int): Int =
        sourceBoundaries[ttsBoundary.coerceIn(0, sourceBoundaries.lastIndex)]
}

/** Pure chunk preparation. No Android service, TTS engine, or storage access. */
internal object SpeechChunkFactory {
    fun build(
        text: String,
        startPosition: Int,
        generation: Long,
        fastStart: Boolean,
        protectedTerms: Set<String>,
        correctObviousTypos: Boolean,
        language: BookLanguage
    ): SpeechChunk? {
        val requestedStart = startPosition.coerceIn(0, text.length)
        var cursor = requestedStart
        val maxChunk = if (fastStart) 550 else 1800
        val minimumUsefulSplit = if (fastStart) 160 else 600

        while (cursor < text.length) {
            val end = SpeechChunkPlanner.end(text, cursor, maxChunk, minimumUsefulSplit)

            val normalized = SpeechTextNormalizer.normalize(
                raw = text.substring(cursor, end),
                protectedTerms = protectedTerms,
                correctObviousTypos = correctObviousTypos,
                language = language
            )
            if (normalized.text.isNotBlank()) {
                return SpeechChunk(
                    requestedStart = requestedStart,
                    start = cursor,
                    end = end,
                    text = normalized.text,
                    sourceBoundaries = normalized.sourceBoundaries,
                    generation = generation
                )
            }
            cursor = end
        }
        return null
    }
}
