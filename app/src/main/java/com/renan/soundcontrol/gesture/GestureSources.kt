package com.renan.soundcontrol.gesture

interface GestureSources {
    val density: Float
    fun viewWidthPx(): Int
    fun systemGestureInsetsPx(): Pair<Int, Int>
}
