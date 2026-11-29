package com.lb.asupplayer.subtitle

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class SubtitleTrackTest {
    private val track = SubtitleTrack(
        id = 1,
        name = "English",
        entries = listOf(
            SubtitleEntry(889_180L, 891_223L, "What did I say?"),
            SubtitleEntry(891_224L, 894_226L, "Barry Kripke?"),
            SubtitleEntry(894_227L, 897_896L, "He's sorry. Please."),
            SubtitleEntry(897_897L, 903_026L, "Mercy?"),
        ),
    )

    @Test
    fun advancesPastTheVisiblePhraseWhenMpvReportsOneMillisecondEarlier() {
        val nextStartMs = track.nextPhraseStart(891_223L, visibleStartMs = 891_224L)
        assertEquals(894_227L, nextStartMs)
        assertEquals(897_897L, track.nextPhraseStart(894_226L, visibleStartMs = nextStartMs))
    }

    @Test
    fun keepsTheImminentPhraseWhenNoSubtitleIsVisible() {
        assertEquals(891_224L, track.nextPhraseStart(891_223L, visibleStartMs = null))
    }

    @Test
    fun ignoresAVisibleSubtitleFarFromThePlaybackPosition() {
        assertEquals(891_224L, track.nextPhraseStart(891_223L, visibleStartMs = 897_897L))
    }

    @Test
    fun stopsAtTheLastPhraseWhenItIsAlreadyVisible() {
        assertNull(track.nextPhraseStart(897_896L, visibleStartMs = 897_897L))
    }
}
