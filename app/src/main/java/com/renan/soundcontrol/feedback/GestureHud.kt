package com.renan.soundcontrol.feedback

interface GestureHud {
    fun show(kind: HudKind, level: Int = 0, max: Int = 0)
}

enum class HudKind { PLAY, PAUSE, NEXT, PREVIOUS, VOLUME, UNAVAILABLE }
