package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CourseUiStrings
import com.example.data.Exercise
import com.example.data.FillInBlankExercise
import com.example.data.ListeningExercise
import com.example.data.MultipleChoiceExercise
import com.example.data.TapMatchExercise
import com.example.data.UserProgress
import com.example.data.WordBankExercise
import com.example.ui.LessonSessionState
import com.example.ui.components.TactileButton

@Composable
fun LessonPlayerScreen(
    session: LessonSessionState,
    uiStrings: CourseUiStrings,
    isSpeaking: Boolean,
    onExitLesson: () -> Unit,
    onSelectChoice: (Int) -> Unit,
    onToggleWordBankChip: (Int, String) -> Unit,
    onRemoveSelectedChip: (Int) -> Unit,
    onUpdateTypedAnswer: (String) -> Unit,
    onSelectTapMatchLeft: (String) -> Unit,
    onSelectTapMatchRight: (String) -> Unit,
    onSpeakText: (String, Boolean) -> Unit,
    onUseHint: () -> Unit,
    onCheckAnswer: () -> Unit,
    onContinue: () -> Unit
) {
    BackHandler {
        onExitLesson()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ArenaPalette.CanvasTop,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ArenaTopHudBar(
                lessonTitle = session.lesson.title,
                currentIndex = session.currentIndex,
                totalCount = session.totalExercises,
                hasFeedbackOnCurrent = session.feedback != null,
                heartsRemaining = session.heartsRemaining,
                heartMissProgress = session.heartMissProgress,
                currentCombo = session.currentCombo,
                onClose = onExitLesson
            )
        },
        bottomBar = {
            ArenaBottomFeedbackBar(
                session = session,
                uiStrings = uiStrings,
                onCheckAnswer = onCheckAnswer,
                onContinue = onContinue
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ArenaPalette.CanvasTop, ArenaPalette.CanvasBottom)
                    )
                )
                .drawBehind {
                    drawCircle(
                        color = ArenaPalette.CoralAccent.copy(alpha = 0.12f),
                        radius = size.width * 0.50f,
                        center = Offset(size.width * 0.92f, size.height * 0.08f)
                    )
                    drawCircle(
                        color = ArenaPalette.CyanAccent.copy(alpha = 0.08f),
                        radius = size.width * 0.44f,
                        center = Offset(size.width * 0.12f, size.height * 0.25f)
                    )
                    drawCircle(
                        color = ArenaPalette.EmeraldNeon.copy(alpha = 0.10f),
                        radius = size.width * 0.52f,
                        center = Offset(size.width * 0.08f, size.height * 0.78f)
                    )
                }
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedContent(
                targetState = session.currentExercise,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(180)) +
                        slideInVertically(animationSpec = tween(220)) { it / 12 })
                        .togetherWith(fadeOut(animationSpec = tween(140)))
                },
                label = "arena_exercise_transition",
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
            ) { exercise ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ArenaExercisePromptCard(
                        exercise = exercise,
                        sectionIndex = session.currentIndex + 1,
                        totalSections = session.totalExercises,
                        currentCombo = session.currentCombo,
                        canUseHint = session.feedback == null && !session.outOfHearts,
                        onUseHint = onUseHint
                    )

                    if (session.lastTapMatchWarning != null && session.feedback == null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (session.lastWrongLostHeart) ArenaPalette.RoseTintBg else ArenaPalette.AmberTintBg,
                            border = BorderStroke(
                                1.5.dp,
                                if (session.lastWrongLostHeart) ArenaPalette.RoseNeon else ArenaPalette.HeartCrackAmber
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tap_match_heart_warning")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HeartBroken,
                                    contentDescription = null,
                                    tint = if (session.lastWrongLostHeart) ArenaPalette.RoseNeon else ArenaPalette.HeartCrackAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = session.lastTapMatchWarning,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ArenaPalette.TextPrimary
                                )
                            }
                        }
                    }

                    if (session.hintMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ArenaPalette.AmberTintBg,
                            border = BorderStroke(1.5.dp, ArenaPalette.AmberGlow),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = ArenaPalette.AmberGlow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = session.hintMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ArenaPalette.AmberGlow
                                )
                            }
                        }
                    }

                    when (exercise) {
                        is MultipleChoiceExercise -> ArenaMultipleChoiceView(
                            exercise = exercise,
                            selectedIndex = session.selectedChoiceIndex,
                            eliminatedIndices = session.eliminatedChoiceIndices,
                            feedback = session.feedback,
                            onSelect = onSelectChoice,
                            onSpeak = { text -> onSpeakText(text, false) }
                        )

                        is WordBankExercise -> ArenaWordBankView(
                            exercise = exercise,
                            session = session,
                            tapHint = uiStrings.wordBankTapHint,
                            onToggleBankChip = onToggleWordBankChip,
                            onRemovePlacedChip = onRemoveSelectedChip,
                            onSpeak = { text -> onSpeakText(text, false) }
                        )

                        is FillInBlankExercise -> ArenaFillInBlankView(
                            exercise = exercise,
                            typedAnswer = session.typedAnswer,
                            feedback = session.feedback,
                            placeholder = uiStrings.typeAnswerPlaceholder,
                            onValueChange = onUpdateTypedAnswer,
                            onSubmit = onCheckAnswer,
                            onSpeak = { text -> onSpeakText(text, false) }
                        )

                        is ListeningExercise -> ArenaListeningChallengeView(
                            exercise = exercise,
                            session = session,
                            uiStrings = uiStrings,
                            isSpeaking = isSpeaking,
                            onSelectChoice = onSelectChoice,
                            onUpdateTypedAnswer = onUpdateTypedAnswer,
                            onSpeak = onSpeakText,
                            onSubmit = onCheckAnswer
                        )

                        is TapMatchExercise -> ArenaTapMatchView(
                            tapMatchState = session.tapMatchState,
                            tapMatchHint = uiStrings.tapMatchHint,
                            enabled = session.feedback == null && !session.outOfHearts,
                            onSelectLeft = onSelectTapMatchLeft,
                            onSelectRight = onSelectTapMatchRight
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ArenaTopHudBar(
    lessonTitle: String,
    currentIndex: Int,
    totalCount: Int,
    hasFeedbackOnCurrent: Boolean,
    heartsRemaining: Int,
    heartMissProgress: Int,
    currentCombo: Int,
    onClose: () -> Unit
) {
    val closeCd = stringResource(R.string.cd_close_lesson)
    val heartsCd = stringResource(R.string.cd_hearts_badge)
    val safeTotal = totalCount.coerceAtLeast(1)
    val activeStep = (currentIndex + 1).coerceAtMost(safeTotal)

    Surface(
        color = ArenaPalette.TopBarSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_lesson_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = closeCd,
                        tint = ArenaPalette.TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = lessonTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = ArenaPalette.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Bölüm $activeStep / $safeTotal • 2 hata = 1 kalp",
                        style = MaterialTheme.typography.labelSmall,
                        color = ArenaPalette.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AnimatedVisibility(
                    visible = currentCombo >= 2,
                    enter = scaleIn(tween(180)) + fadeIn(tween(160)),
                    exit = scaleOut(tween(140)) + fadeOut(tween(120))
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ArenaPalette.AmberTintBg,
                        border = BorderStroke(1.5.dp, ArenaPalette.AmberGlow)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Kombo",
                                tint = ArenaPalette.CoralAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "x$currentCombo",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = ArenaPalette.AmberGlow
                            )
                        }
                    }
                }

                // 5-Heart Cluster Pill with cracked half indicator on 1/2 mistake
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (heartsRemaining > 0) ArenaPalette.HeartPillBg else ArenaPalette.RoseTintBg,
                    border = BorderStroke(
                        1.5.dp,
                        when {
                            heartsRemaining <= 0 -> ArenaPalette.RoseNeon
                            heartMissProgress == 1 -> ArenaPalette.HeartCrackAmber
                            else -> ArenaPalette.HeartCrimson.copy(alpha = 0.65f)
                        }
                    ),
                    modifier = Modifier
                        .testTag("arena_hearts_pill")
                        .semantics {
                            contentDescription = "$heartsCd: $heartsRemaining / ${UserProgress.MAX_HEARTS}"
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        for (idx in 0 until UserProgress.MAX_HEARTS) {
                            val isFilled = idx < heartsRemaining
                            val isCracked = isFilled && idx == heartsRemaining - 1 && heartMissProgress == 1
                            Icon(
                                imageVector = when {
                                    isCracked -> Icons.Rounded.HeartBroken
                                    isFilled -> Icons.Rounded.Favorite
                                    else -> Icons.Rounded.FavoriteBorder
                                },
                                contentDescription = null,
                                tint = when {
                                    isCracked -> ArenaPalette.HeartCrackAmber
                                    isFilled -> ArenaPalette.HeartCrimson
                                    else -> ArenaPalette.HeartEmpty
                                },
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        if (heartMissProgress == 1 && heartsRemaining > 0) {
                            Spacer(modifier = Modifier.width(3.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ArenaPalette.HeartCrackAmber.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "1/2",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ArenaPalette.HeartCrackAmber,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Segmented Section Stepper Strip (12+ steps visible at a glance)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (stepIdx in 0 until safeTotal) {
                    val isDone = stepIdx < currentIndex || (stepIdx == currentIndex && hasFeedbackOnCurrent)
                    val isCurrent = stepIdx == currentIndex && !hasFeedbackOnCurrent
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isCurrent) 8.dp else 6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                when {
                                    isDone -> ArenaPalette.EmeraldNeon
                                    isCurrent -> ArenaPalette.AmberGlow
                                    else -> ArenaPalette.CardWell
                                }
                            )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(ArenaPalette.CardBorder)
            )
        }
    }
}

@Composable
private fun ArenaExercisePromptCard(
    exercise: Exercise,
    sectionIndex: Int,
    totalSections: Int,
    currentCombo: Int,
    canUseHint: Boolean,
    onUseHint: () -> Unit
) {
    val (badgeText, badgeColor, badgeBg) = when (exercise) {
        is MultipleChoiceExercise -> Triple("ÇOKTAN SEÇMELİ", ArenaPalette.CoralAccent, ArenaPalette.CoralTintBg)
        is WordBankExercise -> Triple("CÜMLE KUR", ArenaPalette.VioletAccent, ArenaPalette.VioletTintBg)
        is FillInBlankExercise -> Triple("BOŞLUK DOLDUR", ArenaPalette.AmberGlow, ArenaPalette.AmberTintBg)
        is ListeningExercise -> Triple("DİNLEME PRATİĞİ", ArenaPalette.CyanAccent, ArenaPalette.CyanSelectedBg)
        is TapMatchExercise -> Triple("EŞLEŞTİRME", ArenaPalette.EmeraldNeon, ArenaPalette.EmeraldTintBg)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ArenaPalette.CardSurface,
        border = BorderStroke(1.5.dp, badgeColor.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            badgeColor.copy(alpha = 0.14f),
                            ArenaPalette.CardSurface
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = badgeBg,
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ArenaPalette.CardWell,
                        border = BorderStroke(1.dp, ArenaPalette.CardBorder)
                    ) {
                        Text(
                            text = "BÖLÜM $sectionIndex/$totalSections",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ArenaPalette.CyanAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }

                    if (currentCombo >= 2) {
                        Text(
                            text = "+${currentCombo * 2} XP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = ArenaPalette.AmberGlow
                        )
                    }
                }

                if (canUseHint) {
                    Surface(
                        onClick = onUseHint,
                        shape = RoundedCornerShape(10.dp),
                        color = ArenaPalette.AmberTintBg,
                        border = BorderStroke(1.dp, ArenaPalette.AmberGlow),
                        modifier = Modifier.testTag("lesson_hint_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = "İpucu",
                                tint = ArenaPalette.AmberGlow,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "İpucu",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = ArenaPalette.AmberGlow
                            )
                        }
                    }
                }
            }

            Text(
                text = exercise.prompt,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = ArenaPalette.TextPrimary
            )
        }
    }
}

