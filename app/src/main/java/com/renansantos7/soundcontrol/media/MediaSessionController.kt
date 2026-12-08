package com.renansantos7.soundcontrol.media

import android.content.ComponentName
import android.content.Context
import android.media.session.MediaController as AndroidMediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.util.Log

class MediaSessionController(context: Context) : MediaController {
    private val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    private val listenerComponent = ComponentName(context, MediaNotificationListener::class.java)

    override fun execute(command: MediaCommand): MediaFeedback {
        val controllers = activeControllers()
        val infos = controllers.map { SessionInfo(it.packageName.orEmpty(), stateOf(it.playbackState?.state)) }
        val chosen = SessionSelector.select(infos) ?: return MediaFeedback.Unavailable
        val controller = controllers[infos.indexOf(chosen)]
        val transport = controller.transportControls

        when (command) {
            MediaCommand.TogglePlayPause -> {
                if (chosen.state == SessionPlaybackState.PLAYING) transport.pause() else transport.play()
            }
            MediaCommand.Next -> transport.skipToNext()
            MediaCommand.Previous -> transport.skipToPrevious()
            MediaCommand.Pause -> transport.pause()
        }

        val state = when (command) {
            MediaCommand.TogglePlayPause -> if (chosen.state == SessionPlaybackState.PLAYING) {
                SessionPlaybackState.PAUSED
            } else {
                SessionPlaybackState.PLAYING
            }
            MediaCommand.Pause -> SessionPlaybackState.PAUSED
            else -> chosen.state
        }
        Log.d(TAG, "command=$command package=${chosen.packageName} state=$state")
        return MediaFeedback.Applied(command, state)
    }

    private fun activeControllers(): List<AndroidMediaController> = try {
        manager.getActiveSessions(listenerComponent)
    } catch (e: SecurityException) {
        Log.w(TAG, "media sessions unavailable", e)
        emptyList()
    }

    private fun stateOf(state: Int?): SessionPlaybackState = when (state) {
        PlaybackState.STATE_PLAYING -> SessionPlaybackState.PLAYING
        PlaybackState.STATE_PAUSED -> SessionPlaybackState.PAUSED
        else -> SessionPlaybackState.OTHER
    }

    companion object {
        private const val TAG = "SoundControl"
    }
}
