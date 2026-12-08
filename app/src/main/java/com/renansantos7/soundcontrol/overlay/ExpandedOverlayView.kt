package com.renansantos7.soundcontrol.overlay

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import com.renansantos7.soundcontrol.R
import com.renansantos7.soundcontrol.gesture.GestureSources

class ExpandedOverlayView(context: Context) : FrameLayout(context), GestureSources {
    var onTouchConsumed: (x: Float, y: Float, action: Int) -> Unit = { _, _, _ -> }
    var onCollapseRequested: () -> Unit = {}
    val hud = GestureHudView(context)

    init {
        val blocker = View(context).apply {
            background = GradientDrawable().apply {
                setColor(Color.argb(0x80, 0x0, 0x0, 0x0))
                setStroke(8, 0xFF6750A4.toInt())
            }
            setOnTouchListener { _, event ->
                onTouchConsumed(event.x, event.y, event.actionMasked)
                if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
                true
            }
        }
        addView(
            blocker,
            LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT),
        )

        val handleSize = (HANDLE_DP * resources.displayMetrics.density).toInt()
        val handle = ImageView(context).apply {
            setImageResource(R.drawable.fa_chevron_down)
            imageTintList = ColorStateList.valueOf(Color.WHITE)
            scaleType = ImageView.ScaleType.CENTER
            contentDescription = context.getString(R.string.action_collapse)
            setOnClickListener { onCollapseRequested() }
            setOnTouchListener { view, event ->
                if (event.actionMasked == MotionEvent.ACTION_UP) view.performClick()
                true
            }
        }
        addView(handle, LayoutParams(handleSize, handleSize, Gravity.TOP or Gravity.END))

        hud.attach(this)
    }

    fun animateIn(durationMs: Long = 150L) {
        alpha = 0f
        animate()
            .alpha(1f)
            .setDuration(durationMs)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    fun animateOut(durationMs: Long = 150L, onEnd: () -> Unit) {
        animate()
            .alpha(0f)
            .setDuration(durationMs)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction(onEnd)
            .start()
    }

    override val density: Float
        get() = resources.displayMetrics.density

    override fun viewWidthPx(): Int = width

    override fun systemGestureInsetsPx(): Pair<Int, Int> {
        val insets = rootWindowInsets?.systemGestureInsets
        return (insets?.left ?: 0) to (insets?.right ?: 0)
    }

    companion object {
        private const val HANDLE_DP = 64f

        fun layoutParams(): WindowManager.LayoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }
    }
}