@Composable
private fun ArenaBottomFeedbackBar(
    session: LessonSessionState,
    uiStrings: CourseUiStrings,
    onCheckAnswer: () -> Unit,
    onContinue: () -> Unit
) {
    val feedback = session.feedback
    val isTapMatch = session.currentExercise is TapMatchExercise

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (feedback == null && !isTapMatch) {
            Surface(
                color = ArenaPalette.DockSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(ArenaPalette.CardBorder)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TactileButton(
                            onClick = onCheckAnswer,
                            enabled = session.canSubmitCheck,
                            fillWidth = true,
                            containerColor = ArenaPalette.CoralAccent,
                            shadowColor = ArenaPalette.CoralDeep,
                            contentColor = Color.White,
                            modifier = Modifier
                                .widthIn(max = 620.dp)
                                .testTag("check_answer_button")
                        ) {
                            Text(uiStrings.checkAnswerLabel, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = feedback != null,
            enter = slideInVertically(animationSpec = tween(220)) { it } + fadeIn(tween(180)),
            exit = slideOutVertically(animationSpec = tween(180)) { it } + fadeOut(tween(120))
        ) {
            if (feedback != null) {
                val bgColor = if (feedback.isCorrect) ArenaPalette.EmeraldTintBg else ArenaPalette.RoseTintBg
                val borderColor = if (feedback.isCorrect) ArenaPalette.EmeraldNeon else ArenaPalette.RoseNeon
                val accentColor = if (feedback.isCorrect) ArenaPalette.EmeraldNeon else ArenaPalette.RoseNeon
                val buttonColor = if (feedback.isCorrect) ArenaPalette.EmeraldNeon else ArenaPalette.RoseNeon
                val buttonShadow = if (feedback.isCorrect) ArenaPalette.EmeraldDeep else ArenaPalette.RoseDeep

                Surface(
                    color = bgColor,
                    border = BorderStroke(1.5.dp, borderColor.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 620.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (feedback.isCorrect) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.Error
                                    },
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = if (feedback.isCorrect) {
                                        uiStrings.correctBannerTitle
                                    } else {
                                        uiStrings.incorrectBannerTitle
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accentColor
                                )
                            }

                            if (!feedback.heartWarningText.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.Black.copy(alpha = 0.25f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (session.lastWrongLostHeart || session.outOfHearts) {
                                            ArenaPalette.HeartCrimson
                                        } else {
                                            ArenaPalette.HeartCrackAmber
                                        }
                                    ),
                                    modifier = Modifier.testTag("feedback_heart_warning")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (session.lastWrongLostHeart) {
                                                Icons.Rounded.HeartBroken
                                            } else {
                                                Icons.Rounded.Shield
                                            },
                                            contentDescription = null,
                                            tint = if (session.lastWrongLostHeart || session.outOfHearts) {
                                                ArenaPalette.HeartCrimson
                                            } else {
                                                ArenaPalette.HeartCrackAmber
                                            },
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = feedback.heartWarningText,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = ArenaPalette.TextPrimary
                                        )
                                    }
                                }
                            }

                            if (!feedback.isCorrect && feedback.correctAnswerText.isNotBlank()) {
                                Text(
                                    text = feedback.correctAnswerText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ArenaPalette.TextPrimary
                                )
                            }

                            Text(
                                text = feedback.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ArenaPalette.TextPrimary.copy(alpha = 0.9f)
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            TactileButton(
                                onClick = onContinue,
                                fillWidth = true,
                                containerColor = buttonColor,
                                shadowColor = buttonShadow,
                                contentColor = ArenaPalette.CanvasTop,
                                modifier = Modifier.testTag("continue_feedback_button")
                            ) {
                                Text(
                                    text = when {
                                        session.outOfHearts -> "ÖZETİ GÖR"
                                        session.isLastExercise -> uiStrings.finishLessonLabel
                                        else -> uiStrings.nextExerciseLabel
                                    },
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
