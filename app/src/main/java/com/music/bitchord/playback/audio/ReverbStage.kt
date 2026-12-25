package com.music.bitchord.playback.audio

import com.music.bitchord.data.settings.AppSettings
import kotlin.math.PI
import kotlin.math.exp

private const val DAMP = 0.2f
private const val SPREAD = 23
private const val CUT_HZ = 250.0
private val COMBS = intArrayOf(1116, 1188, 1277, 1356, 1422, 1491, 1557, 1617)
private val ALLPASS = intArrayOf(556, 441, 341, 225)

private class Comb(size: Int) {
    private val buf = FloatArray(size)
    private var idx = 0
    private var store = 0f

    fun process(input: Float, feedback: Float): Float {
        val out = buf[idx]
        store = out * (1f - DAMP) + store * DAMP
        buf[idx] = input + store * feedback
        idx++
        if (idx >= buf.size) idx = 0
        return out
    }

    fun clear() {
        buf.fill(0f)
        idx = 0
        store = 0f
    }
}

private class Allpass(size: Int) {
    private val buf = FloatArray(size)
    private var idx = 0

    fun process(input: Float): Float {
        val b = buf[idx]
        val out = b - input
        buf[idx] = input + b * 0.5f
        idx++
        if (idx >= buf.size) idx = 0
        return out
    }

    fun clear() {
        buf.fill(0f)
        idx = 0
    }
}

class ReverbStage : FloatAudioProcessor {
    private var combsL = emptyArray<Comb>()
    private var combsR = emptyArray<Comb>()
    private var apL = emptyArray<Allpass>()
    private var apR = emptyArray<Allpass>()
    private var active = false
    private var hpCoef = 0f
    private var lp1 = 0f
    private var lp2 = 0f

    override fun configure(sampleRate: Int, channelCount: Int) {
        val k = sampleRate / 44100.0
        fun size(t: Int, extra: Int) = ((t + extra) * k).toInt().coerceAtLeast(1)
        combsL = Array(COMBS.size) { Comb(size(COMBS[it], 0)) }
        combsR = Array(COMBS.size) { Comb(size(COMBS[it], SPREAD)) }
        apL = Array(ALLPASS.size) { Allpass(size(ALLPASS[it], 0)) }
        apR = Array(ALLPASS.size) { Allpass(size(ALLPASS[it], SPREAD)) }
        hpCoef = (1.0 - exp(-2.0 * PI * CUT_HZ / sampleRate)).toFloat()
        lp1 = 0f
        lp2 = 0f
        active = false
    }

    override fun process(block: AudioBlock) {
        val mix = if (AppSettings.reverbOn.value) AppSettings.reverbMix.value / 100f else 0f
        if (mix < 0.005f || combsL.isEmpty()) {
            if (active) {
                clearAll()
                active = false
            }
            return
        }
        active = true
        val noBass = AppSettings.reverbNoBass.value
        val feedback = 0.7f + 0.28f * (AppSettings.reverbRoom.value / 100f)
        val dry = 1f - 0.4f * mix
        val wet = mix * 1.1f
        val ch = block.channelCount
        val d = block.samples
        val total = block.sampleCount
        var i = 0
        while (i < total) {
            val l = d[i]
            val r = if (ch > 1) d[i + 1] else l
            var inp = (l + r) * 0.015f
            if (noBass) {
                lp1 += hpCoef * (inp - lp1)
                val h1 = inp - lp1
                lp2 += hpCoef * (h1 - lp2)
                inp = h1 - lp2
            }
            var oL = 0f
            var oR = 0f
            for (k in combsL.indices) {
                oL += combsL[k].process(inp, feedback)
                oR += combsR[k].process(inp, feedback)
            }
            for (k in apL.indices) {
                oL = apL[k].process(oL)
                oR = apR[k].process(oR)
            }
            d[i] = l * dry + oL * wet
            if (ch > 1) d[i + 1] = r * dry + oR * wet
            i += ch
        }
    }

    private fun clearAll() {
        combsL.forEach { it.clear() }
        combsR.forEach { it.clear() }
        apL.forEach { it.clear() }
        apR.forEach { it.clear() }
        lp1 = 0f
        lp2 = 0f
    }

    override fun flush() {
        clearAll()
    }

    override fun reset() {
        clearAll()
        active = false
    }
}