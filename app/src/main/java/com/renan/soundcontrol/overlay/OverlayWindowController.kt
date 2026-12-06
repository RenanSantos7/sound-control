package com.renan.soundcontrol.overlay

import android.content.Context
import android.os.SystemClock
import android.util.Log
import android.view.WindowManager

class OverlayWindowController(private val context: Context) {
    private val windowManager: WindowManager = context.getSystemService(WindowManager::class.java)
    private var expandedView: ExpandedOverlayView? = null
    private var tabView: FloatingTabView? = null
    private var tabParams: WindowManager.LayoutParams? = null

    fun showExpanded() {
        hideTab()
        if (expandedView != null) return
        val view = ExpandedOverlayView(context)
        view.onTouchConsumed = { x, y, action ->
            Log.d(TAG, "touch action=$action x=$x y=$y")
        }
        view.onCollapseRequested = { collapse() }
        windowManager.addView(view, ExpandedOverlayView.layoutParams())
        expandedView = view
        Log.d(TAG, "overlay added")
    }

    fun collapse() {
        val view = expandedView ?: return
        runCatching { windowManager.removeViewImmediate(view) }
        expandedView = null
        showTab()
        Log.d(TAG, "overlay collapsed, screen timeout restored")
    }

    fun hide() {
        hideTab()
        expandedView?.let { view ->
            runCatching { windowManager.removeViewImmediate(view) }
            expandedView = null
        }
        Log.d(TAG, "overlay removed")
    }

    private fun showTab() {
        if (tabView != null) return
        val view = FloatingTabView(context)
        val params = FloatingTabView.layoutParams(context)
        params.y = context.resources.displayMetrics.heightPixels / 3
        view.onTap = { reopen() }
        view.onDragBy = { dy -> moveTabBy(dy) }
        windowManager.addView(view, params)
        tabView = view
        tabParams = params
    }

    private fun moveTabBy(dy: Int) {
        val params = tabParams ?: return
        val view = tabView ?: return
        val maxY = (context.resources.displayMetrics.heightPixels - FloatingTabView.heightPx(context))
            .coerceAtLeast(0)
        params.y = (params.y + dy).coerceIn(0, maxY)
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun hideTab() {
        tabView?.let { view ->
            runCatching { windowManager.removeViewImmediate(view) }
            tabView = null
            tabParams = null
        }
    }

    private fun reopen() {
        hideTab()
        val start = SystemClock.elapsedRealtime()
        showExpanded()
        Log.d(TAG, "overlay reopened in ${SystemClock.elapsedRealtime() - start} ms")
    }

    companion object {
        private const val TAG = "SoundControl"
    }
}
