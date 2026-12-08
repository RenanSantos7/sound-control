package com.renansantos7.soundcontrol

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.renansantos7.soundcontrol.service.ControlForegroundService
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ServiceLifecycleTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun serviceStartsAndStops() {
        assumeTrue("SYSTEM_ALERT_WINDOW is required", Settings.canDrawOverlays(context))
        val intent = Intent(context, ControlForegroundService::class.java)

        context.startForegroundService(intent)
        assertTrue("service did not start", waitForService(expectedRunning = true))

        context.stopService(intent)
        assertTrue("service did not stop", waitForService(expectedRunning = false))
    }

    private fun waitForService(expectedRunning: Boolean): Boolean {
        val target = ComponentName(context, ControlForegroundService::class.java)
        repeat(POLL_TIMES) {
            val running = runningServices().any { it.service.className == target.className }
            if (running == expectedRunning) return true
            Thread.sleep(POLL_INTERVAL_MS)
        }
        return false
    }

    private fun runningServices(): List<ActivityManager.RunningServiceInfo> {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return manager.getRunningServices(MAX_SERVICES)
    }

    private companion object {
        const val POLL_TIMES = 30
        const val POLL_INTERVAL_MS = 100L
        const val MAX_SERVICES = 100
    }
}
