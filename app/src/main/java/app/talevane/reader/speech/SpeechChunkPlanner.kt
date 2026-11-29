package app.talevane.reader.speech

/** Chooses a bounded end offset without altering the canonical book text. */
internal object SpeechChunkPlanner {
    fun end(text: String, start: Int, maxChars: Int, minUsefulSplit: Int): Int {
        require(start in 0..text.length && maxChars >= 2 && minUsefulSplit in 1..maxChars)
        val hardEnd = start + minOf(maxChars, text.length - start)
        if (hardEnd == text.length) return hardEnd
        val minEnd = start + minUsefulSplit
        // Prefer complete paragraphs, then sentences, then a word boundary.
        val paragraph = text.lastIndexOf("\n\n", hardEnd - 2)
        if (paragraph >= start && paragraph + 2 >= minEnd) return paragraph + 2
        val page = text.lastIndexOf('\u000C', hardEnd - 1)
        if (page >= start && page + 1 >= minEnd) return page + 1
        for (i in hardEnd - 1 downTo minEnd - 1) {
            if (text[i] in ".!?…;:" && text.getOrNull(i + 1)?.isWhitespace() == true) return i + 1
        }
        // A short natural fragment is preferable to splitting a normal word.
        for (i in hardEnd - 1 downTo start) {
            if (text[i].isWhitespace() && i > start) return i + 1
        }
        // An exceptionally long unbroken token must still make progress.
        return if (text[hardEnd - 1].isHighSurrogate() && text[hardEnd].isLowSurrogate()) hardEnd - 1
        else hardEnd
    }
}
