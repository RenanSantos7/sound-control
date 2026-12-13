package com.renansantos7.soundcontrol.gesture

data class GestureConfig(
    val density: Float,
    val marginDp: Float = 28f,
    val deadzoneDp: Float = 16f,
    val trackThresholdDp: Float = 64f,
    val volumeStepDp: Float = 40f,
    val longPressMs: Long = 500L,
)
