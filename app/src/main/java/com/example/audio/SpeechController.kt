package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.ai.GeminiVoiceSynthesizer
import com.example.ai.HoppyVoicePersona
import com.example.data.CourseRegistry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

data class SpeechSegment(
    val text: String,
    val languageCode: String
)

/**
 * Pure-Kotlin speech preprocessing and bilingual clause splitter so mixed Turkish coaching
 * + target-language examples speak naturally without robotic markdown artifacts or mismatched accents.
 */
object SpeechLanguageProcessor {

    private val URL_REGEX = Regex("https?://\\S+")
    private val MARKDOWN_REGEX = Regex("[*_`#~•→|]+")
    private val MULTISPACE_REGEX = Regex("\\s+")
    private val TURKISH_CHAR_REGEX = Regex("[ğüşöçıİĞÜŞÖÇ]")
    private val NON_LETTER_REGEX = Regex("[^\\p{L}]+")
    private val TURKISH_KEYWORDS = setOf(
        "bir", "ve", "ile", "icin", "için", "simdi", "şimdi", "harika", "super", "süper",
        "tekrar", "soyle", "söyle", "pratik", "ornek", "örnek", "cumle", "cümle", "duzelt", "düzelt",
        "nasil", "nasıl", "merhaba", "selam", "bugun", "bugün", "ders", "ozel", "özel",
        "soru", "yanit", "yanıt", "tebrikler", "kelime", "anlam", "demek", "gibi", "sen",
        "ben", "benim", "hos", "hoş", "geldin", "hadi", "hazir", "hazır", "dinle", "konus", "konuş",
        "devam", "evet", "hayir", "hayır", "cok", "çok", "guzel", "güzel", "tamam", "ipuçu", "ipucu"
    )

    private fun stripNonSpeechSymbols(text: String): String {
        val sb = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            val code = ch.code
            when {
                Character.isHighSurrogate(ch) -> {
                    // Skip UTF-16 surrogate pairs (emojis and supplementary symbols)
                    if (i + 1 < text.length && Character.isLowSurrogate(text[i + 1])) {
                        i++
                    }
                    sb.append(' ')
                }
                Character.isSurrogate(ch) -> sb.append(' ')
                code in 0x2600..0x27BF -> sb.append(' ') // Misc symbols & dingbats
                code in 0xFE00..0xFE0F -> {} // Variation selectors
                code in 0x200B..0x200F || code == 0x200D -> {} // Zero-width joiners/marks
                ch == '“' || ch == '”' -> sb.append('"')
                else -> sb.append(ch)
            }
            i++
        }
        return sb.toString()
    }

    fun cleanForSpeech(rawText: String): String {
        val withoutUrls = rawText.replace(URL_REGEX, " ")
        val withoutEmoji = stripNonSpeechSymbols(withoutUrls)
        return withoutEmoji
            .replace(MARKDOWN_REGEX, " ")
            .replace(MULTISPACE_REGEX, " ")
            .trim()
    }

    fun isLikelyTurkish(clause: String): Boolean {
        val trimmed = clause.trim()
        if (trimmed.isEmpty()) return false
        if (TURKISH_CHAR_REGEX.containsMatchIn(trimmed)) return true
        val words = trimmed.lowercase(Locale.ROOT)
            .split(NON_LETTER_REGEX)
            .filter { it.isNotBlank() }
        val trMatches = words.count { it in TURKISH_KEYWORDS }
        return trMatches >= 2 || (words.size <= 4 && trMatches >= 1)
    }

    /**
     * Splits cleaned text into quoted phrases ("...") and sentence clauses ([.!?\\n])
     * without using variable-length lookbehind regexes (which crash Android's ICU Pattern engine).
     */
    private fun extractRawParts(cleaned: String): List<String> {
        val parts = mutableListOf<String>()
        val current = StringBuilder()
        var i = 0
        while (i < cleaned.length) {
            val ch = cleaned[i]
            if (ch == '"') {
                val closeIdx = cleaned.indexOf('"', startIndex = i + 1)
                if (closeIdx > i + 1) {
                    val before = current.toString().trim()
                    if (before.any { it.isLetterOrDigit() }) {
                        parts += before
                    }
                    current.setLength(0)

                    val quoted = cleaned.substring(i, closeIdx + 1).trim()
                    if (quoted.any { it.isLetterOrDigit() }) {
                        parts += quoted
                    }
                    i = closeIdx + 1
                    continue
                }
            }

            current.append(ch)
            if (ch == '.' || ch == '!' || ch == '?' || ch == '\n') {
                val clause = current.toString().trim()
                if (clause.any { it.isLetterOrDigit() }) {
                    parts += clause
                }
                current.setLength(0)
            }
            i++
        }
        val tail = current.toString().trim()
        if (tail.any { it.isLetterOrDigit() }) {
            parts += tail
        }
        return parts
    }

    fun splitBilingualSegments(
        rawText: String,
        targetLanguageCode: String
    ): List<SpeechSegment> {
        val cleaned = cleanForSpeech(rawText)
        if (cleaned.isEmpty()) return emptyList()
        if (targetLanguageCode.equals("tr", ignoreCase = true)) {
            return chunkText(cleaned, 600).map { SpeechSegment(it, "tr") }
        }

        val rawParts = extractRawParts(cleaned)
        if (rawParts.isEmpty()) {
            return listOf(SpeechSegment(cleaned.take(600), targetLanguageCode))
        }

        val merged = mutableListOf<SpeechSegment>()
        for (part in rawParts) {
            val isQuoted = part.startsWith("\"") && part.endsWith("\"") && part.length > 2
            val innerText = if (isQuoted) part.removeSurrounding("\"").trim() else part
            if (innerText.isBlank()) continue

            val segLang = if (isQuoted) {
                if (TURKISH_CHAR_REGEX.containsMatchIn(innerText)) "tr" else targetLanguageCode
            } else {
                if (isLikelyTurkish(innerText)) "tr" else targetLanguageCode
            }

            val last = merged.lastOrNull()
            if (last != null && last.languageCode == segLang && last.text.length + innerText.length + 2 <= 600) {
                merged[merged.lastIndex] = last.copy(text = "${last.text} $innerText")
            } else {
                merged += SpeechSegment(text = innerText, languageCode = segLang)
            }
        }

        return merged.ifEmpty { listOf(SpeechSegment(cleaned.take(600), targetLanguageCode)) }
    }

    private fun chunkText(text: String, maxLen: Int): List<String> {
        if (text.length <= maxLen) return listOf(text)
        val out = mutableListOf<String>()
        var remaining = text
        while (remaining.length > maxLen) {
            val cut = remaining.lastIndexOf(' ', maxLen).takeIf { it > maxLen / 2 } ?: maxLen
            out += remaining.substring(0, cut).trim()
            remaining = remaining.substring(cut).trim()
        }
        if (remaining.isNotEmpty()) out += remaining
        return out
    }
}

