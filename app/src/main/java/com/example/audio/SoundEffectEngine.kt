package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundCue {
    TAP,
    SUCCESS,
    STAR_EARNED,
    GENTLE_NUDGE,
    TRACE_COMPLETE,
    CELEBRATE
}

/**
 * Generates warm, zero-latency offline xylophone/marimba sound effects via PCM AudioTrack.
 * Never depends on network or external audio files.
 */
class SoundEffectEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    private val cachedSamples = mutableMapOf<SoundCue, ShortArray>()

    @Volatile
    var enabled: Boolean = true

    init {
        scope.launch {
            cachedSamples[SoundCue.TAP] = buildChord(listOf(659.25), 0.08)
            cachedSamples[SoundCue.GENTLE_NUDGE] = buildSequence(listOf(330.0 to 0.09, 261.63 to 0.12))
            cachedSamples[SoundCue.SUCCESS] = buildSequence(listOf(523.25 to 0.09, 659.25 to 0.09, 783.99 to 0.16))
            cachedSamples[SoundCue.STAR_EARNED] = buildSequence(listOf(587.33 to 0.08, 783.99 to 0.08, 987.77 to 0.18))
            cachedSamples[SoundCue.TRACE_COMPLETE] = buildSequence(listOf(523.25 to 0.07, 659.25 to 0.07, 783.99 to 0.07, 1046.50 to 0.22))
            cachedSamples[SoundCue.CELEBRATE] = buildSequence(listOf(523.25 to 0.08, 659.25 to 0.08, 783.99 to 0.08, 1046.50 to 0.12, 1318.51 to 0.24))
        }
    }

    fun play(cue: SoundCue) {
        if (!enabled) return
        val pcm = cachedSamples[cue] ?: return
        scope.launch {
            try {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L) / sampleRate + 60L
                kotlinx.coroutines.delay(durationMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Safe fallback in headless JVM / Robolectric environments
            }
        }
    }

    private fun buildChord(freqs: List<Double>, durationSec: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val envelope = exp(-t * 18.0) * (1.0 - exp(-t * 220.0))
            var v = 0.0
            for (f in freqs) {
                v += sin(2.0 * PI * f * t)
            }
            v = (v / freqs.size.coerceAtLeast(1)) * envelope * 0.45
            out[i] = (v * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun buildSequence(notes: List<Pair<Double, Double>>): ShortArray {
        val arrays = notes.map { (freq, dur) -> buildChord(listOf(freq, freq * 2.0), dur) }
        val total = arrays.sumOf { it.size }
        val out = ShortArray(total)
        var offset = 0
        for (arr in arrays) {
            arr.copyInto(out, offset)
            offset += arr.size
        }
        return out
    }
}
