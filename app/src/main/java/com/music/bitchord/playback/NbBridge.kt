package com.music.bitchord.playback

object NbBridge {
    @Volatile private var id: String? = null
    @Volatile private var lines: List<*>? = null

    fun publish(videoId: String?, value: List<*>?) {
        id = videoId
        lines = value
    }

    fun clear() {
        id = null
        lines = null
    }

    fun linesFor(videoId: String): List<*>? = if (id == videoId) lines else null
}
