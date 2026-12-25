package com.music.bitchord.ui.player

object NbTranslationHook {
    @Volatile var trackId: String? = null
    @Volatile var lines: List<*>? = null

    fun publish(id: String, value: List<*>?) {
        trackId = id
        lines = value
    }
}
