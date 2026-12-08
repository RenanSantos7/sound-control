package com.renansantos7.soundcontrol.feedback

const val DEFAULT_HUD_DELAY_MS = 1_000L
const val VOLUME_HUD_DELAY_MS = 300L

interface GestureHud {
    fun show(
        kind: HudKind,
        level: Int = 0,
        max: Int = 0,
        hold: Boolean = false,
        hideDelayMs: Long = DEFAULT_HUD_DELAY_MS,
    )

    fun setHold(hold: Boolean)
}

enum class HudKind { PLAY, PAUSE, NEXT, PREVIOUS, VOLUME, UNAVAILABLE }
