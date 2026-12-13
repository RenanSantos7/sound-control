package com.renansantos7.soundcontrol.overlay

import android.content.Context
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.view.WindowManager
import com.renansantos7.soundcontrol.feedback.HapticController
import com.renansantos7.soundcontrol.gesture.GestureConfig
import com.renansantos7.soundcontrol.gesture.GestureCoordinator
import com.renansantos7.soundcontrol.gesture.HandlerHoldScheduler
import com.renansantos7.soundcontrol.media.MediaController
import com.renansantos7.soundcontrol.media.VolumeController

class OverlayWindowController(
    private val context: Context,
    private val media: MediaController,
    private val volume: VolumeController,
    private val haptics: HapticController,
    private val onOpenAppRequested: () -> Unit = {},
    private val onStopConfirmed: () -> Unit = {},
) {
    private val windowManager: WindowManager = context.getSystemService(WindowManager::class.java)
    private var expandedView: ExpandedOverlayView? = null
    private var tabView: FloatingTabView? = null
    private var tabParams: WindowManager.LayoutParams? = null
    private var confirmDialog: StopConfirmationDialog? = null
    private val pendingToRemove = HashSet<View>()

    fun showExpanded() {
        hideTabImmediate()
        dismissConfirmation()
        if (expandedView != null) return
        val view = ExpandedOverlayView(context)
        val coordinator = GestureCoordinator(
            sources = view,
            config = GestureConfig(density = view.resources.displayMetrics.density),
            media = media,
            volume = volume,
            haptics = haptics,
            hud = view.hud,
            holds = HandlerHoldScheduler(),
            onStopRequested = { showStopConfirmation() },
        )
        view.onTouchConsumed = coordinator::onTouch
        view.onCollapseRequested = { collapse() }
        view.onOpenAppRequested = {
            collapse()
            onOpenAppRequested()
        }
        windowManager.addView(view, ExpandedOverlayView.layoutParams())
        expandedView = view
        view.animateIn(TRANSITION_DURATION_MS)
        Log.d(TAG, "overlay added")
    }

    fun collapse() {
        val viewToCollapse = expandedView ?: return
        dismissConfirmation()
        expandedView = null
        showTab()
        animateOutAndRemove(viewToCollapse)
        Log.d(TAG, "overlay collapsed, screen timeout restored")
    }

    fun hide() {
        hideImmediate()
        Log.d(TAG, "overlay removed")
    }

    private fun showStopConfirmation() {
        if (confirmDialog != null) return
        val dialog = StopConfirmationDialog(context).apply {
            onConfirm = {
                dismissConfirmation()
                onStopConfirmed()
            }
            onCancel = { dismissConfirmation() }
        }
        windowManager.addView(dialog, StopConfirmationDialog.layoutParams())
        confirmDialog = dialog
        dialog.animateIn(TRANSITION_DURATION_MS)
        Log.d(TAG, "stop confirmation shown")
    }

    private fun dismissConfirmation() {
        val dialog = confirmDialog ?: return
        confirmDialog = null
        dialog.animate().cancel()
        runCatching { windowManager.removeViewImmediate(dialog) }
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
        view.animateIn(TRANSITION_DURATION_MS)
    }

    private fun moveTabBy(dy: Int) {
        val params = tabParams ?: return
        val view = tabView ?: return
        val maxY = (context.resources.displayMetrics.heightPixels - FloatingTabView.heightPx(context))
            .coerceAtLeast(0)
        params.y = (params.y + dy).coerceIn(0, maxY)
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun reopen() {
        val tabToClose = tabView
        tabView = null
        tabParams = null
        if (tabToClose != null) {
            animateOutAndRemove(tabToClose)
        }
        val start = SystemClock.elapsedRealtime()
        showExpanded()
        Log.d(TAG, "overlay reopened in ${SystemClock.elapsedRealtime() - start} ms")
    }

    private fun animateOutAndRemove(view: View) {
        pendingToRemove.add(view)
        if (view is ExpandedOverlayView) {
            view.animateOut(TRANSITION_DURATION_MS) {
                if (pendingToRemove.remove(view)) {
                    runCatching { windowManager.removeViewImmediate(view) }
                }
            }
        } else if (view is FloatingTabView) {
            view.animateOut(TRANSITION_DURATION_MS) {
                if (pendingToRemove.remove(view)) {
                    runCatching { windowManager.removeViewImmediate(view) }
                }
            }
        }
    }

    private fun hideTabImmediate() {
        tabView?.let { view ->
            view.animate().cancel()
            pendingToRemove.remove(view)
            runCatching { windowManager.removeViewImmediate(view) }
            tabView = null
            tabParams = null
        }
    }

    private fun hideImmediate() {
        dismissConfirmation()
        expandedView?.let { view ->
            view.animate().cancel()
            pendingToRemove.remove(view)
            runCatching { windowManager.removeViewImmediate(view) }
            expandedView = null
        }
        hideTabImmediate()
        val pendingList = ArrayList(pendingToRemove)
        pendingToRemove.clear()
        for (v in pendingList) {
            v.animate().cancel()
            runCatching { windowManager.removeViewImmediate(v) }
        }
    }

    companion object {
        private const val TAG = "SoundControl"
        private const val TRANSITION_DURATION_MS = 150L
    }
}
