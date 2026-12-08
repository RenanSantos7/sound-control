package com.renansantos7.soundcontrol.media

object SessionSelector {
    fun select(sessions: List<SessionInfo>): SessionInfo? =
        sessions.firstOrNull { it.state == SessionPlaybackState.PLAYING } ?: sessions.lastOrNull()
}
