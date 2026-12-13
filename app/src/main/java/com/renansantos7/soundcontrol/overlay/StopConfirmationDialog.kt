package com.renansantos7.soundcontrol.overlay

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.renansantos7.soundcontrol.R

/**
 * Transient confirmation shown on top of the expanded overlay when a long press requests the
 * service shutdown (RF023). Confirming ends the service; cancelling leaves the overlay untouched.
 */
class StopConfirmationDialog(context: Context) : FrameLayout(context) {
    var onConfirm: () -> Unit = {}
    var onCancel: () -> Unit = {}

    private val density = resources.displayMetrics.density

    init {
        setBackgroundColor(SCRIM_COLOR)
        isClickable = true
        isFocusableInTouchMode = true
        setOnTouchListener { _, event ->
            if (event.actionMasked == MotionEvent.ACTION_UP) onCancel()
            true
        }
        setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                onCancel()
                true
            } else {
                false
            }
        }

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(20), dp(24), dp(12))
            background = GradientDrawable().apply {
                cornerRadius = dp(28).toFloat()
                setColor(CARD_COLOR)
                setStroke(dp(1).coerceAtLeast(1), accentColor())
            }
            isClickable = true
            addView(buildTitle())
            addView(buildMessage())
            addView(buildActions())
        }
        addView(
            card,
            LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER).apply {
                leftMargin = dp(24)
                rightMargin = dp(24)
            },
        )
    }

    fun animateIn(durationMs: Long = 150L) {
        alpha = 0f
        requestFocus()
        animate()
            .alpha(1f)
            .setDuration(durationMs)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()
    }

    private fun buildTitle() = TextView(context).apply {
        text = context.getString(R.string.stop_confirmation_title)
        setTextColor(Color.WHITE)
        textSize = 20f
    }

    private fun buildMessage() = TextView(context).apply {
        text = context.getString(R.string.stop_confirmation_message)
        setTextColor(SECONDARY_TEXT_COLOR)
        textSize = 14f
        setPadding(0, dp(12), 0, dp(20))
    }

    private fun buildActions() = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.END
        addView(actionButton(R.string.action_cancel, filled = false) { onCancel() })
        addView(actionButton(R.string.action_confirm_stop, filled = true) { onConfirm() })
    }

    private fun actionButton(labelRes: Int, filled: Boolean, action: () -> Unit) = Button(context).apply {
        text = context.getString(labelRes)
        isAllCaps = false
        if (filled) {
            backgroundTintList = ColorStateList.valueOf(accentColor())
            setTextColor(Color.BLACK)
        } else {
            backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
            setTextColor(Color.WHITE)
        }
        setOnClickListener { action() }
    }

    private fun accentColor(): Int = context.getColor(android.R.color.system_accent1_500)

    private fun dp(value: Int): Int = (value * density).toInt()

    companion object {
        private const val SCRIM_COLOR = 0x99000000.toInt()
        private const val CARD_COLOR = 0xFF1C1B1F.toInt()
        private const val SECONDARY_TEXT_COLOR = 0xFFCAC4D0.toInt()

        fun layoutParams(): WindowManager.LayoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }
    }
}
