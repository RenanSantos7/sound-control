package com.renan.soundcontrol.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.renan.soundcontrol.overlay.OverlayWindowController

class ControlForegroundService : Service() {
    private lateinit var overlay: OverlayWindowController

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate")
        NotificationFactory.createChannel(this)
        startForeground(NotificationFactory.NOTIFICATION_ID, NotificationFactory.build(this))
        overlay = OverlayWindowController(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == NotificationFactory.ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        overlay.showExpanded()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        overlay.hide()
        Log.d(TAG, "onDestroy")
        super.onDestroy()
    }

    companion object {
        private const val TAG = "SoundControl"
    }
}
