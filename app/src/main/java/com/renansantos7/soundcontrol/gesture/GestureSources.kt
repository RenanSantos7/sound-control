package com.renansantos7.soundcontrol.gesture

interface GestureSources {
    val density: Float
    fun viewWidthPx(): Int
    fun systemGestureInsetsPx(): Pair<Int, Int>
}
