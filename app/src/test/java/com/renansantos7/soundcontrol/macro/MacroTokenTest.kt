package com.renansantos7.soundcontrol.macro

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MacroTokenTest {
    private val expected = "6f1c2b7e-0000-4000-8000-000000000001"

    @Test
    fun matchingTokenIsAccepted() {
        assertTrue(MacroToken.matches(expected, expected))
    }

    @Test
    fun wrongTokenIsRejected() {
        assertFalse(MacroToken.matches("6f1c2b7e-0000-4000-8000-000000000002", expected))
    }

    @Test
    fun missingTokenIsRejected() {
        assertFalse(MacroToken.matches(null, expected))
    }

    @Test
    fun emptyTokenIsRejected() {
        assertFalse(MacroToken.matches("", expected))
    }

    @Test
    fun prefixOfTokenIsRejected() {
        assertFalse(MacroToken.matches(expected.take(10), expected))
    }
}
