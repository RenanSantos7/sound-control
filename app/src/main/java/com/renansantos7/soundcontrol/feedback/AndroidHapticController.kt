package com.renansantos7.soundcontrol.feedback

import android.content.Context
import android.os.Vibrator
import android.os.VibrationEffect

class AndroidHapticController(context: Context) : HapticController {
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    override fun emit(pattern: HapticPattern) {
        val effect = when (pattern) {
            HapticPattern.PLAY -> VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE)
            HapticPattern.PAUSE -> VibrationEffect.createWaveform(longArrayOf(0, 30, 60, 30), -1)
            HapticPattern.VOLUME_TICK -> VibrationEffect.createOneShot(10, VibrationEffect.DEFAULT_AMPLITUDE)
            HapticPattern.LIMIT -> VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE)
            HapticPattern.TRACK_CHANGE -> VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
            HapticPattern.NEUTRAL -> VibrationEffect.createOneShot(15, VibrationEffect.DEFAULT_AMPLITUDE)
            HapticPattern.LONG_PRESS -> VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE)
        }
        vibrator?.vibrate(effect)
    }
}
