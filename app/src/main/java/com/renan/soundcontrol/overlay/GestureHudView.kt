package com.renan.soundcontrol.overlay

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import android.widget.FrameLayout
import android.widget.ImageView
import com.renan.soundcontrol.R
import com.renan.soundcontrol.feedback.DEFAULT_HUD_DELAY_MS
import com.renan.soundcontrol.feedback.GestureHud
import com.renan.soundcontrol.feedback.HudKind

class GestureHudView(context: Context) : ImageView(context), GestureHud {
    private val handler = Handler(Looper.getMainLooper())
    private var hold = false
    private var hideDelayMs = DEFAULT_HUD_DELAY_MS

    private val enterAnimation = AnimationSet(true).apply {
        interpolator = AccelerateDecelerateInterpolator()
        addAnimation(
            AlphaAnimation(0f, 1f).apply { duration = ENTER_DURATION_MS },
        )
        addAnimation(
            ScaleAnimation(
                0.8f, 1f, 0.8f, 1f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f,
            ).apply { duration = ENTER_DURATION_MS },
        )
    }

    private val exitAnimation = AlphaAnimation(1f, 0f).apply {
        duration = EXIT_DURATION_MS
        interpolator = AccelerateDecelerateInterpolator()
        setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) = Unit
            override fun onAnimationEnd(animation: Animation?) {
                visibility = View.GONE
            }
            override fun onAnimationRepeat(animation: Animation?) = Unit
        })
    }

    private val hideRunnable = Runnable {
        clearAnimation()
        startAnimation(exitAnimation)
    }

    init {
        scaleType = ScaleType.CENTER_INSIDE
        background = GradientDrawable().apply {
            setColor(Color.argb(0xCC, 0x00, 0x00, 0x00))
            cornerRadius = 24f
        }
        setPadding(HUD_PADDING, HUD_PADDING, HUD_PADDING, HUD_PADDING)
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

    override fun show(kind: HudKind, level: Int, max: Int, hold: Boolean, hideDelayMs: Long) {
        setImageResource(iconFor(kind))
        contentDescription = context.getString(descriptionFor(kind))
        this.hold = hold
        this.hideDelayMs = hideDelayMs
        handler.removeCallbacks(hideRunnable)
        clearAnimation()
        visibility = View.VISIBLE
        startAnimation(enterAnimation)
        if (!hold) scheduleHide()
    }

    override fun setHold(hold: Boolean) {
        this.hold = hold
        handler.removeCallbacks(hideRunnable)
        if (!hold && visibility == View.VISIBLE) scheduleHide()
    }

    private fun scheduleHide() {
        handler.postDelayed(hideRunnable, hideDelayMs)
    }

    private fun iconFor(kind: HudKind): Int = when (kind) {
        HudKind.PLAY -> R.drawable.fa_play
        HudKind.PAUSE -> R.drawable.fa_pause
        HudKind.NEXT -> R.drawable.fa_forward_step
        HudKind.PREVIOUS -> R.drawable.fa_backward_step
        HudKind.VOLUME -> R.drawable.fa_volume_high
        HudKind.UNAVAILABLE -> R.drawable.fa_circle_xmark
    }

    private fun descriptionFor(kind: HudKind): Int = when (kind) {
        HudKind.PLAY -> R.string.hud_play
        HudKind.PAUSE -> R.string.hud_pause
        HudKind.NEXT -> R.string.hud_next
        HudKind.PREVIOUS -> R.string.hud_previous
        HudKind.VOLUME -> R.string.hud_volume
        HudKind.UNAVAILABLE -> R.string.hud_unavailable
    }

    companion object {
        private const val ENTER_DURATION_MS = 300L
        private const val EXIT_DURATION_MS = 150L
        private const val HUD_PADDING = 24
    }
}
