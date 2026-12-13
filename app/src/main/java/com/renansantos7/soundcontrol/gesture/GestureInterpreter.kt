package com.renansantos7.soundcontrol.gesture

import kotlin.math.abs
import kotlin.math.hypot

class GestureInterpreter(private val config: GestureConfig) {
    private var active = false
    private var rejected = false
    private var startX = 0f
    private var startY = 0f
    private var axis: Axis? = null
    private var volumeAnchorY = 0f
    private var volumeStepsSent = 0
    private var trackCommandSent = false
    private var longPressConsumed = false

    /** Whether the gesture already locked on an axis, which disables the long press. */
    val axisLocked: Boolean
        get() = axis != null

    fun onDown(x: Float, y: Float, viewWidthPx: Int, edgeInsetsPx: Pair<Int, Int>) {
        reset()
        active = true
        val (startInset, endInset) = edgeInsetsPx
        val margin = config.marginDp * config.density
        if (x <= startInset + margin || x >= viewWidthPx - (endInset + margin)) {
            rejected = true
        } else {
            startX = x
            startY = y
        }
    }

    fun onMove(x: Float, y: Float): List<GestureAction> {
        if (!active || rejected || longPressConsumed) return emptyList()
        val dx = x - startX
        val dy = y - startY

        if (axis == null) {
            if (hypot(dx, dy) < config.deadzoneDp * config.density) return emptyList()
            axis = if (abs(dy) >= abs(dx)) Axis.VERTICAL else Axis.HORIZONTAL
            volumeAnchorY = y
        }

        return when (axis) {
            Axis.VERTICAL -> {
                val targetSteps = ((volumeAnchorY - y) / (config.volumeStepDp * config.density)).toInt()
                val delta = targetSteps - volumeStepsSent
                volumeStepsSent = targetSteps
                if (delta == 0) emptyList() else listOf(GestureAction.AdjustVolume(delta))
            }
            Axis.HORIZONTAL -> {
                if (trackCommandSent || abs(dx) < config.trackThresholdDp * config.density) {
                    emptyList()
                } else {
                    trackCommandSent = true
                    listOf(if (dx > 0) GestureAction.NextTrack else GestureAction.PreviousTrack)
                }
            }
            null -> emptyList()
        }
    }

    /**
     * Called when the hold threshold elapses. A long press is recognized only while the touch
     * is still inside the deadzone, so the gesture is finalized and later movement or the
     * release must not produce any media action.
     */
    fun onHoldTimeout(): List<GestureAction> {
        if (!active || rejected || axis != null || longPressConsumed) return emptyList()
        longPressConsumed = true
        return listOf(GestureAction.RequestServiceStop)
    }

    fun onUp(): List<GestureAction> {
        if (!active) return emptyList()
        val result = if (!rejected && axis == null && !longPressConsumed) {
            listOf(GestureAction.TogglePlayPause)
        } else {
            emptyList()
        }
        reset()
        return result
    }

    private fun reset() {
        active = false
        rejected = false
        axis = null
        volumeStepsSent = 0
        trackCommandSent = false
        longPressConsumed = false
    }

    private enum class Axis { VERTICAL, HORIZONTAL }
}
