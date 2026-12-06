package com.renan.soundcontrol.overlay

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import com.renan.soundcontrol.R
import com.renan.soundcontrol.feedback.GestureHud
import com.renan.soundcontrol.feedback.HudKind

class GestureHudView(context: Context) : TextView(context), GestureHud {
    private val handler = Handler(Looper.getMainLooper())
    private val hideRunnable = Runnable { visibility = View.GONE }

    init {
        textSize = 18f
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            setColor(Color.argb(0xCC, 0x00, 0x00, 0x00))
            cornerRadius = 24f
        }
        visibility = View.GONE
    }

    fun attach(parent: FrameLayout) {
        layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER,
        )
        parent.addView(this, layoutParams)
    }

    override fun show(kind: HudKind, level: Int, max: Int) {
        text = when (kind) {
            HudKind.PLAY -> context.getString(R.string.hud_play)
            HudKind.PAUSE -> context.getString(R.string.hud_pause)
            HudKind.NEXT -> context.getString(R.string.hud_next)
            HudKind.PREVIOUS -> context.getString(R.string.hud_previous)
            HudKind.VOLUME -> context.getString(
                R.string.hud_volume,
                if (max == 0) 0 else level * 100 / max,
            )
            HudKind.UNAVAILABLE -> context.getString(R.string.hud_unavailable)
        }
        visibility = View.VISIBLE
        handler.removeCallbacks(hideRunnable)
        handler.postDelayed(hideRunnable, HUD_DELAY_MS)
    }

    companion object {
        private const val HUD_DELAY_MS = 1_000L
    }
}
