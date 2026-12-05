package com.renan.soundcontrol.overlay

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

class ExpandedOverlayView(context: Context) : View(context) {
    var onTouchConsumed: (x: Float, y: Float, action: Int) -> Unit = { _, _, _ -> }

    init {
        setBackgroundColor(Color.argb(0xB3, 0x59, 0x59, 0x59))
        setOnTouchListener { _, event ->
            onTouchConsumed(event.x, event.y, event.actionMasked)
            if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
            true
        }
    }

    companion object {
        fun layoutParams(): WindowManager.LayoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }
    }
}
