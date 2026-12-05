package com.renan.soundcontrol.overlay

import android.content.Context
import android.util.Log
import android.view.WindowManager

class OverlayWindowController(private val context: Context) {
    private val windowManager: WindowManager = context.getSystemService(WindowManager::class.java)
    private var expandedView: ExpandedOverlayView? = null

    fun showExpanded() {
        if (expandedView != null) return
        val view = ExpandedOverlayView(context)
        view.onTouchConsumed = { x, y, action ->
            Log.d(TAG, "touch action=$action x=$x y=$y")
        }
        windowManager.addView(view, ExpandedOverlayView.layoutParams())
        expandedView = view
        Log.d(TAG, "overlay added")
    }

    fun hide() {
        expandedView?.let { view ->
            runCatching { windowManager.removeViewImmediate(view) }
            expandedView = null
            Log.d(TAG, "overlay removed")
        }
    }

    companion object {
        private const val TAG = "SoundControl"
    }
}
