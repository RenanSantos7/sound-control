package com.renansantos7.soundcontrol.feedback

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
    LONG_PRESS,
}
