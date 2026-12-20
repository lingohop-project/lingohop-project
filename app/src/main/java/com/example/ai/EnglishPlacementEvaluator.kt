package com.example.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EnglishPlacementLevel
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class PlacementTestQuestion(
    val id: String,
    val targetCefr: String,
    val promptTr: String,
    val englishQuestion: String,
    val options: List<String>,
    val correctIndex: Int
) {
    val unknownOptionIndex: Int
        get() = options.lastIndex

    val correctOptionText: String
        get() = options.getOrNull(correctIndex).orEmpty()
}

data class PlacementQuestionResponse(
    val question: PlacementTestQuestion,
    val chosenIndex: Int
) {
    val skippedAsUnknown: Boolean
        get() = chosenIndex == question.unknownOptionIndex

    val isCorrect: Boolean
        get() = !skippedAsUnknown && chosenIndex == question.correctIndex

    val chosenText: String
        get() = question.options.getOrNull(chosenIndex).orEmpty()
}

data class GeminiPlacementEvaluation(
    val detectedLevel: EnglishPlacementLevel,
    val confidencePercent: Int,
    val strengthsTr: String,
    val focusAreaTr: String,
    val rationaleTr: String
)

sealed interface PlacementEvalUiState {
    data object Idle : PlacementEvalUiState
    data object Evaluating : PlacementEvalUiState
    data class Success(val evaluation: GeminiPlacementEvaluation) : PlacementEvalUiState
    data class Error(val message: String) : PlacementEvalUiState
}

object PlacementQuickTestBank {
    private const val UNKNOWN_OPTION = "Bilmiyorum / Emin değilim"

    val questions: List<PlacementTestQuestion> = listOf(
        PlacementTestQuestion(
            id = "pt_a1",
            targetCefr = "A1",
            promptTr = "Boşluğu en uygun kelimeyle tamamla:",
            englishQuestion = "Hello! My sister ___ a student at Ankara University.",
            options = listOf("am", "is", "are", "be", UNKNOWN_OPTION),
            correctIndex = 1
        ),
        PlacementTestQuestion(
            id = "pt_a2",
            targetCefr = "A2",
            promptTr = "Doğru geçmiş zaman yapısını seç:",
            englishQuestion = "We ___ to Izmir last summer because the weather was amazing.",
            options = listOf("go", "going", "went", "have go", UNKNOWN_OPTION),
            correctIndex = 2
        ),
        PlacementTestQuestion(
            id = "pt_b1",
            targetCefr = "B1",
            promptTr = "Cümleyi en doğal bağlaçla tamamla:",
            englishQuestion = "___ she studied hard all week, she still felt nervous before the interview.",
            options = listOf("Although", "Because", "Unless", "During", UNKNOWN_OPTION),
            correctIndex = 0
        ),
        PlacementTestQuestion(
            id = "pt_b2",
            targetCefr = "B2",
            promptTr = "Doğru koşul (Third Conditional) yapısını bul:",
            englishQuestion = "If they had checked the departure gate earlier, they ___ the flight.",
            options = listOf(
                "wouldn't miss",
                "won't have missed",
                "wouldn't have missed",
                "didn't miss",
                UNKNOWN_OPTION
            ),
            correctIndex = 2
        ),
        PlacementTestQuestion(
            id = "pt_c1",
            targetCefr = "C1",
            promptTr = "Resmi ve devrik (inversion) yapıyı tamamla:",
            englishQuestion = "Seldom ___ such a nuanced analysis of post-industrial economics.",
            options = listOf(
                "I have read",
                "have I read",
                "did I readed",
                "had been I reading",
                UNKNOWN_OPTION
            ),
            correctIndex = 1
        ),
        PlacementTestQuestion(
            id = "pt_c2",
            targetCefr = "C2",
            promptTr = "İleri düzey bağlama en uygun sözcüğü seç:",
            englishQuestion = "Her remarks were remarkably ___ — brief yet cutting straight to the core of the dispute.",
            options = listOf(
                "verbose",
                "laconic",
                "mundane",
                "ambiguous",
                UNKNOWN_OPTION
            ),
            correctIndex = 1
        )
    )
}

class EnglishPlacementEvaluator {

    private val placementSchema = Schema.obj(
        properties = mapOf(
            "levelCode" to Schema.enumeration(
                values = listOf("STARTER", "A1", "A2", "B1", "B2", "C1", "C2"),
                description = "Recommended English placement level code for LingoHop CEFR track"
            ),
            "confidencePercent" to Schema.integer(
                description = "Confidence score from 50 to 99"
            ),
            "strengthsTr" to Schema.string(
                description = "Concise 1-sentence summary in Turkish of what the learner demonstrated well"
            ),
            "focusAreaTr" to Schema.string(
                description = "Concise 1-sentence recommendation in Turkish of what to study next"
            ),
            "rationaleTr" to Schema.string(
                description = "2-sentence Turkish explanation referencing the test answers and why this CEFR level fits"
            )
        )
    )

