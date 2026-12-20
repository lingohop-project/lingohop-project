package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.ai.GeminiChatMessage
import com.example.ai.GeminiHelpState
import com.example.ai.HoppyVoicePersona
import com.example.ai.PrivateTutorTrack
import com.example.data.CourseData
import com.example.ui.components.Hoppy3DCharacterRig
import com.example.ui.components.HoppyEmotion
import com.example.ui.components.liquidGlassBackdrop
import com.example.ui.components.liquidGlassCard
import com.example.ui.theme.LocalLingoColors
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

private enum class CallPhase {
    CALLING,
    CONNECTED
}

private enum class FluentSpeedPreset(
    val rate: Float,
    val badge: String
) {
    FLUENT(1.20f, "1.2x Akıcı"),
    FAST(1.36f, "1.35x Hızlı"),
    NORMAL(1.02f, "1.0x Normal"),
    SLOW(0.80f, "0.8x Yavaş");

    fun next(): FluentSpeedPreset {
        val all = entries
        return all[(ordinal + 1) % all.size]
    }
}

private fun speechRecognitionLocaleTag(languageCode: String): String {
    val code = languageCode.lowercase(Locale.ROOT)
    com.example.data.CourseRegistry.getMeta(code)?.bcp47Locale?.let { return it }
    return when (code) {
        "tr" -> "tr-TR"
        "es" -> "es-ES"
        "fr" -> "fr-FR"
        "de" -> "de-DE"
        "ar" -> "ar-SA"
        "ja" -> "ja-JP"
        else -> "en-US"
    }
}

