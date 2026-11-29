package com.lb.asupplayer.subtitle

data class SubtitleTrack(
    val id: Int,
    val name: String,
    val entries: List<SubtitleEntry>,
) {
    fun getActiveEntry(timeMs: Long): SubtitleEntry? {
        val candidate = entries.getOrNull(lastIndexAtOrBefore(timeMs)) ?: return null
        return candidate.takeIf { timeMs < it.endMs }
    }

    fun nextPhraseStart(timeMs: Long, visibleStartMs: Long?): Long? {
        // MPV can report a position one millisecond before the already visible cue.
        val referenceMs = visibleStartMs?.takeIf { it - timeMs == 1L } ?: timeMs
        return entries.getOrNull(lastIndexAtOrBefore(referenceMs) + 1)?.startMs
    }

    fun lastIndexAtOrBefore(timeMs: Long): Int {
        var lo = 0
        var hi = entries.size - 1
        var found = -1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            if (entries[mid].startMs <= timeMs) {
                found = mid
                lo = mid + 1
            } else {
                hi = mid - 1
            }
        }
        return found
    }
}
