package com.renansantos7.soundcontrol.gesture

import com.renansantos7.soundcontrol.feedback.DEFAULT_HUD_DELAY_MS
import com.renansantos7.soundcontrol.feedback.GestureHud
import com.renansantos7.soundcontrol.feedback.HapticController
import com.renansantos7.soundcontrol.feedback.HapticPattern
import com.renansantos7.soundcontrol.feedback.HudKind
import com.renansantos7.soundcontrol.feedback.VOLUME_HUD_DELAY_MS
import com.renansantos7.soundcontrol.media.MediaCommand
import com.renansantos7.soundcontrol.media.MediaController
import com.renansantos7.soundcontrol.media.MediaFeedback
import com.renansantos7.soundcontrol.media.SessionPlaybackState
import com.renansantos7.soundcontrol.media.VolumeController

class GestureCoordinator(
    private val sources: GestureSources,
    private val config: GestureConfig,
    private val media: MediaController,
    private val volume: VolumeController,
    private val haptics: HapticController,
    private val hud: GestureHud,
    private val holds: HoldScheduler = HoldScheduler.NoOp,
    private val onStopRequested: () -> Unit = {},
) {
    private val interpreter = GestureInterpreter(config)
    private var volumeHoldActive = false

    fun onTouch(x: Float, y: Float, action: Int) {
        when (action) {
            TouchAction.DOWN -> {
                interpreter.onDown(
                    x = x,
                    y = y,
                    viewWidthPx = sources.viewWidthPx(),
                    edgeInsetsPx = sources.systemGestureInsetsPx(),
                )
                holds.schedule(config.longPressMs) { onHoldTimeout() }
            }
            TouchAction.MOVE -> {
                if (interpreter.axisLocked) holds.cancel()
                interpreter.onMove(x, y).forEach(::apply)
            }
            TouchAction.UP -> {
                holds.cancel()
                interpreter.onUp().forEach(::apply)
                if (volumeHoldActive) {
                    hud.setHold(false)
                    volumeHoldActive = false
                }
            }
        }
    }

    private fun onHoldTimeout() {
        interpreter.onHoldTimeout().forEach(::apply)
    }

    private fun apply(action: GestureAction) {
        when (action) {
            GestureAction.TogglePlayPause -> applyMedia(MediaCommand.TogglePlayPause)
            GestureAction.NextTrack -> applyMedia(MediaCommand.Next)
            GestureAction.PreviousTrack -> applyMedia(MediaCommand.Previous)
            GestureAction.RequestServiceStop -> {
                haptics.emit(HapticPattern.LONG_PRESS)
                onStopRequested()
            }
            is GestureAction.AdjustVolume -> {
                val result = volume.adjust(action.steps)
                if (result.appliedSteps != 0) {
                    volumeHoldActive = true
                    haptics.emit(if (result.atMin || result.atMax) HapticPattern.LIMIT else HapticPattern.VOLUME_TICK)
                    hud.show(
                        kind = HudKind.VOLUME,
                        level = result.level,
                        max = volume.maxLevel(),
                        hold = true,
                        hideDelayMs = VOLUME_HUD_DELAY_MS,
                    )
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
