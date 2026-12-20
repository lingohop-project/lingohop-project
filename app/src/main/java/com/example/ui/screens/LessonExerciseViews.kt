package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CourseUiStrings
import com.example.data.FillInBlankExercise
import com.example.data.ListeningExercise
import com.example.data.ListeningMode
import com.example.data.MultipleChoiceExercise
import com.example.data.WordBankExercise
import com.example.ui.AnswerFeedback
import com.example.ui.LessonSessionState
import com.example.ui.TapMatchSessionState
import com.example.ui.components.TactileButton

@Composable
internal fun ArenaTapMatchView(
    tapMatchState: TapMatchSessionState?,
    tapMatchHint: String,
    enabled: Boolean,
    onSelectLeft: (String) -> Unit,
    onSelectRight: (String) -> Unit
) {
    if (tapMatchState == null) return

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = tapMatchHint,
            style = MaterialTheme.typography.bodyMedium,
            color = ArenaPalette.TextSecondary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                tapMatchState.shuffledLeft.forEach { pair ->
                    val isMatched = pair.id in tapMatchState.matchedIds
                    val isSelected = tapMatchState.selectedLeftId == pair.id
                    val isMismatch = tapMatchState.mismatchLeftId == pair.id

                    val bg = when {
                        isMatched -> ArenaPalette.EmeraldTintBg
                        isMismatch -> ArenaPalette.RoseTintBg
                        else -> ArenaPalette.LeftColumnBg
                    }
                    val border = when {
                        isMatched -> ArenaPalette.EmeraldNeon
                        isMismatch -> ArenaPalette.RoseNeon
                        else -> ArenaPalette.CyanAccent.copy(alpha = 0.35f)
                    }

                    ArenaTactileCard(
                        onClick = { onSelectLeft(pair.id) },
                        fillWidth = true,
                        enabled = enabled && !isMatched,
                        selected = isSelected && !isMatched,
                        containerColor = bg,
                        borderColor = border,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .graphicsLayer { alpha = if (isMatched) 0.55f else 1f }
                            .testTag("match_left_${pair.id}")
                    ) {
                        Text(
                            text = pair.promptWord,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ArenaPalette.TextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                tapMatchState.shuffledRight.forEach { pair ->
                    val isMatched = pair.id in tapMatchState.matchedIds
                    val isSelected = tapMatchState.selectedRightId == pair.id
                    val isMismatch = tapMatchState.mismatchRightId == pair.id

                    val bg = when {
                        isMatched -> ArenaPalette.EmeraldTintBg
                        isMismatch -> ArenaPalette.RoseTintBg
                        else -> ArenaPalette.RightColumnBg
                    }
                    val border = when {
                        isMatched -> ArenaPalette.EmeraldNeon
                        isMismatch -> ArenaPalette.RoseNeon
                        else -> ArenaPalette.VioletAccent.copy(alpha = 0.38f)
                    }

                    ArenaTactileCard(
                        onClick = { onSelectRight(pair.id) },
                        fillWidth = true,
                        enabled = enabled && !isMatched,
                        selected = isSelected && !isMatched,
                        selectedColor = ArenaPalette.VioletTintBg,
                        selectedBorderColor = ArenaPalette.VioletAccent,
                        containerColor = bg,
                        borderColor = border,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .graphicsLayer { alpha = if (isMatched) 0.55f else 1f }
                            .testTag("match_right_${pair.id}")
                    ) {
                        Text(
                            text = pair.matchMeaning,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ArenaPalette.TextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ArenaMultipleChoiceView(
    exercise: MultipleChoiceExercise,
    selectedIndex: Int?,
    eliminatedIndices: Set<Int>,
    feedback: AnswerFeedback?,
    onSelect: (Int) -> Unit,
    onSpeak: (String) -> Unit
) {
    val letters = listOf("A", "B", "C", "D")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (exercise.highlightedWord != null || exercise.audioText != null) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ArenaPalette.CardSurfaceAlt,
                border = BorderStroke(1.5.dp, ArenaPalette.CyanAccent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(ArenaPalette.CyanAccent)
                    )
                    Text(
                        text = exercise.highlightedWord ?: "Sesli İfade",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ArenaPalette.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (exercise.audioText != null) {
                        TactileButton(
                            onClick = { onSpeak(exercise.audioText) },
                            containerColor = ArenaPalette.CyanAccent,
                            shadowColor = ArenaPalette.CyanDeep,
                            contentColor = ArenaPalette.CanvasTop,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("mc_audio_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.cd_play_normal),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        exercise.options.forEachIndexed { index, option ->
            val isSelected = selectedIndex == index
            val isCorrectOption = index == exercise.correctIndex
            val isEliminated = index in eliminatedIndices

            val containerColor = when {
                feedback != null && isCorrectOption -> ArenaPalette.EmeraldTintBg
                feedback != null && isSelected && !feedback.isCorrect -> ArenaPalette.RoseTintBg
                isEliminated -> ArenaPalette.DisabledBg
                else -> ArenaPalette.CardSurface
            }
            val borderColor = when {
                feedback != null && isCorrectOption -> ArenaPalette.EmeraldNeon
                feedback != null && isSelected && !feedback.isCorrect -> ArenaPalette.RoseNeon
                else -> ArenaPalette.CardBorder
            }
            val shadowColor = when {
                feedback != null && isCorrectOption -> ArenaPalette.EmeraldDeep
                feedback != null && isSelected && !feedback.isCorrect -> ArenaPalette.RoseDeep
                else -> ArenaPalette.CardShadow
            }

            ArenaTactileCard(
                onClick = { onSelect(index) },
                fillWidth = true,
                enabled = feedback == null && !isEliminated,
                selected = isSelected && feedback == null,
                containerColor = containerColor,
                borderColor = borderColor,
                shadowColor = shadowColor,
                modifier = Modifier
                    .graphicsLayer { alpha = if (isEliminated && feedback == null) 0.35f else 1f }
                    .testTag("mc_option_$index")
            ) {
                val badgeBg = when {
                    feedback != null && isCorrectOption -> ArenaPalette.EmeraldNeon
                    feedback != null && isSelected && !feedback.isCorrect -> ArenaPalette.RoseNeon
                    isSelected && feedback == null -> ArenaPalette.CyanAccent
                    else -> ArenaPalette.CardSurfaceAlt
                }
                val badgeTextCol = when {
                    (feedback != null && (isCorrectOption || isSelected)) || (isSelected && feedback == null) ->
                        ArenaPalette.CanvasTop
                    else -> ArenaPalette.CyanAccent
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            feedback != null && isCorrectOption -> Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = ArenaPalette.CanvasTop,
                                modifier = Modifier.size(18.dp)
                            )
                            feedback != null && isSelected && !feedback.isCorrect -> Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = ArenaPalette.CanvasTop,
                                modifier = Modifier.size(18.dp)
                            )
                            else -> Text(
                                text = letters.getOrElse(index) { "${index + 1}" },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = badgeTextCol
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = option,
                    style = MaterialTheme.typography.titleMedium,
                    color = ArenaPalette.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ArenaWordBankView(
    exercise: WordBankExercise,
    session: LessonSessionState,
    tapHint: String,
    onToggleBankChip: (Int, String) -> Unit,
    onRemovePlacedChip: (Int) -> Unit,
    onSpeak: (String) -> Unit
) {
    val usedBankIndices = session.selectedWordChips.map { it.bankIndex }.toSet()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ArenaPalette.CardSurfaceAlt,
            border = BorderStroke(1.5.dp, ArenaPalette.VioletAccent.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (exercise.audioText != null) {
                    TactileButton(
                        onClick = { onSpeak(exercise.audioText) },
                        containerColor = ArenaPalette.CyanAccent,
                        shadowColor = ArenaPalette.CyanDeep,
                        contentColor = ArenaPalette.CanvasTop,
                        contentPadding = PaddingValues(10.dp),
                        modifier = Modifier.testTag("wordbank_audio_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_play_normal),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text(
                    text = exercise.sourcePrompt,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ArenaPalette.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ArenaPalette.CardWell,
            border = BorderStroke(
                width = 1.5.dp,
                color = if (session.selectedWordChips.isNotEmpty()) {
                    ArenaPalette.CyanAccent.copy(alpha = 0.55f)
                } else {
                    ArenaPalette.CardBorder
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 110.dp)
        ) {
            if (session.selectedWordChips.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 110.dp)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tapHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ArenaPalette.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                FlowRow(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    session.selectedWordChips.forEach { chip ->
                        ArenaTactileCard(
                            onClick = { onRemovePlacedChip(chip.bankIndex) },
                            enabled = session.feedback == null,
                            selected = true,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            cornerRadius = 14.dp,
                            modifier = Modifier.testTag("placed_chip_${chip.bankIndex}")
                        ) {
                            Text(
                                text = chip.text,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ArenaPalette.TextPrimary
                            )
                        }
                    }
                }
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            exercise.wordBank.forEachIndexed { bankIdx, word ->
                val isUsed = bankIdx in usedBankIndices
                if (isUsed) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ArenaPalette.CardWell)
                            .border(
                                BorderStroke(1.dp, ArenaPalette.CardBorder.copy(alpha = 0.5f)),
                                RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = word,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Transparent
                        )
                    }
                } else {
                    ArenaTactileCard(
                        onClick = { onToggleBankChip(bankIdx, word) },
                        enabled = session.feedback == null,
                        containerColor = ArenaPalette.CardSurfaceAlt,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        cornerRadius = 14.dp,
                        modifier = Modifier.testTag("bank_chip_$bankIdx")
                    ) {
                        Text(
                            text = word,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = ArenaPalette.TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ArenaFillInBlankView(
    exercise: FillInBlankExercise,
    typedAnswer: String,
    feedback: AnswerFeedback?,
    placeholder: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ArenaPalette.CardSurfaceAlt,
            border = BorderStroke(1.5.dp, ArenaPalette.CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val blankText = typedAnswer.ifBlank { "_______" }
                    Text(
                        text = buildAnnotatedString {
                            append(exercise.sentenceBefore)
                            withStyle(
                                SpanStyle(
                                    color = if (typedAnswer.isBlank()) ArenaPalette.AmberGlow else ArenaPalette.CyanAccent,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            ) {
                                append(blankText)
                            }
                            append(exercise.sentenceAfter)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = ArenaPalette.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (exercise.audioText != null) {
                        Spacer(modifier = Modifier.width(12.dp))
                        TactileButton(
                            onClick = { onSpeak(exercise.audioText) },
                            containerColor = ArenaPalette.CyanAccent,
                            shadowColor = ArenaPalette.CyanDeep,
                            contentColor = ArenaPalette.CanvasTop,
                            contentPadding = PaddingValues(10.dp),
                            modifier = Modifier.testTag("fill_audio_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.cd_play_normal),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (exercise.hint != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = ArenaPalette.AmberGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "İpucu: ${exercise.hint}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArenaPalette.TextSecondary
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = typedAnswer,
            onValueChange = onValueChange,
            enabled = feedback == null,
            singleLine = true,
            placeholder = { Text(placeholder, color = ArenaPalette.TextMuted) },
            textStyle = MaterialTheme.typography.titleLarge.copy(color = ArenaPalette.TextPrimary),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ArenaPalette.CyanAccent,
                unfocusedBorderColor = ArenaPalette.CardBorder,
                disabledBorderColor = ArenaPalette.CardBorder,
                focusedContainerColor = ArenaPalette.CardWell,
                unfocusedContainerColor = ArenaPalette.CardWell,
                disabledContainerColor = ArenaPalette.CardWell,
                focusedTextColor = ArenaPalette.TextPrimary,
                unfocusedTextColor = ArenaPalette.TextPrimary,
                cursorColor = ArenaPalette.CyanAccent
            ),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSubmit()
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fill_blank_input")
        )
    }
}

@Composable
internal fun ArenaListeningChallengeView(
    exercise: ListeningExercise,
    session: LessonSessionState,
    uiStrings: CourseUiStrings,
    isSpeaking: Boolean,
    onSelectChoice: (Int) -> Unit,
    onUpdateTypedAnswer: (String) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onSubmit: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ArenaPalette.CardSurfaceAlt,
            border = BorderStroke(1.5.dp, ArenaPalette.CyanAccent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TactileButton(
                    onClick = { onSpeak(exercise.audioText, false) },
                    containerColor = ArenaPalette.CyanAccent,
                    shadowColor = ArenaPalette.CyanDeep,
                    contentColor = ArenaPalette.CanvasTop,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("listen_normal_button"),
                    fillWidth = true
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_play_normal),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(uiStrings.listeningNormalLabel, fontWeight = FontWeight.ExtraBold)
                }

                TactileButton(
                    onClick = { onSpeak(exercise.audioText, true) },
                    containerColor = ArenaPalette.CardSurface,
                    shadowColor = ArenaPalette.CardShadow,
                    contentColor = ArenaPalette.AmberGlow,
                    borderColor = ArenaPalette.AmberGlow.copy(alpha = 0.55f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("listen_slow_button"),
                    fillWidth = true
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SlowMotionVideo,
                        contentDescription = stringResource(R.string.cd_play_slow),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(uiStrings.listeningSlowLabel)
                }
            }
        }

        when (exercise.mode) {
            ListeningMode.CHOICE -> {
                val letters = listOf("A", "B", "C", "D")
                exercise.options.forEachIndexed { index, option ->
                    val isSelected = session.selectedChoiceIndex == index
                    val isCorrectOption = option == exercise.correctAnswer
                    val isEliminated = index in session.eliminatedChoiceIndices
                    val feedback = session.feedback

                    val containerColor = when {
                        feedback != null && isCorrectOption -> ArenaPalette.EmeraldTintBg
                        feedback != null && isSelected && !feedback.isCorrect -> ArenaPalette.RoseTintBg
                        isEliminated -> ArenaPalette.DisabledBg
                        else -> ArenaPalette.CardSurface
                    }
                    val borderColor = when {
                        feedback != null && isCorrectOption -> ArenaPalette.EmeraldNeon
                        feedback != null && isSelected && !feedback.isCorrect -> ArenaPalette.RoseNeon
                        else -> ArenaPalette.CardBorder
                    }

                    ArenaTactileCard(
                        onClick = { onSelectChoice(index) },
                        fillWidth = true,
                        enabled = feedback == null && !isEliminated,
                        selected = isSelected && feedback == null,
                        containerColor = containerColor,
                        borderColor = borderColor,
                        modifier = Modifier
                            .graphicsLayer { alpha = if (isEliminated && feedback == null) 0.35f else 1f }
                            .testTag("listen_option_$index")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected && feedback == null) ArenaPalette.CyanAccent else ArenaPalette.CardSurfaceAlt,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = letters.getOrElse(index) { "${index + 1}" },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected && feedback == null) ArenaPalette.CanvasTop else ArenaPalette.CyanAccent
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = option,
                            style = MaterialTheme.typography.titleMedium,
                            color = ArenaPalette.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            ListeningMode.TYPE_WHAT_YOU_HEAR -> {
                if (exercise.hint != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = ArenaPalette.AmberGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "İpucu: ${exercise.hint}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArenaPalette.TextSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = session.typedAnswer,
                    onValueChange = onUpdateTypedAnswer,
                    enabled = session.feedback == null,
                    minLines = 2,
                    maxLines = 3,
                    placeholder = { Text(uiStrings.typeAnswerPlaceholder, color = ArenaPalette.TextMuted) },
                    textStyle = MaterialTheme.typography.titleMedium.copy(color = ArenaPalette.TextPrimary),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArenaPalette.CyanAccent,
                        unfocusedBorderColor = ArenaPalette.CardBorder,
                        focusedContainerColor = ArenaPalette.CardWell,
                        unfocusedContainerColor = ArenaPalette.CardWell,
                        focusedTextColor = ArenaPalette.TextPrimary,
                        unfocusedTextColor = ArenaPalette.TextPrimary,
                        cursorColor = ArenaPalette.CyanAccent
                    ),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            onSubmit()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("listen_type_input")
                )
            }
        }
    }
}
