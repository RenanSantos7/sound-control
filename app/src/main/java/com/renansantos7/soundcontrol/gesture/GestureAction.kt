package com.renansantos7.soundcontrol.gesture

sealed interface GestureAction {
    data object TogglePlayPause : GestureAction
    data object NextTrack : GestureAction
    data object PreviousTrack : GestureAction
    data object RequestServiceStop : GestureAction
    data class AdjustVolume(val steps: Int) : GestureAction
}
