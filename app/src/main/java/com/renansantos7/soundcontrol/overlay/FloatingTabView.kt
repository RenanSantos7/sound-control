package com.renansantos7.soundcontrol.overlay

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import com.renansantos7.soundcontrol.R
import kotlin.math.abs

class FloatingTabView(context: Context) : FrameLayout(context) {
    var onTap: () -> Unit = {}
    var onDragBy: (dy: Int) -> Unit = {}

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var startY = 0f
    private var lastRawY = 0f
    private var dragging = false

    init {
        val strokeWidth = 4
        val shape = GradientDrawable().apply {
            setColor(Color.argb(0x80, 0x0, 0x0, 0x0))
            setStroke(strokeWidth, 0xFF6750A4.toInt())
            cornerRadii = floatArrayOf(48f, 48f, 0f, 0f, 0f, 0f, 48f, 48f)
        }
        background = LayerDrawable(arrayOf(shape)).apply {
            setLayerInset(0, 0, 0, -strokeWidth, 0)
        }
        val paddingLeftPx = (16 * resources.displayMetrics.density).toInt()
        setPadding(paddingLeftPx, 0, 0, 0)
        contentDescription = context.getString(R.string.action_expand)
        val icon = ImageView(context).apply {
            setImageResource(R.drawable.fa_chevron_left)
            imageTintList = ColorStateList.valueOf(Color.WHITE)
            scaleType = ImageView.ScaleType.CENTER
        }
        addView(icon, LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER))

        setOnClickListener { onTap() }
        setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startY = event.y
                    lastRawY = event.rawY
                    dragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (!dragging && abs(event.y - startY) > touchSlop) dragging = true
                    if (dragging) {
                        onDragBy((event.rawY - lastRawY).toInt())
                        lastRawY = event.rawY
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (dragging) dragging = false else view.performClick()
                    true
                }
                else -> true
            }
        }
    }

    fun animateIn(durationMs: Long = 150L) {
        val slideOffset = width.toFloat().coerceAtLeast(100f)
        translationX = slideOffset
        alpha = 0f
        animate()
            .translationX(0f)
            .alpha(1f)
            .setDuration(durationMs)
            .start()
    }

    fun animateOut(durationMs: Long = 150L, onEnd: () -> Unit) {
        val slideOffset = width.toFloat().coerceAtLeast(100f)
        animate()
            .translationX(slideOffset)
            .alpha(0f)
            .setDuration(durationMs)
            .withEndAction(onEnd)
            .start()
    }

    companion object {
        private const val WIDTH_DP = 48
        private const val HEIGHT_DP = 72

        fun heightPx(context: Context): Int = (HEIGHT_DP * context.resources.displayMetrics.density).toInt()

        fun layoutParams(context: Context): WindowManager.LayoutParams = WindowManager.LayoutParams(
            (WIDTH_DP * context.resources.displayMetrics.density).toInt(),
            heightPx(context),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.END
        }
    }
}
