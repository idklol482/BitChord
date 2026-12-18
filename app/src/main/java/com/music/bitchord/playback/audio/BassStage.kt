package com.music.bitchord.playback.audio

import com.music.bitchord.data.settings.AppSettings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class BassStage : FloatAudioProcessor {
    private var sampleRate = 0
    private var state = DoubleArray(16)
    private var lastLevel = -1f
    private var wasActive = false
    private val shelf = DoubleArray(5)
    private val peak = DoubleArray(5)

    override fun configure(sampleRate: Int, channelCount: Int) {
        this.sampleRate = sampleRate
        state = DoubleArray(channelCount * 8)
        lastLevel = -1f
        wasActive = false
    }

    override fun process(block: AudioBlock) {
        val level = if (AppSettings.bassOn.value) AppSettings.bassLevel.value else 0f
        if (level < 0.5f || sampleRate == 0) {
            if (wasActive) {
                state.fill(0.0)
                wasActive = false
            }
            return
        }
        wasActive = true
        val channels = block.channelCount
        if (state.size < channels * 8) state = DoubleArray(channels * 8)
        if (level != lastLevel) {
            lastLevel = level
            val db = level / 100.0 * 36.0
            lowShelf(db, shelf)
            peaking(db * 0.45, peak)
        }
        val data = block.samples
        val total = block.sampleCount
        var i = 0
        while (i < total) {
            for (c in 0 until channels) {
                data[i + c] = filter(c, data[i + c].toDouble()).toFloat()
            }
            i += channels
        }
    }

    override fun flush() {
        state.fill(0.0)
        lastLevel = -1f
    }

    override fun reset() {
        state.fill(0.0)
        lastLevel = -1f
        wasActive = false
    }

    private fun filter(ch: Int, x: Double): Double {
        val s = ch * 8
        val z = state
        val y1 = shelf[0] * x + shelf[1] * z[s] + shelf[2] * z[s + 1] -
            shelf[3] * z[s + 2] - shelf[4] * z[s + 3]
        z[s + 1] = z[s]
        z[s] = x
        z[s + 3] = z[s + 2]
        z[s + 2] = y1
        val y2 = peak[0] * y1 + peak[1] * z[s + 4] + peak[2] * z[s + 5] -
            peak[3] * z[s + 6] - peak[4] * z[s + 7]
        z[s + 5] = z[s + 4]
        z[s + 4] = y1
        z[s + 7] = z[s + 6]
        z[s + 6] = y2
        return y2.coerceIn(-1.0, 1.0)
    }

    private fun lowShelf(db: Double, c: DoubleArray) {
        val a = 10.0.pow(db / 40.0)
        val w = 2.0 * PI * 110.0 / sampleRate
        val cs = cos(w)
        val al = sin(w) / 2.0 * sqrt(2.0)
        val t = 2.0 * sqrt(a) * al
        val b0 = a * ((a + 1.0) - (a - 1.0) * cs + t)
        val b1 = 2.0 * a * ((a - 1.0) - (a + 1.0) * cs)
        val b2 = a * ((a + 1.0) - (a - 1.0) * cs - t)
        val a0 = (a + 1.0) + (a - 1.0) * cs + t
        val a1 = -2.0 * ((a - 1.0) + (a + 1.0) * cs)
        val a2 = (a + 1.0) + (a - 1.0) * cs - t
        c[0] = b0 / a0
        c[1] = b1 / a0
        c[2] = b2 / a0
        c[3] = a1 / a0
        c[4] = a2 / a0
    }

    private fun peaking(db: Double, c: DoubleArray) {
        val a = 10.0.pow(db / 40.0)
        val w = 2.0 * PI * 55.0 / sampleRate
        val cs = cos(w)
        val al = sin(w) / (2.0 * 0.9)
        val b0 = 1.0 + al * a
        val b1 = -2.0 * cs
        val b2 = 1.0 - al * a
        val a0 = 1.0 + al / a
        val a1 = -2.0 * cs
        val a2 = 1.0 - al / a
        c[0] = b0 / a0
        c[1] = b1 / a0
        c[2] = b2 / a0
        c[3] = a1 / a0
        c[4] = a2 / a0
    }
}
