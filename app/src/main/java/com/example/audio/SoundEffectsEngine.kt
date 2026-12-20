package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Zero-latency synthesized sound effects using Android AudioTrack PCM buffers.
 * Uses a single sequential audio queue to prevent overlapping clicks or AudioTrack leaks.
 */
class SoundEffectsEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val soundQueue = Channel<ShortArray>(
        capacity = 6,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    @Volatile
    var isEnabled: Boolean = true

    init {
        scope.launch {
            for (samples in soundQueue) {
                if (isEnabled) {
                    playPcm(samples)
                }
            }
        }
    }

    private val appLaunchBuffer: ShortArray by lazy {
        concat(
            tone(freqHz = 523.25, durationMs = 75, volume = 0.22, harmonic = 0.16),  // C5
            tone(freqHz = 659.25, durationMs = 75, volume = 0.24, harmonic = 0.16),  // E5
            tone(freqHz = 783.99, durationMs = 85, volume = 0.26, harmonic = 0.18),  // G5
            tone(freqHz = 1046.50, durationMs = 190, volume = 0.28, harmonic = 0.14) // C6
        )
    }

    private val levelStartBuffer: ShortArray by lazy {
        concat(
            tone(freqHz = 392.00, durationMs = 65, volume = 0.24, harmonic = 0.18),  // G4
            tone(freqHz = 493.88, durationMs = 65, volume = 0.26, harmonic = 0.18),  // B4
            tone(freqHz = 587.33, durationMs = 70, volume = 0.28, harmonic = 0.18),  // D5
            tone(freqHz = 783.99, durationMs = 140, volume = 0.30, harmonic = 0.15)  // G5
        )
    }

    private val tapPopBuffer: ShortArray by lazy {
        tone(freqHz = 740.0, durationMs = 34, volume = 0.15, harmonic = 0.10)
    }

    private val hintSparkleBuffer: ShortArray by lazy {
        concat(
            tone(freqHz = 880.00, durationMs = 65, volume = 0.22, harmonic = 0.20),  // A5
            tone(freqHz = 1108.73, durationMs = 70, volume = 0.24, harmonic = 0.20), // C#6
            tone(freqHz = 1318.51, durationMs = 125, volume = 0.26, harmonic = 0.16) // E6
        )
    }

    private val correctBuffer: ShortArray by lazy {
        concat(
            tone(freqHz = 523.25, durationMs = 70, volume = 0.28, harmonic = 0.14),  // C5
            tone(freqHz = 659.25, durationMs = 80, volume = 0.30, harmonic = 0.14),  // E5
            tone(freqHz = 783.99, durationMs = 135, volume = 0.32, harmonic = 0.12)  // G5
        )
    }

    private val errorBuffer: ShortArray by lazy {
        concat(
            tone(freqHz = 261.63, durationMs = 85, volume = 0.22, harmonic = 0.20),
            tone(freqHz = 207.65, durationMs = 130, volume = 0.22, harmonic = 0.18)
        )
    }

    private val completeBuffer: ShortArray by lazy {
        concat(
            tone(freqHz = 523.25, durationMs = 80, volume = 0.26),   // C5
            tone(freqHz = 659.25, durationMs = 80, volume = 0.28),   // E5
            tone(freqHz = 783.99, durationMs = 85, volume = 0.30),   // G5
            tone(freqHz = 1046.50, durationMs = 95, volume = 0.32),  // C6
            tone(freqHz = 1318.51, durationMs = 210, volume = 0.34)  // E6
        )
    }

    private val callRingBuffer: ShortArray by lazy {
        concat(
            tone(freqHz = 587.33, durationMs = 110, volume = 0.20, harmonic = 0.22), // D5
            tone(freqHz = 783.99, durationMs = 110, volume = 0.22, harmonic = 0.22), // G5
            tone(freqHz = 987.77, durationMs = 220, volume = 0.24, harmonic = 0.18)  // B5
        )
    }

    fun playAppLaunchJingle() {
        if (!isEnabled) return
        soundQueue.trySend(appLaunchBuffer)
    }

    fun playLevelStartSound() {
        if (!isEnabled) return
        soundQueue.trySend(levelStartBuffer)
    }

    fun playTapPop() {
        if (!isEnabled) return
        soundQueue.trySend(tapPopBuffer)
    }

    fun playHintSparkle() {
        if (!isEnabled) return
        soundQueue.trySend(hintSparkleBuffer)
    }

    fun playCorrectChime() {
        if (!isEnabled) return
        soundQueue.trySend(correctBuffer)
    }

    fun playErrorBuzz() {
        if (!isEnabled) return
        soundQueue.trySend(errorBuffer)
    }

    fun playLessonComplete() {
        if (!isEnabled) return
        soundQueue.trySend(completeBuffer)
    }

    fun playCallRing() {
        if (!isEnabled) return
        soundQueue.trySend(callRingBuffer)
    }

    fun release() {
        soundQueue.close()
        scope.cancel()
    }

    private fun playPcm(samples: ShortArray) {
        var track: AudioTrack? = null
        try {
            val rawMinBytes = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val minBytes = if (rawMinBytes > 0) rawMinBytes else samples.size * 2
            val targetSampleCount = maxOf(samples.size, (minBytes + 1) / 2)
            val paddedSamples = if (targetSampleCount == samples.size) {
                samples
            } else {
                ShortArray(targetSampleCount).also { arr ->
                    samples.copyInto(arr)
                }
            }
            val bufferBytes = paddedSamples.size * 2
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(paddedSamples, 0, paddedSamples.size)
            track.play()
            val sleepMs = (samples.size * 1000L / SAMPLE_RATE) + 18L
            Thread.sleep(sleepMs)
        } catch (_: Throwable) {
            // Gracefully ignore in environments without audio hardware (e.g. unit tests)
        } finally {
            try {
                track?.stop()
            } catch (_: Throwable) {
            }
            try {
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun tone(
        freqHz: Double,
        durationMs: Int,
        volume: Double,
        harmonic: Double = 0.14
    ): ShortArray {
        val count = (SAMPLE_RATE * durationMs) / 1000
        val out = ShortArray(count)
        val attackSamples = (count * 0.06).toInt().coerceAtLeast(1)

        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val normPos = i.toDouble() / count.coerceAtLeast(1)
            val wave = sin(2.0 * PI * freqHz * t) + harmonic * sin(4.0 * PI * freqHz * t)
            val env = if (i < attackSamples) {
                i.toDouble() / attackSamples
            } else {
                exp(-3.2 * normPos)
            }
            val sample = (wave * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            out[i] = sample.toShort()
        }
        return out
    }

    private fun concat(vararg arrays: ShortArray): ShortArray {
        val total = arrays.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (arr in arrays) {
            arr.copyInto(result, offset)
            offset += arr.size
        }
        return result
    }

    private companion object {
        const val SAMPLE_RATE = 44100
    }
}
