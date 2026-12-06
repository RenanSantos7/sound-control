package com.renan.soundcontrol.media

enum class SessionPlaybackState { PLAYING, PAUSED, OTHER }

data class SessionInfo(val packageName: String, val state: SessionPlaybackState)
