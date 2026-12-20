package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CourseUiStrings
import com.example.data.LessonData
import com.example.data.UnitAccent
import com.example.data.UnitData
import com.example.data.UserProgress
import com.example.ui.LessonNodeStatus
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.theme.LocalLingoColors
import kotlinx.coroutines.launch

@Composable
fun StageGridScreen(
    unit: UnitData,
    uiStrings: CourseUiStrings,
    progress: UserProgress,
    getLessonStatus: (LessonData) -> LessonNodeStatus,
    onBack: () -> Unit,
    onStartStage: (LessonData) -> Unit,
    onOpenFlashcards: (UnitData) -> Unit,
    onOpenWordMatch: (UnitData) -> Unit
) {
    BackHandler {
        onBack()
    }

    val lingoColors = LocalLingoColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val accentColor = when (unit.accent) {
        UnitAccent.ROYAL_BLUE -> lingoColors.royalBlue
        UnitAccent.INDIGO -> lingoColors.indigo
        UnitAccent.TEAL -> lingoColors.teal
    }
    val accentShadow = when (unit.accent) {
        UnitAccent.ROYAL_BLUE -> lingoColors.royalBlueDark
        UnitAccent.INDIGO -> lingoColors.indigoDark
        UnitAccent.TEAL -> lingoColors.tealDark
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("stage_grid_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_unit_back),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Column {
                                Text(
                                    text = unit.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = unit.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = lingoColors.coral.copy(alpha = 0.14f),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = lingoColors.coral,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${progress.hearts}/${UserProgress.MAX_HEARTS}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = lingoColors.coralDark
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .background(lingoColors.border)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick Study Modes: Flashcards & Tap-to-Match
                item(span = { GridItemSpan(3) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TactileButton(
                            onClick = { onOpenFlashcards(unit) },
                            containerColor = accentColor,
                            shadowColor = accentShadow,
                            fillWidth = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_flashcards_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Style,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(uiStrings.flashcardsButtonLabel)
                        }

                        TactileButton(
                            onClick = { onOpenWordMatch(unit) },
                            containerColor = lingoColors.amberGold,
                            shadowColor = lingoColors.amberGoldDark,
                            fillWidth = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_word_match_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Extension,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(uiStrings.matchPracticeButtonLabel)
                        }
                    }
                }

                item(span = { GridItemSpan(3) }) {
                    Text(
                        text = "${unit.title} ${uiStrings.stageGridTitleSuffix}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                itemsIndexed(
                    items = unit.lessons,
                    key = { _, lesson -> lesson.id }
                ) { index, lesson ->
                    val status = getLessonStatus(lesson)
                    val stars = progress.lessonStars[lesson.id] ?: 0
                    StageGridTile(
                        stageNumber = index + 1,
                        lesson = lesson,
                        status = status,
                        stars = stars,
                        accentColor = accentColor,
                        onClick = {
                            if (status == LessonNodeStatus.LOCKED) {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(uiStrings.lockedLabel)
                                }
                            } else {
                                onStartStage(lesson)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StageGridTile(
    stageNumber: Int,
    lesson: LessonData,
    status: LessonNodeStatus,
    stars: Int,
    accentColor: Color,
    onClick: () -> Unit
) {
    val lingoColors = LocalLingoColors.current

    val tileBg = when (status) {
        LessonNodeStatus.COMPLETED -> MaterialTheme.colorScheme.surface
        LessonNodeStatus.ACTIVE -> accentColor
        LessonNodeStatus.LOCKED -> lingoColors.disabledBg
    }
    val tileBorder = when (status) {
        LessonNodeStatus.COMPLETED -> lingoColors.amberGold
        LessonNodeStatus.ACTIVE -> accentColor
        LessonNodeStatus.LOCKED -> lingoColors.border
    }
    val numberColor = when (status) {
        LessonNodeStatus.COMPLETED -> MaterialTheme.colorScheme.onSurface
        LessonNodeStatus.ACTIVE -> Color.White
        LessonNodeStatus.LOCKED -> lingoColors.disabledText
    }

    TactileSurfaceCard(
        onClick = onClick,
        fillWidth = true,
        containerColor = tileBg,
        borderColor = tileBorder,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.testTag("stage_tile_${lesson.id}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            when (status) {
                LessonNodeStatus.LOCKED -> {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "${lesson.title} locked",
                        tint = lingoColors.disabledText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                LessonNodeStatus.ACTIVE -> {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Start ${lesson.title}",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                LessonNodeStatus.COMPLETED -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (s in 1..3) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (s <= stars) lingoColors.amberGold else lingoColors.border,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = "$stageNumber",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = numberColor
            )

            Text(
                text = lesson.title,
                style = MaterialTheme.typography.labelMedium,
                color = if (status == LessonNodeStatus.ACTIVE) {
                    Color.White.copy(alpha = 0.95f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
