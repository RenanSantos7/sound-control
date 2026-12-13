package com.renansantos7.soundcontrol.gesture

import android.os.Handler
import android.os.Looper

/** Schedules the long press threshold without leaking a clock into the gesture interpreter. */
interface HoldScheduler {
    fun schedule(delayMs: Long, action: () -> Unit)
    fun cancel()

    object NoOp : HoldScheduler {
        override fun schedule(delayMs: Long, action: () -> Unit) = Unit
        override fun cancel() = Unit
    }
}

class HandlerHoldScheduler(
    private val handler: Handler = Handler(Looper.getMainLooper()),
) : HoldScheduler {
    private var pending: Runnable? = null

    override fun schedule(delayMs: Long, action: () -> Unit) {
        cancel()
        val runnable = Runnable {
            pending = null
            action()
        }
        pending = runnable
        handler.postDelayed(runnable, delayMs)
    }

    override fun cancel() {
        pending?.let(handler::removeCallbacks)
        pending = null
    }
}
