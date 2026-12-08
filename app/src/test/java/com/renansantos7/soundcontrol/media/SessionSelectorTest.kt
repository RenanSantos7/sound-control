package com.renansantos7.soundcontrol.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionSelectorTest {
    @Test
    fun picksFirstPlayingSession() {
        val sessions = listOf(
            SessionInfo("paused", SessionPlaybackState.PAUSED),
            SessionInfo("playing", SessionPlaybackState.PLAYING),
            SessionInfo("another", SessionPlaybackState.PLAYING),
        )

        assertEquals(SessionInfo("playing", SessionPlaybackState.PLAYING), SessionSelector.select(sessions))
    }

    @Test
    fun fallsBackToMostRecentSessionWhenNothingIsPlaying() {
        val sessions = listOf(
            SessionInfo("old", SessionPlaybackState.PAUSED),
            SessionInfo("recent", SessionPlaybackState.OTHER),
        )

        assertEquals(SessionInfo("recent", SessionPlaybackState.OTHER), SessionSelector.select(sessions))
    }

    @Test
    fun returnsNullWhenNoSessionExists() {
        assertNull(SessionSelector.select(emptyList()))
    }
}
