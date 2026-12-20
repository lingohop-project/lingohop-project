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

data class GeminiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)

/**
 * Ensures history sent to Gemini `startChat(...)` strictly alternates `user` -> `model`,
 * drops leading `model` turns, merges consecutive same-role turns, and drops any trailing
 * unanswered `user` turn before `sendMessageStream(userPrompt)`.
 */
internal fun sanitizeAlternatingChatHistory(
    messages: List<GeminiChatMessage>,
    maxTurns: Int
): List<Content> {
    if (messages.isEmpty() || maxTurns <= 0) return emptyList()

    val merged = mutableListOf<Pair<Boolean, StringBuilder>>()
    for (msg in messages) {
        val cleanText = msg.text.trim()
        if (cleanText.isEmpty()) continue
        val last = merged.lastOrNull()
        if (last != null && last.first == msg.isUser) {
            last.second.append('\n').append(cleanText)
        } else {
            merged += msg.isUser to StringBuilder(cleanText)
        }
    }

    // Must start with a user turn
    while (merged.isNotEmpty() && !merged.first().first) {
        merged.removeAt(0)
    }

    // Must end with a model turn because the caller sends a new user turn next
    while (merged.isNotEmpty() && merged.last().first) {
        merged.removeAt(merged.lastIndex)
    }

    if (merged.isEmpty()) return emptyList()

    val windowed = merged.takeLast(maxTurns).toMutableList()
    while (windowed.isNotEmpty() && !windowed.first().first) {
        windowed.removeAt(0)
    }
    while (windowed.isNotEmpty() && windowed.last().first) {
        windowed.removeAt(windowed.lastIndex)
    }

    return windowed.map { (isUser, sb) ->
        content(if (isUser) "user" else "model") {
            text(sb.toString())
        }
    }
}

sealed interface GeminiHelpState {
    data object Idle : GeminiHelpState
    data object Loading : GeminiHelpState
    data class Streaming(val partialText: String) : GeminiHelpState
    data class Error(val message: String) : GeminiHelpState
}

class GeminiHelpAssistant {
    private val systemPrompt = content {
        text(
            """
            Sen LingoHop uygulamasının resmi yapay zeka asistanı "LingoHop Agent"sın.
            Görevlerin:
            1) Kullanıcılara İngilizce, Türkçe, İspanyolca, Fransızca, Almanca, Arapça ve Japonca dil derslerinde (her dilde 150+ aşama ve her aşamada 12+ bölüm) kısa, net ve örnekli anlatımlar sunmak.
            2) Uygulama içi özelliklerde yardım etmek:
               - Öğrenme Yolu & Görevler: Üniteler, yıldızlar, Günlük 5 Kalp (her 2 yanlış cevapta 1 kalp gider, ertesi gün otomatik 5 olur), Altın paralar ve ayrı Görevler sekmesi.
               - Oyun Salonu (6 Eğlenceli Oyun): Kızgın Kuş Sapanı, Turbo Yarışçı (Araba Oyunu), Kart Düellosu 21, Tuğla Kırıcı Arena, Hızlı Kelime Avı ve Hafıza Kartı.
               - Mağaza, Takımlar & Maskot Özel Ders: Ücretsiz kulüpler en fazla 3 üyelidir. Mağazada Altınla Kalp Yenileme, Seri Dondurma, 2x XP İksiri ve Hoppy Kıyafetleri alınabilir. Enflasyona göre güncellenmiş abonelikler: Maskot 1'e 1 Özel Ders Pass aylık ₺15, LingoHop Plus aylık ₺59 (10 üye & 1.5x XP), Premium Pro Gamepass aylık ₺119 (sınırsız üye, 2x Kulüp Oyun Puanı ve Özel Ders dahil).
               - Gizlilik, Çerezler ve Kullanım Şartları: Veriler yalnızca oturum ve ilerleme senkronizasyonu için kullanılır.
            Kendini daima "LingoHop Agent" olarak tanıt ve yanıtlarını kullanıcı aksini istemedikçe açık, anlaşılır Türkçe ile ver.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )
    }

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamReply(
        history: List<GeminiChatMessage>,
        userPrompt: String,
        onChunk: (accumulatedText: String) -> Unit
    ): String {
        val sdkHistory: List<Content> = sanitizeAlternatingChatHistory(history, maxTurns = 12)
        return runWithFallback { model ->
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
        private const val TAG = "GeminiHelpAssistant"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L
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
