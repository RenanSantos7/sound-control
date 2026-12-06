package com.renan.soundcontrol.overlay

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import com.renan.soundcontrol.R

class ExpandedOverlayView(context: Context) : FrameLayout(context) {
    var onTouchConsumed: (x: Float, y: Float, action: Int) -> Unit = { _, _, _ -> }
    var onCollapseRequested: () -> Unit = {}

    init {
        val blocker = View(context).apply {
            setBackgroundColor(Color.argb(0xB3, 0x59, 0x59, 0x59))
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
        val handle = View(context).apply {
            setBackgroundColor(Color.argb(0x66, 0xFF, 0xFF, 0xFF))
            contentDescription = context.getString(R.string.action_collapse)
            setOnClickListener { onCollapseRequested() }
            setOnTouchListener { view, event ->
                if (event.actionMasked == MotionEvent.ACTION_UP) view.performClick()
                true
            }
        }
        addView(handle, LayoutParams(handleSize, handleSize, Gravity.TOP or Gravity.END))
    }

    companion object {
        private const val HANDLE_DP = 48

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
