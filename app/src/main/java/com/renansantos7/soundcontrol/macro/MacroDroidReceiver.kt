package com.renansantos7.soundcontrol.macro

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.renansantos7.soundcontrol.permission.SystemPermissionState
import com.renansantos7.soundcontrol.service.ControlForegroundService
import com.renansantos7.soundcontrol.service.NotificationFactory
import com.renansantos7.soundcontrol.service.ServiceStateHolder

/**
 * External automation entry point (RF022). Only broadcasts carrying the local secret token are
 * honored; invalid or missing tokens are ignored silently and the token is never logged (RN006).
 */
class MacroDroidReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val expected = MacroTokenStore(context).token()
        val received = intent.getStringExtra(MacroDroidContract.EXTRA_TOKEN)
        if (!MacroToken.matches(received, expected)) return

        ServiceStateHolder.init(context)
        when (intent.action) {
            MacroDroidContract.ACTION_START -> start(context)
            MacroDroidContract.ACTION_STOP -> stop(context)
        }
    }

    private fun start(context: Context) {
        if (!SystemPermissionState.allGranted(context)) {
            Log.w(TAG, "macro start ignored: permissions missing")
            return
        }
        val serviceIntent = Intent(context, ControlForegroundService::class.java)
        if (ServiceStateHolder.running.value) {
            serviceIntent.action = ControlForegroundService.ACTION_EXPAND
            runCatching { context.startService(serviceIntent) }
                .onFailure { Log.w(TAG, "macro expand failed", it) }
            return
        }
        serviceIntent.action = ControlForegroundService.ACTION_START
        try {
            ContextCompat.startForegroundService(context, serviceIntent)
        } catch (error: Exception) {
            // Android 12+ can block foreground service starts from a background broadcast.
            Log.w(TAG, "macro start blocked by background restrictions", error)
        }
    }

    private fun stop(context: Context) {
        if (!ServiceStateHolder.running.value) return
        runCatching {
            context.startService(
                Intent(context, ControlForegroundService::class.java)
                    .setAction(NotificationFactory.ACTION_STOP),
            )
        }.onFailure { Log.w(TAG, "macro stop failed", it) }
    }

    private companion object {
        const val TAG = "SoundControl"
    }
}
