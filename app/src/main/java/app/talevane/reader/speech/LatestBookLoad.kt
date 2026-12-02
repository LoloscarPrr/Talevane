package app.talevane.reader.speech

/** Main-thread-owned request gate. Only the newest pending load may change playback. */
internal class LatestBookLoad {
    private var sequence = 0L
    var pending: Boolean = false
        private set

    fun begin(): Long {
        pending = true
        return ++sequence
    }

    fun cancel() {
        sequence++
        pending = false
    }

    fun complete(token: Long): Boolean {
        if (!pending || token != sequence) return false
        pending = false
        return true
    }
}
