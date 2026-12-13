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
    var onOpenAppRequested: () -> Unit = {}
    val hud = GestureHudView(context)

    init {
        val density = resources.displayMetrics.density
        val blocker = View(context).apply {
            background = GradientDrawable().apply {
                setColor(Color.argb(0x80, 0x0, 0x0, 0x0))
                setStroke((BORDER_WIDTH_DP * density).toInt().coerceAtLeast(2), accentColor())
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

        val targetSize = (MIN_TOUCH_DP * density).toInt()
        val margin = (BUTTON_MARGIN_DP * density).toInt()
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
        addView(handle, LayoutParams(targetSize, targetSize, Gravity.TOP or Gravity.END))

        val openApp = ImageView(context).apply {
            setImageResource(R.drawable.fa_arrow_up_right_from_square)
            imageTintList = ColorStateList.valueOf(OPEN_APP_TINT)
            scaleType = ImageView.ScaleType.CENTER
            contentDescription = context.getString(R.string.action_open_app)
            setOnClickListener { onOpenAppRequested() }
            setOnTouchListener { view, event ->
                if (event.actionMasked == MotionEvent.ACTION_UP) view.performClick()
                true
            }
        }
        addView(
            openApp,
            LayoutParams(targetSize, targetSize, Gravity.TOP or Gravity.START).apply {
                leftMargin = margin
                topMargin = margin
            },
        )

        hud.attach(this)
    }

    /** Material You accent used by the expanded border (RF024). */
    private fun accentColor(): Int = context.getColor(android.R.color.system_accent1_500)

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
        private const val MIN_TOUCH_DP = 48f
        private const val BUTTON_MARGIN_DP = 8f
        private const val BORDER_WIDTH_DP = 2f
        private const val OPEN_APP_TINT = 0xE6FFFFFF.toInt()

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
