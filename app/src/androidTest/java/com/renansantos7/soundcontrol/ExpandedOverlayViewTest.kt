package com.renansantos7.soundcontrol

import android.content.Context
import android.view.View
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.renansantos7.soundcontrol.overlay.ExpandedOverlayView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpandedOverlayViewTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun openAppButtonRequestsOpenAppWithoutForwardingTouches() {
        val forwardedTouches = mutableListOf<Int>()
        var openRequests = 0
        var collapseRequests = 0
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val view = ExpandedOverlayView(context).apply {
                onTouchConsumed = { _, _, action -> forwardedTouches.add(action) }
                onOpenAppRequested = { openRequests++ }
                onCollapseRequested = { collapseRequests++ }
            }
            findByDescription(view, context.getString(R.string.action_open_app)).performClick()
        }

        assertEquals(1, openRequests)
        assertEquals(0, collapseRequests)
        assertTrue(forwardedTouches.isEmpty())
    }

    @Test
    fun collapseHandleRequestsCollapseOnly() {
        var openRequests = 0
        var collapseRequests = 0
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val view = ExpandedOverlayView(context).apply {
                onOpenAppRequested = { openRequests++ }
                onCollapseRequested = { collapseRequests++ }
            }
            findByDescription(view, context.getString(R.string.action_collapse)).performClick()
        }

        assertEquals(1, collapseRequests)
        assertEquals(0, openRequests)
    }

    private fun findByDescription(root: View, description: String): View {
        val group = root as android.view.ViewGroup
        return (0 until group.childCount)
            .map { group.getChildAt(it) }
            .first { it.contentDescription == description }
    }
}
