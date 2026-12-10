package app.talevane.reader.speech

/**
 * Main-thread-owned buffer bookkeeping. Each reset invalidates all previously
 * reserved work and utterance IDs. No Android, storage or TTS dependencies.
 */
internal class NarrationQueue(private val capacity: Int = 3) {
    init { require(capacity > 0) }

    private val reservedStarts = mutableSetOf<Int>()
    private val utterances = mutableMapOf<String, SpeechChunk>()

    var generation: Long = 0L
        private set
    var tail: Int = 0
        private set

    val isEmpty: Boolean get() = reservedStarts.isEmpty()

    fun reset(position: Int): Long {
        require(position >= 0)
        generation++
        reservedStarts.clear()
        utterances.clear()
        tail = position
        return generation
    }

    fun isCurrent(token: Long): Boolean = token == generation

    fun canFill(token: Long, contentLength: Int): Boolean =
        isCurrent(token) && tail < contentLength && reservedStarts.size < capacity

    fun reserve(token: Long, start: Int): Boolean =
        isCurrent(token) && start == tail && reservedStarts.size < capacity &&
            reservedStarts.add(start)

    fun register(token: Long, id: String, chunk: SpeechChunk): Boolean {
        if (!isCurrent(token) || chunk.generation != token ||
            chunk.requestedStart !in reservedStarts || id in utterances ||
            utterances.values.any { it.requestedStart == chunk.requestedStart }
        ) return false
        utterances[id] = chunk
        return true
    }

    fun lookup(id: String?): SpeechChunk? =
        id?.let(utterances::get)?.takeIf { isCurrent(it.generation) }

    fun complete(id: String?): SpeechChunk? {
        val key = id ?: return null
        val chunk = lookup(key) ?: return null
        utterances.remove(key)
        reservedStarts.remove(chunk.requestedStart)
        return chunk
    }

    fun discard(token: Long, start: Int) {
        if (!isCurrent(token)) return
        reservedStarts.remove(start)
        utterances.entries.removeAll { it.value.requestedStart == start }
    }

    fun advance(token: Long, end: Int) {
        if (isCurrent(token)) tail = maxOf(tail, end)
    }
}
