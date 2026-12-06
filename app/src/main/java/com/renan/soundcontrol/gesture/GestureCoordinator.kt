package com.renan.soundcontrol.gesture

import android.view.MotionEvent
import com.renan.soundcontrol.feedback.GestureHud
import com.renan.soundcontrol.feedback.HapticController
import com.renan.soundcontrol.feedback.HapticPattern
import com.renan.soundcontrol.feedback.HudKind
import com.renan.soundcontrol.media.MediaCommand
import com.renan.soundcontrol.media.MediaController
import com.renan.soundcontrol.media.MediaFeedback
import com.renan.soundcontrol.media.SessionPlaybackState
import com.renan.soundcontrol.media.VolumeController

class GestureCoordinator(
    private val sources: GestureSources,
    config: GestureConfig,
    private val media: MediaController,
    private val volume: VolumeController,
    private val haptics: HapticController,
    private val hud: GestureHud,
) {
    private val interpreter = GestureInterpreter(config)

    fun onTouch(x: Float, y: Float, action: Int) {
        when (action) {
            MotionEvent.ACTION_DOWN -> interpreter.onDown(
                x = x,
                y = y,
                viewWidthPx = sources.viewWidthPx(),
                edgeInsetsPx = sources.systemGestureInsetsPx(),
            )
            MotionEvent.ACTION_MOVE -> interpreter.onMove(x, y).forEach(::apply)
            MotionEvent.ACTION_UP -> interpreter.onUp().forEach(::apply)
        }
    }

    private fun apply(action: GestureAction) {
        when (action) {
            GestureAction.TogglePlayPause -> applyMedia(MediaCommand.TogglePlayPause)
            GestureAction.NextTrack -> applyMedia(MediaCommand.Next)
            GestureAction.PreviousTrack -> applyMedia(MediaCommand.Previous)
            is GestureAction.AdjustVolume -> {
                val result = volume.adjust(action.steps)
                when {
                    result.appliedSteps == 0 -> Unit
                    result.atMin || result.atMax -> {
                        haptics.emit(HapticPattern.LIMIT)
                        hud.show(HudKind.VOLUME, result.level, volume.maxLevel())
                    }
                    else -> {
                        haptics.emit(HapticPattern.VOLUME_TICK)
                        hud.show(HudKind.VOLUME, result.level, volume.maxLevel())
                    }
                }
            }
        }
    }

    private fun applyMedia(command: MediaCommand) {
        when (val feedback = media.execute(command)) {
            MediaFeedback.Unavailable -> {
                haptics.emit(HapticPattern.NEUTRAL)
                hud.show(HudKind.UNAVAILABLE)
            }
            is MediaFeedback.Applied -> {
                haptics.emit(hapticFor(feedback))
                hud.show(hudFor(feedback.command, feedback.state))
            }
        }
    }

    private fun hapticFor(feedback: MediaFeedback.Applied): HapticPattern = when {
        feedback.command == MediaCommand.Next || feedback.command == MediaCommand.Previous -> HapticPattern.TRACK_CHANGE
        feedback.state == SessionPlaybackState.PLAYING -> HapticPattern.PLAY
        feedback.state == SessionPlaybackState.PAUSED -> HapticPattern.PAUSE
        else -> HapticPattern.NEUTRAL
    }

    private fun hudFor(command: MediaCommand, state: SessionPlaybackState): HudKind = when (command) {
        MediaCommand.Next -> HudKind.NEXT
        MediaCommand.Previous -> HudKind.PREVIOUS
        MediaCommand.TogglePlayPause -> if (state == SessionPlaybackState.PLAYING) HudKind.PLAY else HudKind.PAUSE
        MediaCommand.Pause -> HudKind.PAUSE
    }
}
