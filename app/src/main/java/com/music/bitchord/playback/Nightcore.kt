package com.music.bitchord.playback

import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import java.util.Collections
import java.util.WeakHashMap
import kotlin.math.abs

object Nightcore {
    private val hooked = Collections.synchronizedSet(
        Collections.newSetFromMap(WeakHashMap<ExoPlayer, Boolean>())
    )

    fun attach(player: ExoPlayer) {
        if (!hooked.add(player)) return
        player.addListener(object : Player.Listener {
            override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
                if (abs(playbackParameters.pitch - playbackParameters.speed) > 0.001f) {
                    player.playbackParameters =
                        PlaybackParameters(playbackParameters.speed, playbackParameters.speed)
                }
            }
        })
        val p = player.playbackParameters
        if (abs(p.pitch - p.speed) > 0.001f) {
            player.playbackParameters = PlaybackParameters(p.speed, p.speed)
        }
    }
}
