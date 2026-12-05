package com.renan.soundcontrol.media

import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.util.Log

class MediaNotificationListener : NotificationListenerService() {
    private var manager: MediaSessionManager? = null

    private val sessionsCallback = object : MediaSessionManager.OnActiveSessionsChangedListener {
        override fun onActiveSessionsChanged(controllers: MutableList<MediaController>?) {
            val sessions = controllers.orEmpty()
            Log.d(TAG, "active sessions: ${sessions.size}")
            sessions.forEach { controller ->
                val state = controller.playbackState?.state?.let(::stateName).orEmpty()
                Log.d(TAG, "session=${controller.sessionToken} package=${controller.packageName} state=$state")
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        manager = getSystemService(MEDIA_SESSION_SERVICE) as? MediaSessionManager
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        try {
            manager?.addOnActiveSessionsChangedListener(sessionsCallback, null)
            Log.d(TAG, "notification listener connected")
        } catch (e: SecurityException) {
            Log.w(TAG, "notification listener not authorized", e)
        }
    }

    override fun onListenerDisconnected() {
        manager?.removeOnActiveSessionsChangedListener(sessionsCallback)
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        manager?.removeOnActiveSessionsChangedListener(sessionsCallback)
        super.onDestroy()
    }

    private fun stateName(state: Int): String = when (state) {
        PlaybackState.STATE_PLAYING -> "PLAYING"
        PlaybackState.STATE_PAUSED -> "PAUSED"
        PlaybackState.STATE_STOPPED -> "STOPPED"
        else -> "OTHER($state)"
    }

    companion object {
        private const val TAG = "SoundControl"
    }
}
