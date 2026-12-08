package com.renansantos7.soundcontrol.media

import android.content.Context
import android.media.AudioManager

class AudioVolumeController(context: Context) : VolumeController {
    private val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    override fun currentLevel(): Int = audio.getStreamVolume(AudioManager.STREAM_MUSIC)

    override fun maxLevel(): Int = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

    override fun adjust(steps: Int): VolumeAdjustment {
        val result = VolumeStepCalculator.adjust(currentLevel(), steps, MIN_LEVEL, maxLevel())
        if (result.appliedSteps != 0) {
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, result.level, 0)
        }
        return result
    }

    companion object {
        private const val MIN_LEVEL = 0
    }
}
