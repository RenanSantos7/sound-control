package com.renansantos7.soundcontrol.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VolumeStepCalculatorTest {
    @Test
    fun distanceIsConvertedToDiscreteSteps() {
        assertEquals(2, VolumeStepCalculator.steps(45f, 20f))
        assertEquals(0, VolumeStepCalculator.steps(10f, 20f))
    }

    @Test
    fun stepsAreAppliedRelativeToCurrentLevel() {
        val result = VolumeStepCalculator.adjust(current = 8, steps = 5, min = 0, max = 15)

        assertEquals(5, result.appliedSteps)
        assertEquals(13, result.level)
        assertFalse(result.atMin)
        assertFalse(result.atMax)
    }

    @Test
    fun lowerLimitClampsAndReportsLimitOnce() {
        val result = VolumeStepCalculator.adjust(current = 3, steps = -5, min = 0, max = 15)

        assertEquals(-3, result.appliedSteps)
        assertEquals(0, result.level)
        assertTrue(result.atMin)
    }

    @Test
    fun upperLimitClampsAndReportsLimit() {
        val result = VolumeStepCalculator.adjust(current = 14, steps = 5, min = 0, max = 15)

        assertEquals(1, result.appliedSteps)
        assertEquals(15, result.level)
        assertTrue(result.atMax)
    }
}
