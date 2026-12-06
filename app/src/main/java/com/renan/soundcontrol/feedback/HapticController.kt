package com.renan.soundcontrol.feedback

interface HapticController {
    fun emit(pattern: HapticPattern)
}

enum class HapticPattern {
    PLAY,
    PAUSE,
    VOLUME_TICK,
    LIMIT,
    TRACK_CHANGE,
    NEUTRAL,
}
