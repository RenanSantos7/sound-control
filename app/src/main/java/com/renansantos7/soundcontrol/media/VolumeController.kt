package com.renansantos7.soundcontrol.media

interface VolumeController {
    fun adjust(steps: Int): VolumeAdjustment
    fun currentLevel(): Int
    fun maxLevel(): Int
}

data class VolumeAdjustment(
    val appliedSteps: Int,
    val level: Int,
    val atMin: Boolean,
    val atMax: Boolean,
)

object VolumeStepCalculator {
    fun steps(distancePx: Float, stepPx: Float): Int = (distancePx / stepPx).toInt()

    fun adjust(current: Int, steps: Int, min: Int, max: Int): VolumeAdjustment {
        val target = (current + steps).coerceIn(min, max)
        return VolumeAdjustment(
            appliedSteps = target - current,
            level = target,
            atMin = target == min && steps < 0,
            atMax = target == max && steps > 0,
        )
    }
}