/**
 * Hybrid natural human voice controller:
 * - Primary: Firebase AI Logic Gemini TTS (`gemini-3.1-flash-tts-preview`) for lifelike bilingual human speech
 * - Fallback: Upgraded local Android Text-to-Speech preferring Google neural voices when offline/errored
 * - Supports adjustable fluent conversational cadence and instant interruption/cancellation
 */
class SpeechController(context: Context) {

    private val appContext = context.applicationContext
    private val geminiVoice = GeminiVoiceSynthesizer(appContext)
    private val speechScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val speechGeneration = AtomicLong(0L)

    @Volatile
    private var activeSpeechJob: Job? = null

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isHumanVoiceActive = MutableStateFlow(false)
    val isHumanVoiceActive: StateFlow<Boolean> = _isHumanVoiceActive.asStateFlow()

    private val _speechAmplitude = MutableStateFlow(0f)
    val speechAmplitude: StateFlow<Float> = _speechAmplitude.asStateFlow()

    @Volatile
    var selectedVoiceName: String = HoppyVoicePersona.AOEDE.voiceName

    @Volatile
    var isSoundEnabled: Boolean = true

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var isShutDown: Boolean = false

    @Volatile
    private var lastQueuedUtteranceId: String? = null

    private val voiceCache = ConcurrentHashMap<String, Voice>()

    private var pendingFallbackText: String? = null
    private var pendingFallbackSlow: Boolean = false
    private var pendingFallbackLanguageCode: String = "en"
    private var pendingFallbackSpeedRate: Float? = null

    init {
        initializeEngine(preferGoogleEngine = true)
    }

