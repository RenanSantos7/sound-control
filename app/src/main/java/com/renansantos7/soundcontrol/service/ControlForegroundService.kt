package com.renansantos7.soundcontrol.service

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.Log
import com.renansantos7.soundcontrol.feedback.AndroidHapticController
import com.renansantos7.soundcontrol.feedback.HapticController
import com.renansantos7.soundcontrol.media.AudioVolumeController
import com.renansantos7.soundcontrol.media.MediaCommand
import com.renansantos7.soundcontrol.media.MediaController
import com.renansantos7.soundcontrol.media.MediaSessionController
import com.renansantos7.soundcontrol.media.VolumeController
import com.renansantos7.soundcontrol.overlay.OverlayWindowController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ControlForegroundService : Service() {
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(serviceJob + Dispatchers.Default)
    private lateinit var overlay: OverlayWindowController
    private lateinit var media: MediaController
    private lateinit var volume: VolumeController
    private lateinit var haptics: HapticController
    private var monitorStarted = false
    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF && ::overlay.isInitialized) {
                overlay.collapse()
                Log.d(TAG, "screen off: overlay collapsed to tab")
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        NotificationFactory.createChannel(this)
        startForeground(
            NotificationFactory.NOTIFICATION_ID,
            NotificationFactory.build(this),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
        media = MediaSessionController(this)
        volume = AudioVolumeController(this)
        haptics = AndroidHapticController(this)
        overlay = OverlayWindowController(this, media, volume, haptics)
        registerReceiver(screenOffReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF), Context.RECEIVER_NOT_EXPORTED)
        ServiceStateHolder.init(this)
        ServiceStateHolder.setRunning(true)
        Log.d(TAG, "onCreate")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == NotificationFactory.ACTION_STOP) {
            pauseAndStop()
            return START_NOT_STICKY
        }
        if (!Settings.canDrawOverlays(this)) {
            Log.w(TAG, "overlay permission missing, stopping")
            pauseAndStop()
            return START_NOT_STICKY
        }
        overlay.showExpanded()
        startPermissionMonitor()
        Handler(Looper.getMainLooper()).postDelayed({ ServiceStateHolder.requestRefresh() }, TILE_REFRESH_DELAY_MS)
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
                    withContext(Dispatchers.Main) { pauseAndStop() }
                    break
                }
            }
        }
    }

    private fun pauseAndStop() {
        serviceScope.launch {
            runCatching { media.execute(MediaCommand.Pause) }
            withContext(Dispatchers.Main) { stopSelf() }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        pauseAndStop()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(screenOffReceiver) }
        serviceJob.cancel()
        overlay.hide()
        ServiceStateHolder.setRunning(false)
        Log.d(TAG, "onDestroy")
        super.onDestroy()
    }

    companion object {
        private const val TAG = "SoundControl"
        private const val CHECK_INTERVAL_MS = 2_000L
        private const val TILE_REFRESH_DELAY_MS = 1_000L
    }
}
