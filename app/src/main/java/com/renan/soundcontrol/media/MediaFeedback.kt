package com.renan.soundcontrol.media

sealed interface MediaFeedback {
    data class Applied(val command: MediaCommand, val state: SessionPlaybackState) : MediaFeedback
    data object Unavailable : MediaFeedback
}
