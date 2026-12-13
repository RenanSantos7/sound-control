package com.renansantos7.soundcontrol.gesture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureInterpreterTest {
    private val interpreter = GestureInterpreter(GestureConfig(density = 1f))
    private val width = 1_000
    private val noInsets = 0 to 0

    @Test
    fun downInsideSystemEdgeIsRejected() {
        interpreter.onDown(x = 20f, y = 500f, viewWidthPx = width, edgeInsetsPx = noInsets)

        assertTrue(interpreter.onMove(500f, 500f).isEmpty())
        assertTrue(interpreter.onUp().isEmpty())
    }

    @Test
    fun downAfterMinimumMarginProducesTap() {
        interpreter.onDown(x = 29f, y = 500f, viewWidthPx = width, edgeInsetsPx = noInsets)

        assertEquals(listOf(GestureAction.TogglePlayPause), interpreter.onUp())
    }

    @Test
    fun movementBelowDeadzoneIsStillATap() {
        interpreter.onDown(x = 500f, y = 500f, viewWidthPx = width, edgeInsetsPx = noInsets)

        assertTrue(interpreter.onMove(505f, 505f).isEmpty())
        assertEquals(listOf(GestureAction.TogglePlayPause), interpreter.onUp())
    }

    @Test
    fun verticalLockUsesRelativeMovementWithoutInitialJump() {
        interpreter.onDown(x = 500f, y = 500f, viewWidthPx = width, edgeInsetsPx = noInsets)

        assertTrue(interpreter.onMove(500f, 515f).isEmpty())
        assertTrue(interpreter.onMove(500f, 520f).isEmpty())
        assertEquals(listOf(GestureAction.AdjustVolume(1)), interpreter.onMove(500f, 480f))
        assertEquals(listOf(GestureAction.AdjustVolume(1)), interpreter.onMove(500f, 440f))
        assertTrue(interpreter.onUp().isEmpty())
    }

    @Test
    fun horizontalThresholdSendsExactlyOneTrackCommand() {
        interpreter.onDown(x = 500f, y = 500f, viewWidthPx = width, edgeInsetsPx = noInsets)

        assertTrue(interpreter.onMove(520f, 500f).isEmpty())
        assertEquals(listOf(GestureAction.NextTrack), interpreter.onMove(564f, 500f))
        assertTrue(interpreter.onMove(700f, 500f).isEmpty())
        assertTrue(interpreter.onUp().isEmpty())
    }

    @Test
    fun swipeLeftSendsPreviousTrack() {
        interpreter.onDown(x = 500f, y = 500f, viewWidthPx = width, edgeInsetsPx = noInsets)

        assertTrue(interpreter.onMove(480f, 500f).isEmpty())
        assertEquals(listOf(GestureAction.PreviousTrack), interpreter.onMove(430f, 500f))
    }

    @Test
    fun holdInsideDeadzoneRequestsStopWithoutPlayPauseOnRelease() {
        interpreter.onDown(x = 500f, y = 500f, viewWidthPx = width, edgeInsetsPx = noInsets)

        assertEquals(listOf(GestureAction.RequestServiceStop), interpreter.onHoldTimeout())
        assertTrue(interpreter.onUp().isEmpty())
    }

    @Test
    fun movementAfterLongPressIsIgnored() {
        interpreter.onDown(x = 500f, y = 500f, viewWidthPx = width, edgeInsetsPx = noInsets)
        interpreter.onHoldTimeout()

        assertTrue(interpreter.onMove(500f, 300f).isEmpty())
        assertTrue(interpreter.onUp().isEmpty())
    }

    @Test
    fun holdAfterAxisLockDoesNotRequestStop() {
        interpreter.onDown(x = 500f, y = 500f, viewWidthPx = width, edgeInsetsPx = noInsets)
        interpreter.onMove(500f, 520f)

        assertTrue(interpreter.axisLocked)
        assertTrue(interpreter.onHoldTimeout().isEmpty())
    }

    @Test
    fun holdOnRejectedEdgeDoesNotRequestStop() {
        interpreter.onDown(x = 20f, y = 500f, viewWidthPx = width, edgeInsetsPx = noInsets)

        assertTrue(interpreter.onHoldTimeout().isEmpty())
    }

    @Test
    fun longPressIsRecognizedOnlyOncePerGesture() {
        interpreter.onDown(x = 500f, y = 500f, viewWidthPx = width, edgeInsetsPx = noInsets)

        assertEquals(listOf(GestureAction.RequestServiceStop), interpreter.onHoldTimeout())
        assertTrue(interpreter.onHoldTimeout().isEmpty())
    }
}
