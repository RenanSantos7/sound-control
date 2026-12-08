package com.renansantos7.soundcontrol.service

import android.content.ComponentName
import android.content.Context
import android.service.quicksettings.TileService
import com.renansantos7.soundcontrol.quicksettings.ControlTileService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ServiceStateHolder {
    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running.asStateFlow()
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun setRunning(value: Boolean) {
        if (_running.value == value) return
        _running.value = value
        requestRefresh()
    }

    fun requestRefresh() {
        appContext?.let { context ->
            TileService.requestListeningState(
                context,
                ComponentName(context, ControlTileService::class.java),
            )
        }
    }
}
