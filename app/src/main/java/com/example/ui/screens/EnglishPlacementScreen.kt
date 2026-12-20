package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ai.GeminiPlacementEvaluation
import com.example.ai.PlacementAssessmentViewModel
import com.example.ai.PlacementEvalUiState
import com.example.ai.PlacementQuestionResponse
import com.example.ai.PlacementQuickTestBank
import com.example.data.EnglishPlacementLevel
import com.example.ui.components.TactileButton
import com.example.ui.components.liquidGlassBackdrop
import com.example.ui.components.liquidGlassCard
import com.example.ui.components.luxuryHeaderBackground
import com.example.ui.components.luxuryMetallicBorder
import com.example.ui.theme.LocalLingoColors

/**
 * Automatic AI-only English placement quiz wrapped in full Liquid Glass surfaces.
 * Users cannot manually choose or override their CEFR level; Gemini AI evaluates
 * the 6 answers and assigns the level automatically.
 */
@Composable
fun EnglishPlacementScreen(
    initialLevel: EnglishPlacementLevel = EnglishPlacementLevel.STARTER,
    allowDismiss: Boolean = false,
    onConfirmLevel: (EnglishPlacementLevel) -> Unit,
    onDismiss: () -> Unit = {}
) {
    val lingoColors = LocalLingoColors.current
    val assessmentViewModel: PlacementAssessmentViewModel = viewModel()
    val evalState by assessmentViewModel.evalState.collectAsStateWithLifecycle()

    val questions = remember { PlacementQuickTestBank.questions }
    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }
    var detectedLevel by remember(initialLevel) { mutableStateOf(initialLevel) }

    LaunchedEffect(evalState) {
        if (evalState is PlacementEvalUiState.Success) {
            detectedLevel = (evalState as PlacementEvalUiState.Success).evaluation.detectedLevel
        }
    }

    BackHandler(enabled = allowDismiss) {
        assessmentViewModel.resetEvaluation()
        onDismiss()
    }

    fun buildResponses(): List<PlacementQuestionResponse> {
        return questions.map { q ->
            val chosen = selectedAnswers[q.id] ?: q.unknownOptionIndex
            PlacementQuestionResponse(question = q, chosenIndex = chosen)
        }
    }

    fun retakeQuiz() {
        selectedAnswers.clear()
        currentIndex = 0
        assessmentViewModel.resetEvaluation()
    }

    val safeIndex = currentIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
    val currentQuestion = questions.getOrNull(safeIndex)
    val currentChoice = currentQuestion?.let { selectedAnswers[it.id] }
    val isLastQuestion = safeIndex >= questions.lastIndex

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .liquidGlassBackdrop(
                baseColor = MaterialTheme.colorScheme.background,
                primaryOrb = lingoColors.indigo,
                secondaryOrb = lingoColors.amberGold,
                tertiaryOrb = lingoColors.skyCyan,
                isDark = lingoColors.isDark
            ),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassCard(
                        isDark = lingoColors.isDark,
                        accent = lingoColors.indigo,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        borderWidth = 1.dp
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 580.dp)
                            .align(Alignment.CenterHorizontally)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (evalState) {
                            is PlacementEvalUiState.Idle -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (safeIndex > 0) {
                                        TactileButton(
                                            onClick = { currentIndex = (safeIndex - 1).coerceAtLeast(0) },
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            shadowColor = lingoColors.border,
                                            borderColor = lingoColors.border,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier
                                                .weight(0.32f)
                                                .testTag("placement_prev_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = "Geri",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    TactileButton(
                                        onClick = {
                                            if (!isLastQuestion) {
                                                currentIndex = safeIndex + 1
                                            } else {
                                                assessmentViewModel.evaluateTest(buildResponses())
                                            }
                                        },
                                        enabled = currentChoice != null,
                                        fillWidth = safeIndex == 0,
                                        containerColor = if (isLastQuestion) lingoColors.indigo else lingoColors.royalBlue,
                                        shadowColor = if (isLastQuestion) lingoColors.indigoDark else lingoColors.royalBlueDark,
                                        modifier = (if (safeIndex > 0) Modifier.weight(0.68f) else Modifier)
                                            .testTag("placement_next_or_analyze_button")
                                    ) {
                                        if (isLastQuestion) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("GEMİNİ İLE SEVİYEMİ BUL")
                                        } else {
                                            Text("SONRAKİ SORU (${safeIndex + 1}/${questions.size})")
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            is PlacementEvalUiState.Evaluating -> {
                                TactileButton(
                                    onClick = {},
                                    enabled = false,
                                    fillWidth = true,
                                    containerColor = lingoColors.indigo,
                                    shadowColor = lingoColors.indigoDark
                                ) {
                                    Text("GEMİNİ ANALİZ EDİYOR...")
                                }
                            }

                            is PlacementEvalUiState.Success -> {
                                TactileButton(
                                    onClick = {
                                        assessmentViewModel.resetEvaluation()
                                        onConfirmLevel(detectedLevel)
                                    },
                                    fillWidth = true,
                                    containerColor = lingoColors.emerald,
                                    shadowColor = lingoColors.emeraldDark,
                                    modifier = Modifier.testTag("confirm_placement_button")
                                ) {
                                    Text(
                                        text = if (detectedLevel == EnglishPlacementLevel.STARTER) {
                                            "SIFIRDAN BAŞLA"
                                        } else {
                                            "${detectedLevel.badge} SEVİYESİNDEN BAŞLA"
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            is PlacementEvalUiState.Error -> {
                                TactileButton(
                                    onClick = { assessmentViewModel.evaluateTest(buildResponses()) },
                                    fillWidth = true,
                                    containerColor = lingoColors.indigo,
                                    shadowColor = lingoColors.indigoDark,
                                    modifier = Modifier.testTag("placement_retry_gemini_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("TEKRAR GEMİNİ'YE GÖNDER")
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Liquid Glass Obsidian Header Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .luxuryHeaderBackground(accent = lingoColors.amberGold)
                        .luxuryMetallicBorder(
                            accent = lingoColors.amberGold,
                            width = 1.25.dp,
                            shape = RoundedCornerShape(24.dp),
                            topHighlightAlpha = 0.55f
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo_lingohop_clean),
                            contentDescription = "LingoHop Logosu",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF171A3D))
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = lingoColors.amberGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "OTOMATİK SEVİYE TESTİ • GEMİNİ AI",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = lingoColors.amberGoldSoft
                                )
                            }
                            Text(
                                text = "İngilizce seviyeni birlikte ölçelim",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "6 soruyu yanıtla; seviyen manuel seçim olmadan otomatik belirlensin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                        }
                        if (allowDismiss) {
                            IconButton(
                                onClick = {
                                    assessmentViewModel.resetEvaluation()
                                    onDismiss()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Kapat",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = evalState,
                    label = "placement_eval_phase"
                ) { state ->
                    when (state) {
                        is PlacementEvalUiState.Idle -> {
                            if (currentQuestion != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // Progress Indicator
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Soru ${safeIndex + 1} / ${questions.size}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .liquidGlassCard(
                                                        isDark = lingoColors.isDark,
                                                        accent = lingoColors.indigo,
                                                        shape = RoundedCornerShape(10.dp),
                                                        borderWidth = 1.dp
                                                    )
                                            ) {
                                                Text(
                                                    text = "Otomatik Analiz",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = lingoColors.indigo,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                        LinearProgressIndicator(
                                            progress = { (safeIndex + 1).toFloat() / questions.size.coerceAtLeast(1) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = lingoColors.indigo,
                                            trackColor = Color.White.copy(alpha = if (lingoColors.isDark) 0.14f else 0.55f)
                                        )
                                    }

                                    // Frosted Liquid Glass Question Card
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .liquidGlassCard(
                                                isDark = lingoColors.isDark,
                                                accent = lingoColors.indigo,
                                                shape = RoundedCornerShape(22.dp)
                                            )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = currentQuestion.promptTr,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = currentQuestion.englishQuestion,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    // Liquid Glass Answer Options
                                    currentQuestion.options.forEachIndexed { idx, optionText ->
                                        val isSelected = currentChoice == idx
                                        val isUnknown = idx == currentQuestion.unknownOptionIndex
                                        val optAccent = when {
                                            isSelected && isUnknown -> lingoColors.amberGold
                                            isSelected -> lingoColors.royalBlue
                                            else -> Color.White
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .liquidGlassCard(
                                                    isDark = lingoColors.isDark,
                                                    accent = optAccent,
                                                    shape = RoundedCornerShape(16.dp),
                                                    borderWidth = if (isSelected) 1.8.dp else 1.15.dp
                                                )
                                                .clickable {
                                                    selectedAnswers[currentQuestion.id] = idx
                                                }
                                                .testTag("placement_answer_option_$idx")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = when {
                                                        isSelected && isUnknown -> lingoColors.amberGold
                                                        isSelected -> lingoColors.royalBlue
                                                        else -> lingoColors.border.copy(alpha = if (lingoColors.isDark) 0.4f else 0.55f)
                                                    },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = if (isUnknown) "?" else "${'A' + idx}",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = optionText,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = "Seçili",
                                                        tint = if (isUnknown) lingoColors.amberGoldDark else lingoColors.royalBlue,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is PlacementEvalUiState.Evaluating -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassCard(
                                        isDark = lingoColors.isDark,
                                        accent = lingoColors.indigo,
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .testTag("placement_evaluating_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = lingoColors.indigo,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        text = "Gemini Yanıtlarını Analiz Ediyor...",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Yanıtların değerlendirilerek seviyene en uygun başlangıç noktası otomatik belirleniyor.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        is PlacementEvalUiState.Success -> {
                            PlacementGeminiSuccessCard(
                                evaluation = state.evaluation,
                                responses = buildResponses(),
                                onRetakeQuiz = { retakeQuiz() }
                            )
                        }

                        is PlacementEvalUiState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = lingoColors.wrongBg,
                                border = BorderStroke(1.5.dp, lingoColors.wrongBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("placement_error_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ErrorOutline,
                                            contentDescription = null,
                                            tint = lingoColors.wrongText
                                        )
                                        Text(
                                            text = "Gemini Bağlantısı Alınamadı",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = lingoColors.wrongText
                                        )
                                    }
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = lingoColors.wrongText
                                    )
                                    TextButton(onClick = { retakeQuiz() }) {
                                        Text("Testi Tekrar Çöz")
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun PlacementGeminiSuccessCard(
    evaluation: GeminiPlacementEvaluation,
    responses: List<PlacementQuestionResponse>,
    onRetakeQuiz: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val correctCount = responses.count { it.isCorrect }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .luxuryHeaderBackground(accent = lingoColors.amberGold)
                .luxuryMetallicBorder(
                    accent = lingoColors.amberGold,
                    width = 1.5.dp,
                    shape = RoundedCornerShape(24.dp),
                    topHighlightAlpha = 0.65f
                )
                .testTag("placement_gemini_result_card")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = lingoColors.amberGold,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = evaluation.detectedLevel.badge,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = null,
                                tint = lingoColors.amberGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "GEMİNİ ANALİZİ • %${evaluation.confidencePercent} GÜVEN",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = lingoColors.amberGoldSoft
                            )
                        }
                        Text(
                            text = evaluation.detectedLevel.titleTr,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Test Skoru: $correctCount / ${responses.size} Doğru",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                Text(
                    text = evaluation.rationaleTr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.94f)
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Güçlü Yön: ${evaluation.strengthsTr}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA7F3D0)
                        )
                        Text(
                            text = "Odak Alanı: ${evaluation.focusAreaTr}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFDE68A)
                        )
                    }
                }
            }
        }

        // Read-only automatic level lock card (no manual selection allowed)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassCard(
                    isDark = lingoColors.isDark,
                    accent = lingoColors.emerald,
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = lingoColors.emerald,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Seviyen test sonucuna göre otomatik kilitlendi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onRetakeQuiz,
                    modifier = Modifier.testTag("placement_retake_button")
                ) {
                    Text("Tekrar Çöz")
                }
            }
        }
    }
}