    private val systemPrompt = content {
        text(
            """
            You are LingoHop's expert CEFR English assessment examiner.
            Evaluate a Turkish-speaking learner's 6-question progressive English placement test (covering A1, A2, B1, B2, C1, C2).
            Placement rules:
            - Pick STARTER if score <= 0/6 or they mostly chose 'Bilmiyorum / Emin değilim' including A1.
            - Pick A1 if A1 was strong or only 1-2 basic items were answered correctly.
            - Pick A2 if A1 & A2 are solid (2-3/6 with A1-A2 mastery).
            - Pick B1 if A1-B1 are solid (3-4/6).
            - Pick B2 if B2 was answered correctly alongside earlier tiers (4-5/6).
            - Pick C1 if C1 was answered correctly alongside nearly all earlier tiers (5/6).
            - Pick C2 only if C1 & C2 were answered accurately (6/6 or 5-6/6 with C2 mastery).
            Also penalize lucky guesses on C1/C2 if A1/A2/B1 were missed.
            Respond strictly using the JSON schema with natural Turkish explanations.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = placementSchema
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = buildConfig(level),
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
        if (e is RequestTimeoutException || e is QuotaExceededException) {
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

    suspend fun evaluate(responses: List<PlacementQuestionResponse>): GeminiPlacementEvaluation {
        val correctCount = responses.count { it.isCorrect }
        val unknownCount = responses.count { it.skippedAsUnknown }
        val summaryLines = responses.mapIndexed { idx, resp ->
            val q = resp.question
            val status = when {
                resp.skippedAsUnknown -> "BILMIYORUM"
                resp.isCorrect -> "DOGRU"
                else -> "YANLIS"
            }
            "${idx + 1}. [${q.targetCefr}] Soru: \"${q.englishQuestion}\" | Secilen: \"${resp.chosenText}\" | Dogru: \"${q.correctOptionText}\" | Sonuc: $status"
        }.joinToString("\n")

        val prompt = """
            Kullanıcı 6 soruluk İngilizce hızlı seviye tespit testini tamamladı.
            Toplam Doğru: $correctCount / ${responses.size}
            Bilmiyorum Sayısı: $unknownCount

            Soru Bazlı Sonuçlar:
            $summaryLines

            Bu sonuçlara göre kullanıcının LingoHop CEFR başlangıç seviyesini belirle ve Türkçe geri bildirim üret.
        """.trimIndent()

        val rawJson = runWithFallback { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                }
            }
            accumulated.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Gemini boş seviye değerlendirmesi döndürdü.")
        }

        val json = JSONObject(rawJson)
        val rawCode = json.optString("levelCode", "STARTER")
        val detectedLevel = EnglishPlacementLevel.fromCode(rawCode)
        val confidence = json.optInt("confidencePercent", 85).coerceIn(50, 99)
        val strengths = json.optString("strengthsTr").ifBlank {
            "Testteki temel yapıları dikkatle değerlendirdin."
        }
        val focusArea = json.optString("focusAreaTr").ifBlank {
            "${detectedLevel.titleTr} ünitelerindeki cümle kurma ve kelime egzersizlerine odaklan."
        }
        val rationale = json.optString("rationaleTr").ifBlank {
            "$correctCount/${responses.size} doğru yanıt ile senin için en uygun başlangıç seviyesi ${detectedLevel.badge} olarak belirlendi."
        }

        return GeminiPlacementEvaluation(
            detectedLevel = detectedLevel,
            confidencePercent = confidence,
            strengthsTr = strengths,
            focusAreaTr = focusArea,
            rationaleTr = rationale
        )
    }

    companion object {
        private const val TAG = "EnglishPlacementEval"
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

class PlacementAssessmentViewModel : ViewModel() {
    private val evaluator = EnglishPlacementEvaluator()

    private val _evalState = MutableStateFlow<PlacementEvalUiState>(PlacementEvalUiState.Idle)
    val evalState: StateFlow<PlacementEvalUiState> = _evalState.asStateFlow()

    fun evaluateTest(responses: List<PlacementQuestionResponse>) {
        if (responses.isEmpty() || _evalState.value is PlacementEvalUiState.Evaluating) return
        _evalState.value = PlacementEvalUiState.Evaluating

        viewModelScope.launch {
            try {
                val result = evaluator.evaluate(responses)
                _evalState.value = PlacementEvalUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Placement evaluation timed out", e)
                _evalState.value = PlacementEvalUiState.Error(
                    "Gemini seviye analizi zaman aşımına uğradı. Lütfen tekrar dene."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Placement evaluation failed", e)
                _evalState.value = PlacementEvalUiState.Error(
                    e.localizedMessage ?: "Gemini seviye analizi tamamlanamadı. Bağlantını kontrol edip tekrar dene."
                )
            }
        }
    }

    fun resetEvaluation() {
        _evalState.value = PlacementEvalUiState.Idle
    }

    companion object {
        private const val TAG = "PlacementAssessmentVM"
    }
}
