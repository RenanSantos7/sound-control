package com.renan.soundcontrol.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import com.renan.soundcontrol.overlay.OverlayWindowController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ControlForegroundService : Service() {
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(serviceJob + Dispatchers.Default)
    private lateinit var overlay: OverlayWindowController
    private var monitorStarted = false

    override fun onCreate() {
        super.onCreate()
        NotificationFactory.createChannel(this)
        startForeground(NotificationFactory.NOTIFICATION_ID, NotificationFactory.build(this))
        overlay = OverlayWindowController(this)
        Log.d(TAG, "onCreate")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == NotificationFactory.ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!Settings.canDrawOverlays(this)) {
            Log.w(TAG, "overlay permission missing, stopping")
            stopSelf()
            return START_NOT_STICKY
        }
        overlay.showExpanded()
        startPermissionMonitor()
        return START_STICKY
    }

    private fun startPermissionMonitor() {
        if (monitorStarted) return
        monitorStarted = true
        serviceScope.launch {
            while (isActive) {
                delay(CHECK_INTERVAL_MS)
                if (!Settings.canDrawOverlays(this@ControlForegroundService)) {
                    Log.w(TAG, "overlay permission revoked, stopping")
                    withContext(Dispatchers.Main) { stopSelf() }
                    break
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        stopSelf()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        serviceJob.cancel()
        overlay.hide()
        Log.d(TAG, "onDestroy")
        super.onDestroy()
    }

    companion object {
        private const val TAG = "SoundControl"
        private const val CHECK_INTERVAL_MS = 2_000L
    }
}