    private fun initializeEngine(preferGoogleEngine: Boolean) {
        if (isShutDown) return
        try {
            val listener = TextToSpeech.OnInitListener { status ->
                if (isShutDown) {
                    runCatching { tts?.shutdown() }
                    tts = null
                    return@OnInitListener
                }
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@OnInitListener
                    configureEngine(engine)
                } else if (preferGoogleEngine) {
                    // Fallback gracefully to system default TTS engine if Google TTS isn't present
                    runCatching { tts?.shutdown() }
                    tts = null
                    initializeEngine(preferGoogleEngine = false)
                } else {
                    _isReady.value = false
                }
            }

            tts = if (preferGoogleEngine) {
                TextToSpeech(appContext, listener, GOOGLE_TTS_PACKAGE)
            } else {
                TextToSpeech(appContext, listener)
            }
        } catch (_: Throwable) {
            if (preferGoogleEngine) {
                initializeEngine(preferGoogleEngine = false)
            } else {
                _isReady.value = false
            }
        }
    }

    private fun configureEngine(engine: TextToSpeech) {
        runCatching {
            engine.language = Locale.US
            selectBestHumanVoice(engine, Locale.US)?.let { engine.voice = it }
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    if (utteranceId == null || utteranceId == lastQueuedUtteranceId) {
                        _isSpeaking.value = false
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (utteranceId == null || utteranceId == lastQueuedUtteranceId) {
                        _isSpeaking.value = false
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (utteranceId == null || utteranceId == lastQueuedUtteranceId) {
                        _isSpeaking.value = false
                    }
                }
            })
            _isReady.value = true
            pendingFallbackText?.let { text ->
                val slow = pendingFallbackSlow
                val lang = pendingFallbackLanguageCode
                val speed = pendingFallbackSpeedRate
                pendingFallbackText = null
                speakWithLocalTts(text, slow = slow, languageCode = lang, speedRate = speed)
            }
        }.onFailure {
            _isReady.value = false
        }
    }

    private fun localeForCode(languageCode: String): Locale {
        val code = languageCode.lowercase(Locale.ROOT)
        CourseRegistry.getMeta(code)?.bcp47Locale?.let { tag ->
            val locale = Locale.forLanguageTag(tag)
            if (locale.language.isNotBlank()) return locale
        }
        return when (code) {
            "tr" -> Locale.forLanguageTag("tr-TR")
            "es" -> Locale.forLanguageTag("es-ES")
            "fr" -> Locale.forLanguageTag("fr-FR")
            "de" -> Locale.forLanguageTag("de-DE")
            "ar" -> Locale.forLanguageTag("ar-SA")
            "ja" -> Locale.JAPANESE
            else -> Locale.US
        }
    }

    private fun selectBestHumanVoice(engine: TextToSpeech, locale: Locale): Voice? {
        val tag = locale.toLanguageTag()
        voiceCache[tag]?.let { return it }

        val voices = runCatching { engine.voices }.getOrNull() ?: return null
        val candidates = voices.filter { voice ->
            val vLocale = voice.locale ?: return@filter false
            vLocale.language.equals(locale.language, ignoreCase = true) &&
                !voice.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
        }
        if (candidates.isEmpty()) return null

        val best = candidates.maxByOrNull { voice ->
            var score = 0
            val vCountry = voice.locale?.country.orEmpty()
            if (vCountry.equals(locale.country, ignoreCase = true)) score += 45
            if (!voice.isNetworkConnectionRequired) score += 28
            score += when (voice.quality) {
                Voice.QUALITY_VERY_HIGH -> 65
                Voice.QUALITY_HIGH -> 42
                Voice.QUALITY_NORMAL -> 15
                else -> 0
            }
            val nameLower = voice.name.orEmpty().lowercase(Locale.ROOT)
            if (HUMAN_VOICE_HINTS.any { it in nameLower }) score += 35
            if ("compact" in nameLower || "espeak" in nameLower) score -= 70
            score
        }
        if (best != null) {
            voiceCache[tag] = best
        }
        return best
    }

    fun speak(
        text: String,
        slow: Boolean = false,
        languageCode: String = "en",
        isAuto: Boolean = false,
        speedRate: Float? = null
    ) {
        if (isAuto && !isSoundEnabled) return
        if (isShutDown) return

        val cleaned = SpeechLanguageProcessor.cleanForSpeech(text)
        if (cleaned.isEmpty()) return

        val generation = speechGeneration.incrementAndGet()
        activeSpeechJob?.cancel()
        geminiVoice.stopPlayback()
        runCatching { tts?.stop() }
        lastQueuedUtteranceId = null
        pendingFallbackText = null

        val effectiveSpeed = (speedRate ?: if (slow) 0.85f else 1.04f).coerceIn(0.65f, 1.55f)
        _isSpeaking.value = true
        _speechAmplitude.value = 0f

        activeSpeechJob = speechScope.launch {
            try {
                val audio = geminiVoice.synthesize(
                    text = cleaned,
                    languageCode = languageCode,
                    slow = slow,
                    voiceName = selectedVoiceName
                )
                if (isShutDown || speechGeneration.get() != generation) return@launch

                if (audio != null) {
                    _isHumanVoiceActive.value = true
                    val played = geminiVoice.play(
                        audio = audio,
                        speedRate = effectiveSpeed,
                        shouldContinue = { !isShutDown && speechGeneration.get() == generation },
                        onAmplitude = { amp ->
                            if (speechGeneration.get() == generation) {
                                _speechAmplitude.value = amp
                            }
                        }
                    )
                    if (speechGeneration.get() == generation) {
                        _speechAmplitude.value = 0f
                        _isSpeaking.value = false
                    }
                    if (played) return@launch
                }

                // Graceful fallback to local neural Android TTS when offline or unavailable
                if (!isShutDown && speechGeneration.get() == generation) {
                    _isHumanVoiceActive.value = false
                    speakWithLocalTts(
                        text = cleaned,
                        slow = slow,
                        languageCode = languageCode,
                        speedRate = speedRate
                    )
                }
            } catch (e: CancellationException) {
                if (speechGeneration.get() == generation) {
                    _isSpeaking.value = false
                }
                throw e
            } catch (_: Throwable) {
                if (!isShutDown && speechGeneration.get() == generation) {
                    _isHumanVoiceActive.value = false
                    speakWithLocalTts(
                        text = cleaned,
                        slow = slow,
                        languageCode = languageCode,
                        speedRate = speedRate
                    )
                }
            }
        }
    }

    private fun speakWithLocalTts(
        text: String,
        slow: Boolean,
        languageCode: String,
        speedRate: Float?
    ) {
        if (isShutDown) return
        val engine = tts
        if (engine == null || !_isReady.value) {
            pendingFallbackText = text
            pendingFallbackSlow = slow
            pendingFallbackLanguageCode = languageCode
            pendingFallbackSpeedRate = speedRate
            _isSpeaking.value = false
            return
        }

        val maxLen = runCatching { TextToSpeech.getMaxSpeechInputLength() }
            .getOrDefault(3500)
            .coerceIn(400, 3800)

        val effectiveRate = (speedRate ?: if (slow) 0.72f else 1.08f).coerceIn(0.6f, 1.65f)
        val effectivePitch = if (slow) 1.0f else 1.03f

        runCatching {
            val cleanedSegments = SpeechLanguageProcessor.splitBilingualSegments(text, languageCode)
            if (cleanedSegments.isEmpty()) {
                _isSpeaking.value = false
                return
            }

            engine.setSpeechRate(effectiveRate)
            engine.setPitch(effectivePitch)

            val finalIndex = cleanedSegments.lastIndex
            cleanedSegments.forEachIndexed { idx, segment ->
                val segLocale = localeForCode(segment.languageCode)
                val voice = selectBestHumanVoice(engine, segLocale)
                if (voice != null) {
                    engine.voice = voice
                } else {
                    val availability = engine.isLanguageAvailable(segLocale)
                    engine.language = if (availability >= TextToSpeech.LANG_AVAILABLE) segLocale else Locale.US
                }

                val safeText = segment.text.take(maxLen)
                val utteranceId = UUID.randomUUID().toString()
                if (idx == finalIndex) {
                    lastQueuedUtteranceId = utteranceId
                }
                val queueMode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                if (idx == 0) {
                    _isSpeaking.value = true
                }
                if (idx > 0) {
                    engine.playSilentUtterance(65L, TextToSpeech.QUEUE_ADD, "pause_${UUID.randomUUID()}")
                }
                engine.speak(safeText, queueMode, Bundle(), utteranceId)
            }
        }.onFailure {
            _isSpeaking.value = false
        }
    }

    fun stop() {
        speechGeneration.incrementAndGet()
        activeSpeechJob?.cancel()
        activeSpeechJob = null
        pendingFallbackText = null
        lastQueuedUtteranceId = null
        _isSpeaking.value = false
        _speechAmplitude.value = 0f
        _isHumanVoiceActive.value = false
        geminiVoice.stopPlayback()
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        isShutDown = true
        stop()
        geminiVoice.clearCache()
        speechScope.cancel()
        val engine = tts
        tts = null
        runCatching { engine?.stop() }
        runCatching { engine?.shutdown() }
    }

    private companion object {
        const val GOOGLE_TTS_PACKAGE = "com.google.android.tts"
        val HUMAN_VOICE_HINTS = listOf(
            "neural", "wavenet", "studio", "journey", "chirp",
            "natural", "-x-", "sfg", "fis", "mfm", "tpf", "gba"
        )
    }
}
