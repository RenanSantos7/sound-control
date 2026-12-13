package com.renansantos7.soundcontrol.shortcut

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppExclusionsTest {
    @Test
    fun systemToolsAreExcluded() {
        assertTrue(AppExclusions.isExcluded("com.android.settings", handlesEmail = false))
        assertTrue(AppExclusions.isExcluded("com.android.stk", handlesEmail = false))
    }

    @Test
    fun camerasAreExcluded() {
        assertTrue(AppExclusions.isExcluded("com.android.camera2", handlesEmail = false))
        assertTrue(AppExclusions.isExcluded("com.motorola.camera5", handlesEmail = false))
    }

    @Test
    fun storageAndEmailAreExcluded() {
        assertTrue(AppExclusions.isExcluded("com.google.android.apps.docs", handlesEmail = false))
        assertTrue(AppExclusions.isExcluded("com.google.android.gm", handlesEmail = false))
        assertTrue(AppExclusions.isExcluded("com.example.unknownmail", handlesEmail = true))
    }

    @Test
    fun mapsIsNotExcluded() {
        assertFalse(AppExclusions.isExcluded("com.google.android.apps.maps", handlesEmail = false))
    }

    @Test
    fun ordinaryPlayerIsNotExcluded() {
        assertFalse(AppExclusions.isExcluded("com.google.android.apps.youtube.music", handlesEmail = false))
    }
}
