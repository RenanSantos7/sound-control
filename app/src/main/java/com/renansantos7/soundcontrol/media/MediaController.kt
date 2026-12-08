package com.renansantos7.soundcontrol.media

interface MediaController {
    fun execute(command: MediaCommand): MediaFeedback
}
