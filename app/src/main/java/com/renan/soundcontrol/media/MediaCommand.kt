package com.renan.soundcontrol.media

sealed interface MediaCommand {
    data object TogglePlayPause : MediaCommand
    data object Next : MediaCommand
    data object Previous : MediaCommand
    data object Pause : MediaCommand
}
