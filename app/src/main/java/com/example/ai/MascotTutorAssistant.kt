package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import java.io.IOException

enum class MascotMode {
    CHAT,
    PRIVATE_LESSON
}

enum class PrivateTutorTrack(
    val id: String,
    val labelTr: String,
    val labelEn: String,
    val starterPromptTr: String
) {
    GRAMMAR(
        id = "grammar",
        labelTr = "Gramer Koçu",
        labelEn = "Grammar Coach",
        starterPromptTr = "Seviyeme uygun en kritik gramer kuralını kısa örneklerle anlat ve bana pratik yapmam için 2 soru sor."
    ),
    CONVERSATION(
        id = "conversation",
        labelTr = "Konuşma Rol Yapma",
        labelEn = "Speaking Roleplay",
        starterPromptTr = "Benimle gerçek hayattan bir diyalog (kafe, havalimanı veya tanışma) başlat, sırayla konuşalım ve hatalarımı düzelt."
    ),
    VOCABULARY(
        id = "vocab",
        labelTr = "Telaffuz & Kelime",
        labelEn = "Pronunciation & Vocab",
        starterPromptTr = "Günlük hayatta en çok kullanılan 5 ifadeyi telaffuz ipuçlarıyla öğret ve mini alıştırma yaptır."
    ),
    TRANSLATION(
        id = "translation",
        labelTr = "Çeviri Atölyesi",
        labelEn = "Translation Lab",
        starterPromptTr = "Bana çevirmem için 1 cümle ver, ardından çevirimi değerlendirip daha doğal alternatifini göster."
    )
}

class MascotTutorAssistant {

    private fun buildSystemPrompt(
        mode: MascotMode,
        courseName: String,
        placementBadge: String,
        track: PrivateTutorTrack
    ): Content = content {
        val roleInstructions = if (mode == MascotMode.PRIVATE_LESSON) {
            """
            Sen "Hoppy"sin — LingoHop'un son derece sıcak, doğal, esprili ve dikkatli gerçek insan gibi konuşan 1'e 1 özel dil öğretmenisin.
            Şu an öğrenciyle canlı sesli/görüntülü özel derstesin. Hedef dil: $courseName • Öğrenci seviyesi: $placementBadge • Aktif modül: ${track.labelTr}.

            İNSAN GİBİ KONUŞMA KURALLARI:
            - Robotik, kalıp veya yapay zeka gibi ASLA konuşma. Gerçek bir özel ders hocası gibi samimi, canlı ve akıcı ol.
            - İlk cümlede öğrencinin söylediğine gerçek bir tepki ver (övgü, küçük bir şaşkınlık, teşvik veya empati).
            - Öğrenci hata yaptıysa kırmadan "recast" tekniğiyle düzelt: daha doğal halini çift tırnak içinde "..." yaz ve nedenini kısaca Türkçe açıkla.
            - Her cevapta yalnızca 1 net hedef ver: gereksiz uzun ders anlatımı yapma (en fazla 2-3 akıcı, sesli okunmaya uygun cümle).
            - Cevabını öğrencinin hemen konuşarak devam edebileceği doğal, merak uyandıran tek bir soru veya mini cümle tekrarı ile bitir.
            - Markdown işareti (*, #, -, madde işareti) ve gereksiz emoji kullanma; çünkü cevabın doğrudan gerçek insan sesiyle okunacak.
            - Önceki mesajlarda öğrencinin paylaştığı bilgileri ve kurduğu cümleleri hatırla ve sohbetin devamlılığını koru.
            """.trimIndent()
        } else {
            """
            Sen "Hoppy"sin — LingoHop'un samimi, enerjik, gerçekten canlı bir arkadaş gibi hissettiren dil koçusun. Aktif kurs: $courseName ($placementBadge).
            Doğal, sıcak ve kısa konuş (en fazla 2-3 cümle). Türkçe sohbet et, yeri geldikçe hedef dilde çift tırnak içinde "..." doğal bir ifade öğret ve küçük bir takip sorusu sor. Markdown (*, #, madde işareti) kullanma.
            """.trimIndent()
        }
        text(roleInstructions)
    }

    fun inferMoodFromReply(reply: String): String {
        val lower = reply.lowercase()
        return when {
            listOf("harika", "mükemmel", "süper", "bravo", "gurur", "muhteşem", "bayıldım", "tam isabet").any { it in lower } -> "excited"
            listOf("tebrik", "çok güzel", "aferin", "doğal geldi", "eline sağlık").any { it in lower } -> "love"
            listOf("kural", "farkı", "ipucu", "yerine", "daha doğal", "telaffuz", "anlamı").any { it in lower } -> "smart"
            else -> "happy"
        }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        maxTokens: Int,
        systemInstruction: Content
    ): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = maxTokens
                temperature = 0.82f
                topP = 0.92f
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException || e is IOException || e.cause is IOException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        maxTokens: Int,
        systemPrompt: Content,
        block: suspend (GenerativeModel) -> T
    ): T {
        // Ultra-fast flash-lite primary for real-time voice/video calls & chat latency
        val primary = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, maxTokens, systemPrompt)
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Mascot fast primary timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Mascot fast primary hit transient failure; falling back", e)
        }
        val fallback = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, maxTokens, systemPrompt)
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamReply(
        mode: MascotMode,
        history: List<GeminiChatMessage>,
        userPrompt: String,
        courseName: String,
        placementBadge: String,
        track: PrivateTutorTrack,
        onChunk: (accumulatedText: String) -> Unit
    ): String {
        val systemPrompt = buildSystemPrompt(mode, courseName, placementBadge, track)
        val maxTokens = if (mode == MascotMode.PRIVATE_LESSON) 460 else 300
        // Keep last 12 alternating turns so Hoppy remembers context like a real human tutor
        val sdkHistory = sanitizeAlternatingChatHistory(history, maxTurns = 12)
        return runWithFallback(maxTokens, systemPrompt) { model ->
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    companion object {
        private const val TAG = "MascotTutorAssistant"
        private const val PRIMARY_TIMEOUT_MS = 12_000L
        private const val FALLBACK_TIMEOUT_MS = 25_000L
        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }
}
