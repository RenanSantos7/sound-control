package com.renan.soundcontrol.media

interface MediaController {
    fun execute(command: MediaCommand): MediaFeedback
}
