package com.example.ai

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import kotlin.math.sqrt

enum class HoppyVoicePersona(
    val voiceName: String,
    val labelTr: String,
    val labelEn: String
) {
    AOEDE("Aoede", "Aoede • Sıcak", "Aoede • Warm"),
    CHARON("Charon", "Charon • Derin", "Charon • Deep"),
    KORE("Kore", "Kore • Net", "Kore • Crisp"),
    PUCK("Puck", "Puck • Enerjik", "Puck • Upbeat");

    companion object {
        fun fromName(name: String): HoppyVoicePersona =
            entries.firstOrNull { it.voiceName.equals(name, ignoreCase = true) } ?: AOEDE
    }
}

data class SynthesizedAudio(
    val bytes: ByteArray,
    val mimeType: String,
    val isPcm: Boolean,
    val sampleRateHz: Int,
    val channelCount: Int = 1
)

/**
 * Pure-Kotlin audio container & MIME parser for Gemini TTS responses.
 * Safely separates raw PCM streams, RIFF/WAV headers, and encoded formats (MP3/OGG/AAC)
 * so playback never emits header static or crashes on unexpected payloads.
 */
object GeminiAudioParser {
    private const val DEFAULT_SAMPLE_RATE = 24_000
    private val RATE_REGEX = Regex("rate\\s*=\\s*(\\d+)", RegexOption.IGNORE_CASE)

    fun parse(rawBytes: ByteArray, rawMimeType: String): SynthesizedAudio? {
        if (rawBytes.isEmpty()) return null
        val mime = rawMimeType.lowercase().trim()

        if (isWavContainer(rawBytes)) {
            return parseWav(rawBytes, mime)
        }

        val isCompressed = mime.contains("mpeg") ||
            mime.contains("mp3") ||
            mime.contains("ogg") ||
            mime.contains("opus") ||
            mime.contains("aac") ||
            mime.contains("mp4") ||
            mime.contains("m4a") ||
            mime.contains("webm") ||
            mime.contains("flac")

        if (isCompressed) {
            return SynthesizedAudio(
                bytes = rawBytes,
                mimeType = mime,
                isPcm = false,
                sampleRateHz = extractSampleRate(mime)
            )
        }

        val sampleRate = extractSampleRate(mime)
        return SynthesizedAudio(
            bytes = rawBytes,
            mimeType = mime.ifBlank { "audio/L16;codec=pcm;rate=$sampleRate" },
            isPcm = true,
            sampleRateHz = sampleRate,
            channelCount = 1
        )
    }

    fun extractSampleRate(mimeType: String): Int {
        val match = RATE_REGEX.find(mimeType)?.groupValues?.getOrNull(1)?.toIntOrNull()
        return match?.takeIf { it in 8_000..96_000 } ?: DEFAULT_SAMPLE_RATE
    }

    fun isWavContainer(bytes: ByteArray): Boolean {
        if (bytes.size < 44) return false
        return bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() &&
            bytes[9] == 'A'.code.toByte() &&
            bytes[10] == 'V'.code.toByte() &&
            bytes[11] == 'E'.code.toByte()
    }

    private fun parseWav(bytes: ByteArray, mime: String): SynthesizedAudio {
        var sampleRate = DEFAULT_SAMPLE_RATE
        var channels = 1
        var dataStart = 44
        var dataSize = bytes.size - 44

        var offset = 12
        while (offset + 8 <= bytes.size) {
            val chunkId = String(bytes, offset, 4, Charsets.US_ASCII)
            val chunkSize = readLeInt(bytes, offset + 4)
            if (chunkSize < 0) break
            val payloadStart = offset + 8
            if (chunkId == "fmt " && chunkSize >= 16 && payloadStart + 16 <= bytes.size) {
                channels = readLeShort(bytes, payloadStart + 2).coerceIn(1, 2)
                sampleRate = readLeInt(bytes, payloadStart + 4).takeIf { it in 8_000..96_000 }
                    ?: DEFAULT_SAMPLE_RATE
            } else if (chunkId == "data" && payloadStart <= bytes.size) {
                dataStart = payloadStart
                dataSize = chunkSize.coerceAtMost(bytes.size - payloadStart).coerceAtLeast(0)
                break
            }
            val next = payloadStart.toLong() + chunkSize.toLong() + (chunkSize and 1)
            if (next <= offset || next > bytes.size) break
            offset = next.toInt()
        }

        if (dataSize <= 0 || dataStart >= bytes.size) {
            return SynthesizedAudio(bytes, mime.ifBlank { "audio/wav" }, isPcm = false, sampleRateHz = sampleRate)
        }
        val pcm = bytes.copyOfRange(dataStart, (dataStart + dataSize).coerceAtMost(bytes.size))
        return SynthesizedAudio(
            bytes = pcm,
            mimeType = "audio/L16;codec=pcm;rate=$sampleRate",
            isPcm = true,
            sampleRateHz = sampleRate,
            channelCount = channels
        )
    }

    private fun readLeShort(bytes: ByteArray, offset: Int): Int {
        return (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8)
    }

