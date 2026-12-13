package com.renansantos7.soundcontrol.gesture

import com.renansantos7.soundcontrol.feedback.GestureHud
import com.renansantos7.soundcontrol.feedback.HapticController
import com.renansantos7.soundcontrol.feedback.HapticPattern
import com.renansantos7.soundcontrol.feedback.HudKind
import com.renansantos7.soundcontrol.media.MediaCommand
import com.renansantos7.soundcontrol.media.MediaController
import com.renansantos7.soundcontrol.media.MediaFeedback
import com.renansantos7.soundcontrol.media.SessionPlaybackState
import com.renansantos7.soundcontrol.media.VolumeAdjustment
import com.renansantos7.soundcontrol.media.VolumeController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureCoordinatorTest {
    private val media = FakeMedia()
    private val volume = FakeVolume()
    private val haptics = FakeHaptics()
    private val hud = FakeHud()
    private val sources = object : GestureSources {
        override val density: Float = 1f
        override fun viewWidthPx(): Int = 1_000
        override fun systemGestureInsetsPx(): Pair<Int, Int> = 0 to 0
    }

    private fun coordinator(
        holds: HoldScheduler = HoldScheduler.NoOp,
        onStop: () -> Unit = {},
    ) = GestureCoordinator(
        sources = sources,
        config = GestureConfig(density = 1f),
        media = media,
        volume = volume,
        haptics = haptics,
        hud = hud,
        holds = holds,
        onStopRequested = onStop,
    )

    @Test
    fun tapDispatchesTogglePlayPauseWithPlayFeedback() {
        val coordinator = coordinator()

        coordinator.onTouch(500f, 500f, TouchAction.DOWN)
        coordinator.onTouch(500f, 500f, TouchAction.UP)

        assertEquals(listOf(MediaCommand.TogglePlayPause), media.commands)
        assertEquals(listOf(HapticPattern.PLAY), haptics.patterns)
        assertEquals(listOf(HudKind.PLAY), hud.kinds)
    }

    @Test
    fun verticalGestureAdjustsVolumeWithTick() {
        val coordinator = coordinator()

        coordinator.onTouch(500f, 500f, TouchAction.DOWN)
        coordinator.onTouch(500f, 520f, TouchAction.MOVE)
        coordinator.onTouch(500f, 480f, TouchAction.MOVE)

        assertEquals(listOf(1), volume.steps)
        assertEquals(listOf(HapticPattern.VOLUME_TICK), haptics.patterns)
        assertEquals(listOf(HudKind.VOLUME), hud.kinds)
        assertEquals(emptyList<MediaCommand>(), media.commands)
    }

    @Test
    fun unavailableSessionGetsNeutralFeedback() {
        media.available = false
        val coordinator = coordinator()

        coordinator.onTouch(500f, 500f, TouchAction.DOWN)
        coordinator.onTouch(500f, 500f, TouchAction.UP)

        assertEquals(listOf(HapticPattern.NEUTRAL), haptics.patterns)
        assertEquals(listOf(HudKind.UNAVAILABLE), hud.kinds)
    }

    @Test
    fun volumeHudIsHeldUntilTouchUp() {
        val coordinator = coordinator()

        coordinator.onTouch(500f, 500f, TouchAction.DOWN)
        coordinator.onTouch(500f, 520f, TouchAction.MOVE)
        coordinator.onTouch(500f, 480f, TouchAction.MOVE)

        assertEquals(listOf(true), hud.showHolds)
        assertTrue(hud.setHolds.isEmpty())

        coordinator.onTouch(500f, 500f, TouchAction.UP)

        assertEquals(listOf(false), hud.setHolds)
    }

    @Test
    fun longPressRequestsStopWithHapticAndNoMediaCommand() {
        val holds = FakeHolds()
        var stopRequests = 0
        val coordinator = coordinator(holds = holds) { stopRequests++ }

        coordinator.onTouch(500f, 500f, TouchAction.DOWN)
        holds.fire()
        coordinator.onTouch(500f, 500f, TouchAction.UP)

        assertEquals(1, stopRequests)
        assertEquals(listOf(HapticPattern.LONG_PRESS), haptics.patterns)
        assertEquals(emptyList<MediaCommand>(), media.commands)
    }

    @Test
    fun releaseBeforeHoldThresholdCancelsLongPress() {
        val holds = FakeHolds()
        var stopRequests = 0
        val coordinator = coordinator(holds = holds) { stopRequests++ }

        coordinator.onTouch(500f, 500f, TouchAction.DOWN)
        coordinator.onTouch(500f, 500f, TouchAction.UP)

        assertEquals(0, holds.firedCount)
        assertEquals(0, stopRequests)
        assertEquals(listOf(MediaCommand.TogglePlayPause), media.commands)
    }

    @Test
    fun axisLockCancelsScheduledLongPress() {
        val holds = FakeHolds()
        var stopRequests = 0
        val coordinator = coordinator(holds = holds) { stopRequests++ }

        coordinator.onTouch(500f, 500f, TouchAction.DOWN)
        coordinator.onTouch(500f, 520f, TouchAction.MOVE)
        coordinator.onTouch(500f, 480f, TouchAction.MOVE)
        holds.fire()

        assertEquals(0, holds.firedCount)
        assertEquals(0, stopRequests)
        assertEquals(listOf(1), volume.steps)
    }

    private class FakeHolds : HoldScheduler {
        private var pending: (() -> Unit)? = null
        var firedCount = 0
            private set

        override fun schedule(delayMs: Long, action: () -> Unit) {
            pending = action
        }

        override fun cancel() {
            pending = null
        }

        fun fire() {
            val action = pending ?: return
            pending = null
            firedCount++
            action()
        }
    }

    private class FakeMedia(var available: Boolean = true) : MediaController {
        val commands = mutableListOf<MediaCommand>()

        override fun execute(command: MediaCommand): MediaFeedback {
            commands.add(command)
            return if (available) {
                MediaFeedback.Applied(command, SessionPlaybackState.PLAYING)
            } else {
                MediaFeedback.Unavailable
            }
        }
    }

    private class FakeVolume : VolumeController {
        val steps = mutableListOf<Int>()

        override fun adjust(steps: Int): VolumeAdjustment {
            this.steps.add(steps)
            return VolumeAdjustment(appliedSteps = steps, level = 5 + steps, atMin = false, atMax = false)
        }

        override fun currentLevel(): Int = 5
        override fun maxLevel(): Int = 15
    }

    private class FakeHaptics : HapticController {
        val patterns = mutableListOf<HapticPattern>()
        override fun emit(pattern: HapticPattern) {
            patterns.add(pattern)
        }
    }

    private class FakeHud : GestureHud {
        val kinds = mutableListOf<HudKind>()
        val showHolds = mutableListOf<Boolean>()
        val setHolds = mutableListOf<Boolean>()

        override fun show(kind: HudKind, level: Int, max: Int, hold: Boolean, hideDelayMs: Long) {
            kinds.add(kind)
            showHolds.add(hold)
        }

        override fun setHold(hold: Boolean) {
            setHolds.add(hold)
        }
    }
}
