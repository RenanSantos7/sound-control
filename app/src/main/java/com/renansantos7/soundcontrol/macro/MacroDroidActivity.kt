package com.renansantos7.soundcontrol.macro

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.core.content.ContextCompat
import com.renansantos7.soundcontrol.permission.SystemPermissionState
import com.renansantos7.soundcontrol.service.ControlForegroundService
import com.renansantos7.soundcontrol.service.NotificationFactory
import com.renansantos7.soundcontrol.service.ServiceStateHolder

/**
 * Headless entry point for MacroDroid (RF022). It has no UI: it applies the requested action and
 * finishes immediately, never opening the app's interface.
 */
class MacroDroidActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ServiceStateHolder.init(applicationContext)
        when (intent?.action) {
            MacroDroidContract.ACTION_START -> start()
            MacroDroidContract.ACTION_STOP -> stop()
        }
        finish()
    }

    private fun start() {
        if (!SystemPermissionState.allGranted(this)) {
            Log.w(TAG, "macro start ignored: permissions missing")
            return
        }
        if (ServiceStateHolder.running.value) {
            runCatching {
                startService(
                    Intent(this, ControlForegroundService::class.java)
                        .setAction(ControlForegroundService.ACTION_EXPAND),
                )
            }.onFailure { Log.w(TAG, "macro expand failed", it) }
            return
        }
        try {
            ContextCompat.startForegroundService(
                this,
                Intent(this, ControlForegroundService::class.java)
                    .setAction(ControlForegroundService.ACTION_START),
            )
        } catch (error: Exception) {
            // Android 12+ can block foreground service starts from a background launch.
            Log.w(TAG, "macro start blocked by background restrictions", error)
        }
    }

    private fun stop() {
        if (!ServiceStateHolder.running.value) return
        runCatching {
            startService(
                Intent(this, ControlForegroundService::class.java)
                    .setAction(NotificationFactory.ACTION_STOP),
            )
        }.onFailure { Log.w(TAG, "macro stop failed", it) }
    }

    private companion object {
        const val TAG = "SoundControl"
    }
}