@Composable
fun PrivateVideoCallDialog(
    course: CourseData,
    isTr: Boolean,
    selectedTrack: PrivateTutorTrack,
    messages: List<GeminiChatMessage>,
    callAiState: GeminiHelpState,
    isSpeaking: Boolean,
    speechAmplitude: Float = 0f,
    isHumanVoiceActive: Boolean = false,
    selectedVoicePersona: HoppyVoicePersona = HoppyVoicePersona.AOEDE,
    equippedAccessory: String = "",
    onPlayCallRing: () -> Unit,
    onSpeakText: (text: String, speechRate: Float?) -> Unit,
    onStopSpeaking: () -> Unit = {},
    onSelectTutorTrack: (PrivateTutorTrack) -> Unit,
    onSelectVoicePersona: (HoppyVoicePersona) -> Unit = {},
    onSendPrompt: (String) -> Unit,
    onEndCall: () -> Unit
) {
    Dialog(
        onDismissRequest = {
            onStopSpeaking()
            onEndCall()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        PrivateCallFullContent(
            course = course,
            isTr = isTr,
            selectedTrack = selectedTrack,
            messages = messages,
            callAiState = callAiState,
            isSpeaking = isSpeaking,
            speechAmplitude = speechAmplitude,
            isHumanVoiceActive = isHumanVoiceActive,
            selectedVoicePersona = selectedVoicePersona,
            equippedAccessory = equippedAccessory,
            onPlayCallRing = onPlayCallRing,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onSelectTutorTrack = onSelectTutorTrack,
            onSelectVoicePersona = onSelectVoicePersona,
            onSendPrompt = onSendPrompt,
            onEndCall = {
                onStopSpeaking()
                onEndCall()
            }
        )
    }
}

@Composable
private fun PrivateCallFullContent(
    course: CourseData,
    isTr: Boolean,
    selectedTrack: PrivateTutorTrack,
    messages: List<GeminiChatMessage>,
    callAiState: GeminiHelpState,
    isSpeaking: Boolean,
    speechAmplitude: Float,
    isHumanVoiceActive: Boolean,
    selectedVoicePersona: HoppyVoicePersona,
    equippedAccessory: String,
    onPlayCallRing: () -> Unit,
    onSpeakText: (text: String, speechRate: Float?) -> Unit,
    onStopSpeaking: () -> Unit,
    onSelectTutorTrack: (PrivateTutorTrack) -> Unit,
    onSelectVoicePersona: (HoppyVoicePersona) -> Unit,
    onSendPrompt: (String) -> Unit,
    onEndCall: () -> Unit
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    val lingoColors = LocalLingoColors.current

    var phase by remember { mutableStateOf(CallPhase.CALLING) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var showTypeDrawer by remember { mutableStateOf(false) }
    var draftText by remember { mutableStateOf("") }
    var isListeningVoice by remember { mutableStateOf(false) }
    var livePartialSpeech by remember { mutableStateOf("") }
    var micRmsLevel by remember { mutableFloatStateOf(0f) }
    var micStatusNote by remember { mutableStateOf<String?>(null) }
    var speedPreset by remember { mutableStateOf(FluentSpeedPreset.NORMAL) }
    var handsFreeAutoListen by remember { mutableStateOf(true) }
    var prevWasSpeaking by remember { mutableStateOf(false) }
    // Allows toggling between target course speech recognition and Turkish coaching questions
    var micInTargetLanguage by remember { mutableStateOf(true) }

    BackHandler { onEndCall() }

    var lastSpokenMsgId by remember { mutableStateOf(messages.lastOrNull { !it.isUser }?.id) }

    // Calling chime -> auto connect after 1.8s
    LaunchedEffect(Unit) {
        onPlayCallRing()
        delay(900L)
        if (phase == CallPhase.CALLING) {
            onPlayCallRing()
            delay(850L)
            phase = CallPhase.CONNECTED
            val latestModel = messages.lastOrNull { !it.isUser }
            lastSpokenMsgId = latestModel?.id
            val opener = latestModel?.text
                ?: if (isTr) "Selam! Canlı özel derse hoş geldin. Bugün ${course.languageName} pratik yapalım!"
                else "Hey there! Welcome to our live 1-on-1 lesson. Ready to practice ${course.languageName}?"
            onSpeakText(opener, speedPreset.rate)
        }
    }

    // Auto-speak new AI tutor responses at fluent pace while call is live
    LaunchedEffect(messages.size, phase) {
        if (phase == CallPhase.CONNECTED) {
            val latestModel = messages.lastOrNull { !it.isUser }
            if (latestModel != null && latestModel.id != lastSpokenMsgId) {
                lastSpokenMsgId = latestModel.id
                onSpeakText(latestModel.text, speedPreset.rate)
            }
        }
    }

    // Call duration timer
    LaunchedEffect(phase) {
        if (phase == CallPhase.CONNECTED) {
            while (true) {
                delay(1000L)
                elapsedSeconds++
            }
        }
    }

    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val isDisposed = remember { booleanArrayOf(false) }

    fun runOnUiIfAlive(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            if (!isDisposed[0]) block()
        } else {
            mainHandler.post {
                if (!isDisposed[0]) block()
            }
        }
    }

    // System Voice Search popup fallback launcher (guarantees voice input on devices where inline RecognizerService fails)
    val voicePopupFallbackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (isDisposed[0]) return@rememberLauncherForActivityResult
        isListeningVoice = false
        micRmsLevel = 0f
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
                .trim()
            if (spoken.isNotBlank()) {
                micStatusNote = null
                livePartialSpeech = ""
                onSendPrompt(spoken)
            }
        }
    }

    fun launchSystemVoicePopupFallback() {
        if (isDisposed[0]) return
        val activeLangCode = if (micInTargetLanguage) course.languageCode else "tr"
        val langTag = speechRecognitionLocaleTag(activeLangCode)
        val popupIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, langTag)
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (isTr) "Hoppy seni dinliyor ($langTag)..." else "Hoppy is listening ($langTag)..."
            )
        }
        val canHandlePopup = runCatching {
            popupIntent.resolveActivity(appContext.packageManager) != null
        }.getOrDefault(false)
        if (!canHandlePopup) {
            isListeningVoice = false
            showTypeDrawer = true
            micStatusNote = if (isTr) {
                "Sesli tanıma servisi bulunamadı, aşağıdan yazabilirsin."
            } else {
                "Voice input unavailable on this device, type below."
            }
            return
        }
        runCatching {
            voicePopupFallbackLauncher.launch(popupIntent)
        }.onFailure {
            isListeningVoice = false
            showTypeDrawer = true
            micStatusNote = if (isTr) "Sesli giriş açılamadı, aşağıdan yazabilirsin." else "Voice input unavailable, type below."
        }
    }

    // Reliable SpeechRecognizer lifecycle backed by applicationContext
    val recognizerRef = remember { arrayOfNulls<SpeechRecognizer>(1) }
    DisposableEffect(Unit) {
        isDisposed[0] = false
        onDispose {
            isDisposed[0] = true
            mainHandler.removeCallbacksAndMessages(null)
            runCatching { recognizerRef[0]?.cancel() }
            runCatching { recognizerRef[0]?.destroy() }
            recognizerRef[0] = null
        }
    }

    fun buildRecognitionIntent(): Intent {
        val activeLangCode = if (micInTargetLanguage) course.languageCode else "tr"
        val langTag = speechRecognitionLocaleTag(activeLangCode)
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, langTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
        }
    }

    fun startVoiceRecognition() {
        if (isDisposed[0]) return
        // Stop Hoppy TTS first so speaker output does not clash with AudioFocus or trigger acoustic echo
        onStopSpeaking()
        micStatusNote = null
        livePartialSpeech = ""

        if (isListeningVoice) {
            runCatching { recognizerRef[0]?.stopListening() }
            isListeningVoice = false
            micRmsLevel = 0f
            return
        }

        val canUseInline = runCatching { SpeechRecognizer.isRecognitionAvailable(appContext) }.getOrDefault(false)
        if (!canUseInline) {
            launchSystemVoicePopupFallback()
            return
        }

        // Cancel any lingering session or recreate if missing
        runCatching { recognizerRef[0]?.cancel() }
        val sr = recognizerRef[0] ?: runCatching {
            SpeechRecognizer.createSpeechRecognizer(appContext)
        }.getOrNull()?.also { recognizerRef[0] = it }

        if (sr == null) {
            launchSystemVoicePopupFallback()
            return
        }

        try {
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = runOnUiIfAlive {
                    isListeningVoice = true
                    micStatusNote = null
                }

                override fun onBeginningOfSpeech() = runOnUiIfAlive {
                    isListeningVoice = true
                }

                override fun onRmsChanged(rmsdB: Float) = runOnUiIfAlive {
                    micRmsLevel = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() = runOnUiIfAlive {
                    isListeningVoice = false
                    micRmsLevel = 0f
                }

                override fun onError(error: Int) = runOnUiIfAlive {
                    isListeningVoice = false
                    micRmsLevel = 0f
                    val partial = livePartialSpeech.trim()
                    if (partial.isNotBlank() && (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT || error == SpeechRecognizer.ERROR_NO_MATCH)) {
                        livePartialSpeech = ""
                        onSendPrompt(partial)
                        return@runOnUiIfAlive
                    }
                    livePartialSpeech = ""

                    // Destroy stale binder instance on busy/client errors so next attempt creates a fresh one
                    if (error == SpeechRecognizer.ERROR_CLIENT ||
                        error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                        error == SpeechRecognizer.ERROR_AUDIO
                    ) {
                        runCatching { recognizerRef[0]?.destroy() }
                        recognizerRef[0] = null
                    }

                    when (error) {
                        SpeechRecognizer.ERROR_CLIENT,
                        SpeechRecognizer.ERROR_AUDIO -> {
                            // Automatically launch system voice search fallback dialog so mic still works!
                            launchSystemVoicePopupFallback()
                        }
                        SpeechRecognizer.ERROR_NO_MATCH,
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                            micStatusNote = if (isTr) {
                                "Ses duyulamadı. Mikrofona tekrar basıp net konuşabilirsin."
                            } else {
                                "Didn't catch that. Tap mic to speak again."
                            }
                        }
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                            showTypeDrawer = true
                            micStatusNote = if (isTr) "Mikrofon izni gerekiyor." else "Microphone permission required."
                        }
                        else -> {
                            showTypeDrawer = true
                            micStatusNote = if (isTr) {
                                "Sesli algılama kesildi (Kod $error). Tekrar dokunabilir veya yazabilirsin."
                            } else {
                                "Speech interrupted (Code $error). Tap mic again or type."
                            }
                        }
                    }
                }

                override fun onResults(results: Bundle?) = runOnUiIfAlive {
                    isListeningVoice = false
                    micRmsLevel = 0f
                    val text = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull { it.isNotBlank() }
                        ?.trim()
                        .orEmpty()
                    val finalPrompt = text.ifBlank { livePartialSpeech.trim() }
                    livePartialSpeech = ""
                    if (finalPrompt.isNotBlank()) {
                        micStatusNote = null
                        onSendPrompt(finalPrompt)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) = runOnUiIfAlive {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                        .trim()
                    if (partial.isNotBlank()) {
                        livePartialSpeech = partial
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            sr.startListening(buildRecognitionIntent())
            isListeningVoice = true
        } catch (_: Throwable) {
            runCatching { recognizerRef[0]?.destroy() }
            recognizerRef[0] = null
            launchSystemVoicePopupFallback()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceRecognition()
        else {
            showTypeDrawer = true
            micStatusNote = if (isTr) "Mikrofon izni verilmedi; yazılı olarak devam edebilirsin." else "Mic permission denied; type your reply below."
        }
    }

    // Hands-free conversational turn-taking: auto-open mic after Hoppy finishes speaking (echo-safe delay)
    LaunchedEffect(isSpeaking, phase, handsFreeAutoListen, callAiState) {
        val justFinishedSpeaking = prevWasSpeaking && !isSpeaking
        prevWasSpeaking = isSpeaking
        if (justFinishedSpeaking &&
            phase == CallPhase.CONNECTED &&
            handsFreeAutoListen &&
            !isListeningVoice &&
            !showTypeDrawer &&
            callAiState is GeminiHelpState.Idle
        ) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                delay(520L)
                if (!isDisposed[0] && !isSpeaking && !isListeningVoice && phase == CallPhase.CONNECTED) {
                    startVoiceRecognition()
                }
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "call_motion")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "wave_phase"
    )
    val sonarRingA by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "sonar_a"
    )
    val sonarRingB by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, delayMillis = 650, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "sonar_b"
    )
    val beaconAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "live_beacon"
    )

    val activeSpeechOrStream = isSpeaking || callAiState is GeminiHelpState.Streaming
    val isThinkingAi = callAiState is GeminiHelpState.Loading || (callAiState is GeminiHelpState.Streaming && !isSpeaking)
    val hoppyEmotion = when {
        phase == CallPhase.CALLING -> HoppyEmotion.CALLING
        isSpeaking -> HoppyEmotion.SPEAKING
        isListeningVoice -> HoppyEmotion.LISTENING
        isThinkingAi -> HoppyEmotion.THINKING
        else -> HoppyEmotion.HAPPY
    }

    val haloColor by animateColorAsState(
        targetValue = when {
            isListeningVoice -> Color(0xFF22C55E)
            activeSpeechOrStream -> Color(0xFF3BF0FF)
            isThinkingAi -> Color(0xFFA78BFA)
            else -> Color(0xFF8B5CF6)
        },
        animationSpec = tween(320),
        label = "halo_color"
    )

    val latestHoppyReply = when (callAiState) {
        is GeminiHelpState.Streaming -> callAiState.partialText.ifBlank { "..." }
        is GeminiHelpState.Loading -> if (isTr) "Hoppy dinliyor ve düşünüyor..." else "Hoppy is thinking..."
        is GeminiHelpState.Error -> callAiState.message
        else -> messages.lastOrNull { !it.isUser }?.text.orEmpty()
    }
    val isBusy = callAiState is GeminiHelpState.Loading || callAiState is GeminiHelpState.Streaming

    if (phase == CallPhase.CALLING) {
        // PHASE 1: Animated Outgoing Call Screen with Expanding Cyan Sonar Waves
        Box(
            modifier = Modifier
                .fillMaxSize()
                .liquidGlassBackdrop(
                    baseColor = Color(0xFF060914),
                    primaryOrb = Color(0xFF3BF0FF),
                    secondaryOrb = Color(0xFFF5D08A),
                    tertiaryOrb = Color(0xFF6366F1),
                    isDark = true
                )
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedEqCluster(phase = wavePhase, color = Color(0xFF3BF0FF), barCount = 4)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "lingohop",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (isTr) "ÖZEL DERS" else "LIVE MAX",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF3BF0FF)
                        )
                    }

                    AnimatedEqCluster(phase = wavePhase + 1.8f, color = Color(0xFF3BF0FF), barCount = 4)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(230.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (size.minDimension <= 1f) return@Canvas
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val maxR = (size.minDimension * 0.49f).coerceAtLeast(2f)
                            val minR = (size.minDimension * 0.32f).coerceAtLeast(1f)

                            listOf(sonarRingA, sonarRingB).forEach { t ->
                                val r = (minR + (maxR - minR) * t).coerceAtLeast(1f)
                                drawCircle(
                                    color = Color(0xFF3BF0FF).copy(alpha = (1f - t) * 0.55f),
                                    radius = r,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 4.dp.toPx() * (1f - t * 0.5f))
                                )
                            }

                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF3BF0FF).copy(alpha = 0.42f), Color.Transparent),
                                    center = Offset(cx, cy),
                                    radius = maxR
                                ),
                                radius = maxR,
                                center = Offset(cx, cy)
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(176.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0E1B36))
                                .border(3.dp, Color(0xFF3BF0FF), CircleShape)
                        ) {
                            Hoppy3DCharacterRig(
                                emotion = HoppyEmotion.CALLING,
                                equippedAccessory = equippedAccessory,
                                showTutorHeadset = true,
                                interactiveTouch = false,
                                showStudioStage = false,
                                contentDesc = "Hoppy Öğretmen Aranıyor",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isTr) "Hoppy aranıyor..." else "Calling Hoppy...",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color(0xFF3BF0FF).copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = if (isTr) "${selectedTrack.labelTr} • ${course.languageName}" else "${selectedTrack.labelEn} • ${course.languageName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF3BF0FF),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Surface(
                        onClick = onEndCall,
                        shape = CircleShape,
                        color = Color(0xFFFF4B4B),
                        modifier = Modifier
                            .size(64.dp)
                            .testTag("cancel_outgoing_call_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CallEnd,
                                contentDescription = "Aramayı iptal et",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }
    } else {
        // PHASE 2: Richly Animated Live Snapchat / Duolingo Max Video Call
        val mins = elapsedSeconds / 60
        val secs = elapsedSeconds % 60
        val timerFormatted = "%02d:%02d".format(mins, secs)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .liquidGlassBackdrop(
                    baseColor = Color(0xFF090B1A),
                    primaryOrb = haloColor,
                    secondaryOrb = Color(0xFFF5D08A),
                    tertiaryOrb = Color(0xFF1E2952),
                    isDark = true
                )
        ) {
            // Animated ambient 3D studio stage lighting + subtle perspective grid
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.minDimension <= 1f) return@Canvas
                val glowRadius = (size.minDimension * if (activeSpeechOrStream) 0.68f else 0.50f).coerceAtLeast(1f)
                val center = Offset(size.width * 0.5f, size.height * 0.40f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            haloColor.copy(alpha = if (activeSpeechOrStream) 0.34f else 0.18f),
                            Color(0xFF0E1629).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )

                // Floating ambient particles around the 3D stage
                for (p in 0 until 8) {
                    val px = size.width * (0.12f + (p * 0.11f) + 0.03f * sin(wavePhase + p))
                    val py = size.height * (0.18f + ((p % 4) * 0.13f) + 0.02f * kotlin.math.cos(wavePhase + p * 1.4f))
                    drawCircle(
                        color = haloColor.copy(alpha = 0.20f),
                        radius = (3f + (p % 3) * 2f),
                        center = Offset(px, py)
                    )
                }
            }

            // Full-body interactive physically animated 3D Hoppy tutor (audio-amplitude lip-sync + listening nods)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 74.dp, bottom = 210.dp)
            ) {
                Hoppy3DCharacterRig(
                    emotion = hoppyEmotion,
                    equippedAccessory = equippedAccessory,
                    showTutorHeadset = true,
                    interactiveTouch = true,
                    showStudioStage = true,
                    speechAmplitude = if (isSpeaking) speechAmplitude else 0f,
                    userSpeechLevel = if (isListeningVoice) micRmsLevel else 0f,
                    contentDesc = "Canlı 3D Hareketli Hoppy Öğretmen",
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("private_call_3d_avatar")
                )
            }

            // Reactive speaking pulse ring overlay around center stage
            if (activeSpeechOrStream) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (size.minDimension <= 1f) return@Canvas
                    val r = (size.minDimension * (0.34f + sonarRingA * 0.18f)).coerceAtLeast(1f)
                    drawCircle(
                        color = Color(0xFF3BF0FF).copy(alpha = (1f - sonarRingA) * 0.28f),
                        radius = r,
                        center = Offset(size.width * 0.5f, size.height * 0.39f),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }

            // Vignette for crisp legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.56f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.84f)
                            )
                        )
                    )
            )

            // Top Call HUD + Speed Pill + Snapchat Self-Cam PiP
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f).padding(end = 10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Black.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, haloColor.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .graphicsLayer { alpha = beaconAlpha }
                                        .clip(CircleShape)
                                        .background(if (isSpeaking) Color(0xFF3BF0FF) else Color(0xFF22C55E))
                                )
                                Text(
                                    text = "CANLI • $timerFormatted",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }

                        // Speech speed pill ("akıcı konuşma" speed toggle)
                        Surface(
                            onClick = {
                                speedPreset = speedPreset.next()
                                if (latestHoppyReply.isNotBlank() && callAiState is GeminiHelpState.Idle) {
                                    onSpeakText(latestHoppyReply, speedPreset.rate)
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFF3BF0FF).copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, Color(0xFF3BF0FF).copy(alpha = 0.65f)),
                            modifier = Modifier.testTag("call_speed_toggle_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = "Konuşma hızı",
                                    tint = Color(0xFF3BF0FF),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = speedPreset.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Hands-free natural call mode toggle
                        Surface(
                            onClick = { handsFreeAutoListen = !handsFreeAutoListen },
                            shape = RoundedCornerShape(10.dp),
                            color = if (handsFreeAutoListen) Color(0xFF22C55E).copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (handsFreeAutoListen) Color(0xFF22C55E) else Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.testTag("call_handsfree_toggle")
                        ) {
                            Text(
                                text = if (handsFreeAutoListen) "Oto-Dinle ✓" else "Oto-Dinle",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (handsFreeAutoListen) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.78f),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }

                        // Voice Persona switcher pill inside live call
                        Surface(
                            onClick = {
                                val all = HoppyVoicePersona.entries
                                val next = all[(selectedVoicePersona.ordinal + 1) % all.size]
                                onSelectVoicePersona(next)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF5D08A).copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color(0xFFF5D08A).copy(alpha = 0.55f)),
                            modifier = Modifier.testTag("call_voice_persona_toggle")
                        ) {
                            Text(
                                text = "Ses: ${selectedVoicePersona.voiceName}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFEF08A),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }

                        PrivateTutorTrack.entries.forEach { track ->
                            val active = track == selectedTrack
                            Surface(
                                onClick = { onSelectTutorTrack(track) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) Color(0xFF3BF0FF) else Color.Black.copy(alpha = 0.48f),
                                border = BorderStroke(
                                    1.dp,
                                    if (active) Color.White else Color.White.copy(alpha = 0.2f)
                                )
                            ) {
                                Text(
                                    text = if (isTr) track.labelTr else track.labelEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) Color.Black else Color.White,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Snapchat-style Self-View PiP window (pulses green when mic is capturing audio!)
                val pipScale by animateFloatAsState(
                    targetValue = if (isListeningVoice) 1.05f + micRmsLevel * 0.06f else 1f,
                    label = "pip_scale"
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1A1F36),
                    border = BorderStroke(
                        width = if (isListeningVoice) 2.5.dp else 1.5.dp,
                        color = if (isListeningVoice) Color(0xFF22C55E) else Color(0xFF3BF0FF).copy(alpha = 0.7f)
                    ),
                    modifier = Modifier
                        .size(width = 82.dp, height = 110.dp)
                        .graphicsLayer {
                            scaleX = pipScale
                            scaleY = pipScale
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF2B3560), Color(0xFF161A2E)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isListeningVoice) Color(0xFF22C55E).copy(alpha = 0.35f)
                                        else Color.White.copy(alpha = 0.14f)
                                    )
                            ) {
                                Icon(
                                    imageVector = if (isListeningVoice) Icons.Rounded.Mic else Icons.Rounded.Person,
                                    contentDescription = "Sen",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = if (isListeningVoice) {
                                    if (isTr) "Konuşuyorsun" else "Listening"
                                } else {
                                    if (isTr) "Sen" else "You"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = null,
                            tint = if (isListeningVoice) Color(0xFF22C55E) else Color(0xFF3BF0FF),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(14.dp)
                        )
                    }
                }
            }

            // Bottom Live Spectrum + Captions + Type Sheet + Control Dock
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Live Voice / Speaking Audio Spectrum Visualizer driven by real PCM amplitude
                LiveAudioWaveformBar(
                    isHoppySpeaking = activeSpeechOrStream,
                    hoppyAmplitude = if (isSpeaking) speechAmplitude else 0f,
                    isUserSpeaking = isListeningVoice,
                    userRmsLevel = micRmsLevel,
                    wavePhase = wavePhase,
                    modifier = Modifier
                        .padding(bottom = 6.dp)
                        .testTag("call_audio_waveform")
                )

                // Live partial voice transcript banner while user speaks
                AnimatedVisibility(
                    visible = isListeningVoice,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xE6113924),
                        border = BorderStroke(1.dp, Color(0xFF22C55E)),
                        modifier = Modifier
                            .widthIn(max = 500.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = livePartialSpeech.ifBlank {
                                    val langTag = if (micInTargetLanguage) course.languageName else "Türkçe"
                                    if (isTr) "Dinleniyor ($langTag)... Şimdi konuş!" else "Listening ($langTag)... Speak now!"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Live Speech Caption Box (Liquid Glass)
                if (latestHoppyReply.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .liquidGlassCard(
                                isDark = true,
                                accent = haloColor,
                                shape = RoundedCornerShape(22.dp),
                                borderWidth = 1.25.dp
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = Color(0xFF3BF0FF),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = when {
                                            isSpeaking && isHumanVoiceActive -> "Gerçek Ses • ${selectedVoicePersona.voiceName} (${speedPreset.badge})"
                                            isSpeaking -> "Hoppy konuşuyor (${speedPreset.badge})..."
                                            else -> "Hoppy Öğretmen • ${selectedVoicePersona.voiceName}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF3BF0FF)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = latestHoppyReply,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    maxLines = 5,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (callAiState is GeminiHelpState.Idle || callAiState is GeminiHelpState.Error) {
                                IconButton(
                                    onClick = {
                                        if (isSpeaking) onStopSpeaking()
                                        else onSpeakText(latestHoppyReply, speedPreset.rate)
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = if (isSpeaking) "Sesi durdur" else "Tekrar dinle",
                                        tint = Color(0xFF3BF0FF)
                                    )
                                }
                            }
                        }
                    }
                }

                // Inline mic hint/status (if any) without blocking screen
                if (!micStatusNote.isNullOrBlank() && !showTypeDrawer) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xD92A1E05),
                        border = BorderStroke(1.dp, lingoColors.amberGold.copy(alpha = 0.7f)),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Text(
                            text = micStatusNote.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = lingoColors.amberGoldSoft,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                // Quick Spoken Prompts + Mic Language Toggle Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!course.languageCode.equals("tr", ignoreCase = true)) {
                        Surface(
                            onClick = { micInTargetLanguage = !micInTargetLanguage },
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFF1F2A44),
                            border = BorderStroke(1.dp, Color(0xFF3BF0FF).copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("call_mic_lang_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = "Mikrofon dili",
                                    tint = Color(0xFF3BF0FF),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (micInTargetLanguage) {
                                        "Mikrofon: ${course.badgeLabel}"
                                    } else {
                                        "Mikrofon: TR"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF3BF0FF)
                                )
                            }
                        }
                    }

                    val quickSay = listOf(
                        selectedTrack.starterPromptTr,
                        "Bana 1 soru sor ve cevabımı düzelt",
                        "Bugün yeni bir deyim öğret"
                    )
                    quickSay.forEach { chip ->
                        Surface(
                            onClick = { if (!isBusy) onSendPrompt(chip) },
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showTypeDrawer) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xF0141A21))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!micStatusNote.isNullOrBlank()) {
                            Text(
                                text = micStatusNote.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = lingoColors.amberGoldSoft
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = draftText,
                                onValueChange = { draftText = it },
                                placeholder = {
                                    Text(
                                        if (isTr) "Hoppy'ye yanıtını yaz..." else "Type your reply...",
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                },
                                singleLine = true,
                                enabled = !isBusy,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF3BF0FF),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.35f)
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        if (draftText.isNotBlank() && !isBusy) {
                                            onSendPrompt(draftText)
                                            draftText = ""
                                        }
                                    }
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = {
                                    if (draftText.isNotBlank() && !isBusy) {
                                        onSendPrompt(draftText)
                                        draftText = ""
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF3BF0FF),
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = "Gönder",
                                        tint = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Dark Snapchat-style Control Bar with Animated Mic & Centered Red Hang-Up
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = Color(0xFF182224),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 28.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mic Voice Speak Button with Sonar Ring when Active
                        Box(contentAlignment = Alignment.Center) {
                            if (isListeningVoice) {
                                Box(
                                    modifier = Modifier
                                        .size(66.dp)
                                        .graphicsLayer {
                                            val pulse = 1f + sonarRingA * 0.28f + micRmsLevel * 0.14f
                                            scaleX = pulse
                                            scaleY = pulse
                                            alpha = (1f - sonarRingA) * 0.7f
                                        }
                                        .clip(CircleShape)
                                        .background(Color(0xFF22C55E))
                                )
                            }
                            Surface(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        startVoiceRecognition()
                                    } else {
                                        runCatching {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }.onFailure {
                                            showTypeDrawer = true
                                            micStatusNote = if (isTr) {
                                                "Mikrofon izni istenemedi; aşağıdan yazabilirsin."
                                            } else {
                                                "Could not request mic permission; type below."
                                            }
                                        }
                                    }
                                },
                                shape = CircleShape,
                                color = if (isListeningVoice) Color(0xFF22C55E) else Color.White.copy(alpha = 0.14f),
                                border = if (isListeningVoice) BorderStroke(2.dp, Color.White) else null,
                                modifier = Modifier
                                    .size(54.dp)
                                    .testTag("call_mic_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isListeningVoice) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                                        contentDescription = if (isListeningVoice) "Dinlemeyi durdur" else "Konuş",
                                        tint = if (isListeningVoice) Color.Black else Color.White,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }
                        }

                        // Centered Red End Call Button
                        Surface(
                            onClick = onEndCall,
                            shape = CircleShape,
                            color = Color(0xFFFF4B4B),
                            modifier = Modifier
                                .size(62.dp)
                                .testTag("call_end_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.CallEnd,
                                    contentDescription = "Aramayı Bitir",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        // Toggle Type Sheet Button
                        Surface(
                            onClick = { showTypeDrawer = !showTypeDrawer },
                            shape = CircleShape,
                            color = if (showTypeDrawer) Color(0xFF3BF0FF) else Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("call_toggle_type_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubbleOutline,
                                    contentDescription = "Yazarak cevapla",
                                    tint = if (showTypeDrawer) Color.Black else Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveAudioWaveformBar(
    isHoppySpeaking: Boolean,
    hoppyAmplitude: Float,
    isUserSpeaking: Boolean,
    userRmsLevel: Float,
    wavePhase: Float,
    modifier: Modifier = Modifier
) {
    val activeColor = when {
        isUserSpeaking -> Color(0xFF4ADE80)
        isHoppySpeaking -> Color(0xFF3BF0FF)
        else -> Color.White.copy(alpha = 0.28f)
    }

    Row(
        modifier = modifier
            .height(26.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until 12) {
            val rawWave = 0.5f + 0.5f * sin(wavePhase + i * 0.65f)
            val hoppyBoost = if (hoppyAmplitude > 0.04f) (0.30f + hoppyAmplitude * 0.95f) else 1f
            val amplitude = when {
                isUserSpeaking -> (0.28f + 0.72f * rawWave * (0.45f + userRmsLevel * 0.85f)).coerceIn(0.2f, 1f)
                isHoppySpeaking -> (0.22f + 0.78f * rawWave * hoppyBoost).coerceIn(0.2f, 1f)
                else -> 0.18f
            }
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((18f * amplitude).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(activeColor)
            )
        }
    }
}

@Composable
private fun AnimatedEqCluster(
    phase: Float,
    color: Color,
    barCount: Int
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(48.dp)
    ) {
        for (i in 0 until barCount) {
            val h = 14f + 30f * (0.5f + 0.5f * sin(phase + i * 0.9f))
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Brush.verticalGradient(listOf(color, Color.Transparent)))
            )
        }
    }
}