    private fun readLeInt(bytes: ByteArray, offset: Int): Int {
        return (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 3].toInt() and 0xFF) shl 24)
    }
}

/**
 * Real human-sounding voice synthesis powered by Firebase AI Logic (`gemini-3.1-flash-tts-preview`).
 * Uses App Check attestation with no client API keys, LRU caching for instant repeats,
 * and clean chunked PCM playback with immediate cancellation.
 */
class GeminiVoiceSynthesizer(private val appContext: Context) {

    private val ttsModelsLock = Any()
    private val ttsModels = mutableMapOf<String, GenerativeModel>()

    @OptIn(PublicPreviewAPI::class)
    private fun modelForVoice(voiceName: String): GenerativeModel {
        val safeVoice = HoppyVoicePersona.fromName(voiceName).voiceName
        synchronized(ttsModelsLock) {
            return ttsModels.getOrPut(safeVoice) {
                Firebase.ai.generativeModel(
                    modelName = MODEL_TTS_PRIMARY,
                    generationConfig = generationConfig {
                        responseModalities = listOf(ResponseModality.AUDIO)
                        speechConfig = SpeechConfig(
                            voice = Voice(safeVoice)
                        )
                    }
                )
            }
        }
    }

    private val cacheLock = Any()
    private val audioCache = object : LinkedHashMap<String, SynthesizedAudio>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, SynthesizedAudio>?): Boolean {
            return totalCachedBytes > MAX_CACHE_BYTES
        }
    }
    private var totalCachedBytes: Long = 0L

    @Volatile
    private var activeTrack: AudioTrack? = null

    @Volatile
    private var activeMediaPlayer: MediaPlayer? = null

    @Volatile
    private var tempAudioFile: File? = null

    suspend fun synthesize(
        text: String,
        languageCode: String,
        slow: Boolean,
        voiceName: String = DEFAULT_HUMAN_VOICE
    ): SynthesizedAudio? {
        val cleaned = text.trim().take(MAX_TTS_CHARS)
        if (cleaned.isEmpty()) return null

        val resolvedVoice = HoppyVoicePersona.fromName(voiceName).voiceName
        val cacheKey = "$resolvedVoice|${languageCode.lowercase()}|$slow|$cleaned"
        synchronized(cacheLock) {
            audioCache[cacheKey]?.let { return it }
        }

        val prompt = buildSpeechPrompt(cleaned, languageCode, slow)
        return try {
            val response = withTimeout(TTS_TIMEOUT_MS) {
                modelForVoice(resolvedVoice).generateContent(prompt)
            }
            val audioPart = response.inlineDataParts.firstOrNull { part ->
                part.inlineData.isNotEmpty() &&
                    (part.mimeType.isBlank() || part.mimeType.startsWith("audio/", ignoreCase = true))
            } ?: response.inlineDataParts.firstOrNull { it.inlineData.isNotEmpty() }

            if (audioPart == null) {
                Log.w(TAG, "Gemini TTS returned no inline audio parts")
                return null
            }

            val parsed = GeminiAudioParser.parse(audioPart.inlineData, audioPart.mimeType)
            if (parsed != null) {
                synchronized(cacheLock) {
                    val prev = audioCache.put(cacheKey, parsed)
                    if (prev != null) totalCachedBytes -= prev.bytes.size
                    totalCachedBytes += parsed.bytes.size
                    while (totalCachedBytes > MAX_CACHE_BYTES && audioCache.size > 1) {
                        val iter = audioCache.entries.iterator()
                        if (iter.hasNext()) {
                            val removed = iter.next()
                            totalCachedBytes -= removed.value.bytes.size
                            iter.remove()
                        } else {
                            break
                        }
                    }
                }
            }
            parsed
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Gemini TTS timed out after ${TTS_TIMEOUT_MS}ms", e)
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Gemini TTS failed; falling back to local neural TTS", e)
            null
        }
    }

    suspend fun play(
        audio: SynthesizedAudio,
        speedRate: Float,
        shouldContinue: () -> Boolean,
        onAmplitude: (Float) -> Unit = {}
    ): Boolean = withContext(Dispatchers.IO) {
        stopPlayback()
        if (!shouldContinue()) return@withContext false

        try {
            if (audio.isPcm) {
                playPcm(audio, speedRate, shouldContinue, onAmplitude)
            } else {
                playEncoded(audio, speedRate, shouldContinue)
            }
        } finally {
            onAmplitude(0f)
        }
    }

    private fun computePcm16Amplitude(data: ByteArray, offset: Int, length: Int): Float {
        if (length < 2) return 0f
        var sumSq = 0.0
        var count = 0
        var i = offset
        val end = (offset + length - 1).coerceAtMost(data.size - 1)
        while (i < end) {
            val lo = data[i].toInt() and 0xFF
            val hi = data[i + 1].toInt()
            val sample = (hi shl 8) or lo
            val normalized = sample.toDouble() / 32768.0
            sumSq += normalized * normalized
            count++
            i += 2
        }
        if (count == 0) return 0f
        val rms = sqrt(sumSq / count).toFloat()
        // Perceptual speech boost so normal conversational volume drives lip-sync cleanly (0..1)
        return (rms * 4.2f).coerceIn(0f, 1f)
    }

    private suspend fun playPcm(
        audio: SynthesizedAudio,
        speedRate: Float,
        shouldContinue: () -> Boolean,
        onAmplitude: (Float) -> Unit
    ): Boolean {
        val channelConfig = if (audio.channelCount >= 2) {
            AudioFormat.CHANNEL_OUT_STEREO
        } else {
            AudioFormat.CHANNEL_OUT_MONO
        }
        val minBuf = AudioTrack.getMinBufferSize(
            audio.sampleRateHz,
            channelConfig,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(audio.sampleRateHz)
                        .setChannelMask(channelConfig)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: return false

        activeTrack = track
        return try {
            val safeSpeed = speedRate.coerceIn(0.65f, 1.55f)
            if (safeSpeed != 1.0f) {
                runCatching {
                    val params = PlaybackParams().setSpeed(safeSpeed)
                    track.playbackParams = params
                }
            }
            track.play()

            val data = audio.bytes
            val chunkSize = 2048
            var offset = 0
            while (offset < data.size && shouldContinue()) {
                kotlin.coroutines.coroutineContext.ensureActive()
                val toWrite = (data.size - offset).coerceAtMost(chunkSize)
                onAmplitude(computePcm16Amplitude(data, offset, toWrite))
                val written = track.write(data, offset, toWrite, AudioTrack.WRITE_BLOCKING)
                if (written < 0) break
                offset += written
            }
            onAmplitude(0f)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "AudioTrack PCM playback failed", e)
            false
        } finally {
            if (activeTrack === track) {
                activeTrack = null
            }
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    private suspend fun playEncoded(
        audio: SynthesizedAudio,
        speedRate: Float,
        shouldContinue: () -> Boolean
    ): Boolean {
        val ext = when {
            audio.mimeType.contains("mpeg") || audio.mimeType.contains("mp3") -> "mp3"
            audio.mimeType.contains("ogg") -> "ogg"
            audio.mimeType.contains("aac") -> "aac"
            audio.mimeType.contains("mp4") || audio.mimeType.contains("m4a") -> "m4a"
            else -> "wav"
        }
        val file = runCatching {
            File.createTempFile("lingohop_tts_", ".$ext", appContext.cacheDir).apply {
                writeBytes(audio.bytes)
            }
        }.getOrNull() ?: return false
        tempAudioFile = file

        val player = MediaPlayer()
        activeMediaPlayer = player
        return try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            player.setDataSource(file.absolutePath)
            player.prepare()
            val safeSpeed = speedRate.coerceIn(0.65f, 1.55f)
            if (safeSpeed != 1.0f) {
                runCatching {
                    player.playbackParams = PlaybackParams().setSpeed(safeSpeed)
                }
            }
            if (!shouldContinue()) return false
            player.start()
            while (player.isPlaying && shouldContinue()) {
                kotlin.coroutines.coroutineContext.ensureActive()
                kotlinx.coroutines.delay(50L)
            }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "MediaPlayer encoded playback failed", e)
            false
        } finally {
            if (activeMediaPlayer === player) activeMediaPlayer = null
            runCatching { player.stop() }
            runCatching { player.release() }
            if (tempAudioFile === file) tempAudioFile = null
            runCatching { file.delete() }
        }
    }

    fun stopPlayback() {
        val track = activeTrack
        activeTrack = null
        runCatching { track?.pause() }
        runCatching { track?.flush() }
        runCatching { track?.stop() }
        runCatching { track?.release() }

        val player = activeMediaPlayer
        activeMediaPlayer = null
        runCatching { player?.stop() }
        runCatching { player?.release() }

        val file = tempAudioFile
        tempAudioFile = null
        runCatching { file?.delete() }
    }

    fun clearCache() {
        synchronized(cacheLock) {
            audioCache.clear()
            totalCachedBytes = 0L
        }
    }

    private fun buildSpeechPrompt(text: String, languageCode: String, slow: Boolean): String {
        val targetLangName = when (languageCode.lowercase()) {
            "tr" -> "Turkish"
            "es" -> "Spanish"
            "fr" -> "French"
            "de" -> "German"
            "ar" -> "Arabic"
            "ja" -> "Japanese"
            else -> "English"
        }
        val paceHint = if (slow) {
            "Speak slowly and clearly for a language learner."
        } else {
            "Speak at a natural, fluent conversational pace."
        }
        return "You are a warm, friendly human language tutor reading bilingual text (Turkish and $targetLangName). " +
            "$paceHint Read the exact text below aloud naturally with realistic human intonation and zero extra commentary:\n$text"
    }

    private companion object {
        const val TAG = "GeminiVoiceTTS"
        const val MODEL_TTS_PRIMARY = "gemini-3.1-flash-tts-preview"
        const val DEFAULT_HUMAN_VOICE = "Aoede"
        const val TTS_TIMEOUT_MS = 14_000L
        const val MAX_TTS_CHARS = 700
        const val MAX_CACHE_BYTES = 10L * 1024L * 1024L
    }
}
