package com.renansantos7.soundcontrol

import android.content.Context
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.renansantos7.soundcontrol.feedback.HapticController
import com.renansantos7.soundcontrol.feedback.HapticPattern
import com.renansantos7.soundcontrol.media.MediaCommand
import com.renansantos7.soundcontrol.media.MediaController
import com.renansantos7.soundcontrol.media.MediaFeedback
import com.renansantos7.soundcontrol.media.VolumeAdjustment
import com.renansantos7.soundcontrol.media.VolumeController
import com.renansantos7.soundcontrol.overlay.OverlayWindowController
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OverlayWindowTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun expandedCollapseAndHideAreIdempotent() {
        assumeTrue("SYSTEM_ALERT_WINDOW is required", Settings.canDrawOverlays(context))
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val controller = OverlayWindowController(
                context = context,
                media = NoopMediaController(),
                volume = NoopVolumeController(),
                haptics = NoopHapticController(),
            )

            try {
                controller.showExpanded()
                controller.showExpanded()
                controller.collapse()
                controller.collapse()
            } finally {
                controller.hide()
            }
        }
    }

    private class NoopMediaController : MediaController {
        override fun execute(command: MediaCommand): MediaFeedback = MediaFeedback.Unavailable
    }

    private class NoopVolumeController : VolumeController {
        override fun adjust(steps: Int): VolumeAdjustment =
            VolumeAdjustment(appliedSteps = 0, level = currentLevel(), atMin = false, atMax = false)

        override fun currentLevel(): Int = 0
        override fun maxLevel(): Int = 15
    }

    private class NoopHapticController : HapticController {
        override fun emit(pattern: HapticPattern) = Unit
    }
}
