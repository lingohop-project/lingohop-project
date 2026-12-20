package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppUiStrings
import com.example.data.CourseData
import com.example.data.CourseUiStrings
import com.example.data.LessonData
import com.example.data.LessonIcon
import com.example.data.PlanTier
import com.example.data.UnitData
import com.example.data.UserProgress
import com.example.ui.LessonNodeStatus
import com.example.ui.theme.LocalLingoColors
import kotlinx.coroutines.launch

import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Storefront
import com.example.data.EnglishPlacementLevel
import com.example.ui.components.TactileButton
import com.example.ui.components.liquidGlassBackdrop
import com.example.ui.components.liquidGlassCard

@Composable
fun HomePathScreen(
    course: CourseData,
    courseUiStrings: CourseUiStrings,
    progress: UserProgress,
    appStrings: AppUiStrings,
    nickname: String,
    planTier: PlanTier,
    isGuestMode: Boolean = false,
    isOffline: Boolean = false,
    getLessonStatus: (LessonData) -> LessonNodeStatus,
    onStartStage: (LessonData) -> Unit,
    onOpenFlashcards: (UnitData) -> Unit,
    onOpenWordMatch: (UnitData) -> Unit,
    onRefillHearts: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenQuests: () -> Unit = {},
    onOpenPlacementPicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val totalStages = remember(course) { course.units.sumOf { it.lessons.size } }
    val completedStages = remember(course, progress.completedLessonIds) {
        course.units.flatMap { it.lessons }.count { it.id in progress.completedLessonIds }
    }
    val activeUnitAndLesson = remember(course, progress.completedLessonIds) {
        var found: Triple<Int, UnitData, LessonData>? = null
        course.units.forEachIndexed { uIdx, unit ->
            if (found == null) {
                val activeLesson = unit.lessons.firstOrNull { getLessonStatus(it) == LessonNodeStatus.ACTIVE }
                if (activeLesson != null) {
                    found = Triple(uIdx, unit, activeLesson)
                }
            }
        }
        found ?: course.units.firstOrNull()?.let { firstUnit ->
            firstUnit.lessons.firstOrNull()?.let { firstLesson -> Triple(0, firstUnit, firstLesson) }
        }
    }
    val placementLevel = remember(progress.englishPlacementLevel) {
        EnglishPlacementLevel.fromCode(progress.englishPlacementLevel)
    }
    val unitBannerIndices = remember(course) {
        var cursor = 2
        course.units.map { unit ->
            val index = cursor
            cursor += 1 + unit.lessons.size
            index
        }
    }

    val stepOffsets = remember {
        listOf(0.dp, 46.dp, 68.dp, 38.dp, -16.dp, -54.dp, -36.dp, 12.dp)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .liquidGlassBackdrop(
                baseColor = MaterialTheme.colorScheme.background,
                primaryOrb = lingoColors.amberGold,
                secondaryOrb = lingoColors.indigo,
                tertiaryOrb = lingoColors.skyCyan,
                isDark = lingoColors.isDark
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopStatusBar(
                course = course,
                progress = progress,
                onOpenLanguagePicker = onOpenLanguagePicker,
                onRefillHearts = {
                    onRefillHearts()
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Kalpler ${UserProgress.MAX_HEARTS}/${UserProgress.MAX_HEARTS} olarak yenilendi!")
                    }
                },
                onToggleSound = onToggleSound
            )

            if (isOffline) {
                Surface(
                    color = lingoColors.amberGoldSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_offline_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = "Çevrimdışı",
                            tint = lingoColors.amberGoldDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Çevrimdışı mod • Derslere devam edebilirsin, ses ve senkronizasyon bağlantı gelince yenilenir.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF4A3200)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 14.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "curriculum_header") {
                        CurriculumOverviewCard(
                            appStrings = appStrings,
                            courseName = course.languageName,
                            nickname = nickname,
                            planTier = planTier,
                            placementLevel = placementLevel,
                            isGuestMode = isGuestMode,
                            completedStages = completedStages,
                            totalStages = totalStages,
                            onOpenPlacementPicker = onOpenPlacementPicker,
                            onOpenStore = onOpenStore
                        )
                    }

                    item(key = "unit_jump_strip") {
                        UnitQuickJumpStrip(
                            units = course.units,
                            activeUnitIndex = activeUnitAndLesson?.first ?: 0,
                            totalStages = totalStages,
                            progress = progress,
                            onJumpToUnit = { unitIdx ->
                                val rawTarget = unitBannerIndices.getOrNull(unitIdx) ?: return@UnitQuickJumpStrip
                                val maxIndex = (course.units.sumOf { 1 + it.lessons.size } + 1).coerceAtLeast(0)
                                coroutineScope.launch {
                                    listState.animateScrollToItem(rawTarget.coerceIn(0, maxIndex))
                                }
                            }
                        )
                    }

                    course.units.forEachIndexed { unitIdx, unit ->
                        val (unitColor, unitShadow) = unitPaletteForIndex(unitIdx, lingoColors)

                        item(key = "banner_${unit.id}") {
                            UnitPathBanner(
                                unit = unit,
                                progress = progress,
                                accentColor = unitColor,
                                shadowColor = unitShadow,
                                stagePrefix = courseUiStrings.stageLabelPrefix,
                                flashcardsLabel = courseUiStrings.flashcardsButtonLabel,
                                matchLabel = courseUiStrings.matchPracticeButtonLabel,
                                onOpenFlashcards = { onOpenFlashcards(unit) },
                                onOpenWordMatch = { onOpenWordMatch(unit) }
                            )
                        }

                        unit.lessons.forEachIndexed { lessonIdx, lesson ->
                            val status = getLessonStatus(lesson)
                            val stars = progress.lessonStars[lesson.id] ?: 0
                            val horizontalOffset = stepOffsets[lessonIdx % stepOffsets.size]

                            item(key = "node_${lesson.id}") {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (lessonIdx > 0) {
                                        PathConnectorDots(
                                            color = if (status == LessonNodeStatus.LOCKED) {
                                                lingoColors.border.copy(alpha = 0.55f)
                                            } else {
                                                unitColor.copy(alpha = 0.65f)
                                            }
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }

                                    SteppedLevelNode(
                                        stageNumber = lessonIdx + 1,
                                        lesson = lesson,
                                        status = status,
                                        stars = stars,
                                        accentColor = unitColor,
                                        accentShadow = unitShadow,
                                        horizontalOffset = horizontalOffset,
                                        onClick = { onStartStage(lesson) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }
}

private fun unitPaletteForIndex(
    unitIndex: Int,
    lingoColors: com.example.ui.theme.LingoExtendedColors
): Pair<Color, Color> {
    return when (unitIndex % 6) {
        0 -> lingoColors.coral to lingoColors.coralDark
        1 -> lingoColors.emerald to lingoColors.emeraldDark
        2 -> lingoColors.indigo to lingoColors.indigoDark
        3 -> lingoColors.amberGold to lingoColors.amberGoldDark
        4 -> lingoColors.skyCyan to lingoColors.skyCyanDark
        else -> lingoColors.berryRose to lingoColors.berryRoseDark
    }
}

@Composable
private fun CurriculumOverviewCard(
    appStrings: AppUiStrings,
    courseName: String,
    nickname: String,
    planTier: PlanTier,
    placementLevel: EnglishPlacementLevel,
    isGuestMode: Boolean,
    completedStages: Int,
    totalStages: Int,
    onOpenPlacementPicker: () -> Unit,
    onOpenStore: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val ratio = (completedStages.toFloat() / totalStages.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = lingoColors.navyDeep,
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.25.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.42f),
                        lingoColors.amberGold.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.12f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0E1226), Color(0xFF1A1F42), Color(0xFF131830))
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (nickname.isNotBlank()) "${appStrings.pathGreetingPrefix}, $nickname!" else courseName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFF8F1),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = courseName + if (isGuestMode) " • Misafir" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD6F5F1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.testTag("home_stage_progress_badge")
                        ) {
                            Text(
                                text = "$completedStages/$totalStages Seviye",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = lingoColors.amberGoldSoft,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Surface(
                    onClick = onOpenStore,
                    shape = RoundedCornerShape(12.dp),
                    color = when (planTier) {
                        PlanTier.PRO -> lingoColors.amberGold
                        PlanTier.PLUS -> lingoColors.indigo
                        PlanTier.FREE -> lingoColors.coral
                    },
                    modifier = Modifier.testTag("home_plan_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (planTier == PlanTier.PRO) Icons.Rounded.WorkspacePremium else Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = if (planTier == PlanTier.PRO) Color.Black else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when (planTier) {
                                PlanTier.PRO -> "PRO ∞"
                                PlanTier.PLUS -> "PLUS 10"
                                PlanTier.FREE -> "MAĞAZA"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (planTier == PlanTier.PRO) Color.Black else Color.White
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = ratio.coerceAtLeast(0.04f)
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(lingoColors.coral, lingoColors.amberGold, lingoColors.emerald)
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun UnitPathBanner(
    unit: UnitData,
    progress: UserProgress,
    accentColor: Color,
    shadowColor: Color,
    stagePrefix: String,
    flashcardsLabel: String,
    matchLabel: String,
    onOpenFlashcards: () -> Unit,
    onOpenWordMatch: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val completedCount = unit.lessons.count { it.id in progress.completedLessonIds }
    val earnedStars = unit.lessons.sumOf { progress.lessonStars[it.id] ?: 0 }
    val maxStars = unit.lessons.size * 3

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassCard(
                isDark = lingoColors.isDark,
                accent = accentColor,
                shape = RoundedCornerShape(22.dp),
                borderWidth = 1.35.dp
            )
            .testTag("unit_banner_${unit.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(accentColor.copy(alpha = 0.22f))
                            .border(1.dp, accentColor.copy(alpha = 0.50f), RoundedCornerShape(13.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = unit.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = unit.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.40f))
                ) {
                    Text(
                        text = "$completedCount/${unit.lessons.size}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (lingoColors.isDark) Color.White else accentColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BannerModeButton(
                    icon = Icons.Rounded.Style,
                    label = flashcardsLabel,
                    onClick = onOpenFlashcards,
                    accentColor = accentColor,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("unit_flashcards_${unit.id}")
                )
                BannerModeButton(
                    icon = Icons.Rounded.Extension,
                    label = matchLabel,
                    onClick = onOpenWordMatch,
                    accentColor = accentColor,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("unit_match_${unit.id}")
                )
            }
        }
    }
}

@Composable
private fun BannerModeButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    accentColor: Color = LocalLingoColors.current.indigo,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = accentColor.copy(alpha = if (lingoColors.isDark) 0.22f else 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (lingoColors.isDark) Color.White else accentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (lingoColors.isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PathConnectorDots(color: Color) {
    Canvas(
        modifier = Modifier
            .width(12.dp)
            .height(22.dp)
    ) {
        val radius = 2.8.dp.toPx()
        val cx = size.width / 2f
        drawCircle(color = color, radius = radius, center = Offset(cx, size.height * 0.22f))
        drawCircle(color = color, radius = radius, center = Offset(cx, size.height * 0.55f))
        drawCircle(color = color, radius = radius, center = Offset(cx, size.height * 0.88f))
    }
}

@Composable
private fun SteppedLevelNode(
    stageNumber: Int,
    lesson: LessonData,
    status: LessonNodeStatus,
    stars: Int,
    accentColor: Color,
    accentShadow: Color,
    horizontalOffset: Dp,
    onClick: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val lipHeight = 6.dp
    val lipPx = with(LocalDensity.current) { lipHeight.toPx() }
    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.85f),
        label = "node_press"
    )

    val pulseTransition = rememberInfiniteTransition(label = "active_node_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val nodeColor = when (status) {
        LessonNodeStatus.COMPLETED -> lingoColors.amberGold
        LessonNodeStatus.ACTIVE -> accentColor
        LessonNodeStatus.LOCKED -> lingoColors.disabledBg
    }
    val shadowColor = when (status) {
        LessonNodeStatus.COMPLETED -> lingoColors.amberGoldDark
        LessonNodeStatus.ACTIVE -> accentShadow
        LessonNodeStatus.LOCKED -> lingoColors.disabledShadow
    }
    val iconTint = when (status) {
        LessonNodeStatus.COMPLETED -> Color.White
        LessonNodeStatus.ACTIVE -> Color.White
        LessonNodeStatus.LOCKED -> lingoColors.disabledText
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.offset(x = horizontalOffset)
    ) {
        if (status == LessonNodeStatus.ACTIVE) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, accentColor),
                modifier = Modifier.padding(bottom = 2.dp)
            ) {
                Text(
                    text = "BAŞLA",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(92.dp)
        ) {
            if (status == LessonNodeStatus.ACTIVE) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .clip(CircleShape)
                        .border(3.dp, accentColor.copy(alpha = 0.35f), CircleShape)
                )
            }

            Box(
                modifier = Modifier
                    .size(width = 76.dp, height = 74.dp)
                    .padding(bottom = lipHeight)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { translationY = lipPx }
                        .clip(CircleShape)
                        .background(shadowColor)
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { translationY = pressProgress * lipPx }
                        .clip(CircleShape)
                        .background(nodeColor)
                        .border(
                            width = 3.dp,
                            color = if (status == LessonNodeStatus.ACTIVE) {
                                Color.White.copy(alpha = 0.55f)
                            } else {
                                Color.Transparent
                            },
                            shape = CircleShape
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(bounded = true),
                            role = Role.Button,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onClick()
                            }
                        )
                        .testTag("stage_node_${lesson.id}")
                ) {
                    Icon(
                        imageVector = when (status) {
                            LessonNodeStatus.LOCKED -> Icons.Rounded.Lock
                            LessonNodeStatus.COMPLETED -> Icons.Rounded.Check
                            LessonNodeStatus.ACTIVE -> mapLessonIcon(lesson.icon)
                        },
                        contentDescription = "Aşama $stageNumber: ${lesson.title}",
                        tint = iconTint,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        if (status == LessonNodeStatus.COMPLETED) {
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

        Box(
            modifier = Modifier
                .liquidGlassCard(
                    isDark = lingoColors.isDark,
                    accent = if (status == LessonNodeStatus.ACTIVE) accentColor else Color.White,
                    shape = RoundedCornerShape(11.dp),
                    borderWidth = if (status == LessonNodeStatus.ACTIVE) 1.35.dp else 0.9.dp
                )
        ) {
            Text(
                text = "$stageNumber. ${lesson.title}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (status == LessonNodeStatus.ACTIVE) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (status == LessonNodeStatus.LOCKED) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .widthIn(max = 185.dp)
                    .padding(horizontal = 11.dp, vertical = 5.dp)
            )
        }
    }
}

private fun mapLessonIcon(icon: LessonIcon): ImageVector {
    return when (icon) {
        LessonIcon.HAND_WAVE -> Icons.Rounded.WavingHand
        LessonIcon.PEOPLE -> Icons.Rounded.Groups
        LessonIcon.CHAT -> Icons.Rounded.ChatBubble
        LessonIcon.COFFEE -> Icons.Rounded.LocalCafe
        LessonIcon.CLOCK -> Icons.Rounded.Schedule
        LessonIcon.STAR -> Icons.Rounded.Star
        LessonIcon.BOOK -> Icons.Rounded.MenuBook
        LessonIcon.BOLT -> Icons.Rounded.Bolt
        LessonIcon.TROPHY -> Icons.Rounded.EmojiEvents
    }
}

@Composable
private fun UnitQuickJumpStrip(
    units: List<UnitData>,
    activeUnitIndex: Int,
    totalStages: Int,
    progress: UserProgress,
    onJumpToUnit: (Int) -> Unit
) {
    val lingoColors = LocalLingoColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Üniteye Hızlı Geçiş",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "${units.size} Ünite",
                style = MaterialTheme.typography.labelLarge,
                color = lingoColors.indigo
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(
                items = units,
                key = { _, unit -> unit.id }
            ) { idx, unit ->
                val (unitColor, _) = unitPaletteForIndex(idx, lingoColors)
                val isCurrentActive = idx == activeUnitIndex

                Box(
                    modifier = Modifier
                        .liquidGlassCard(
                            isDark = lingoColors.isDark,
                            accent = if (isCurrentActive) unitColor else Color.White,
                            shape = RoundedCornerShape(14.dp),
                            borderWidth = if (isCurrentActive) 1.6.dp else 1.dp
                        )
                        .clickable { onJumpToUnit(idx) }
                        .testTag("unit_jump_chip_${unit.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(unitColor)
                        )
                        Text(
                            text = "Ünite ${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TopStatusBar(
    course: CourseData,
    progress: UserProgress,
    onOpenLanguagePicker: () -> Unit,
    onRefillHearts: () -> Unit,
    onToggleSound: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val cdLang = stringResource(R.string.cd_language_badge)
    val cdStreak = stringResource(R.string.cd_streak_badge)
    val cdXp = stringResource(R.string.cd_xp_badge)
    val cdCoins = stringResource(R.string.cd_coins_badge)
    val cdHearts = stringResource(R.string.cd_hearts_badge)
    val cdSound = stringResource(R.string.cd_sound_toggle)
    val heartsText = buildString {
        append("${progress.hearts}/${UserProgress.MAX_HEARTS}")
        if (progress.heartMissProgress == 1 && progress.hearts > 0) {
            append("½")
        }
    }

    Surface(
        color = if (lingoColors.isDark) {
            Color(0xFF0C1226).copy(alpha = 0.72f)
        } else {
            Color.White.copy(alpha = 0.68f)
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onOpenLanguagePicker,
                    shape = RoundedCornerShape(10.dp),
                    color = lingoColors.selectedBg,
                    border = BorderStroke(1.5.dp, lingoColors.coral.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .testTag("language_badge")
                        .semantics { contentDescription = "$cdLang: ${course.languageName}" }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = course.flagEmoji,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${course.badgeLabel} ▾",
                            style = MaterialTheme.typography.labelMedium,
                            color = lingoColors.selectedText
                        )
                    }
                }

                StatusStatPill(
                    icon = Icons.Rounded.LocalFireDepartment,
                    iconTint = lingoColors.coral,
                    value = progress.dailyStreak.toString(),
                    textColor = lingoColors.coralDark,
                    contentDesc = "$cdStreak: ${progress.dailyStreak}",
                    testTag = "streak_pill"
                )

                StatusStatPill(
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = lingoColors.indigo,
                    value = "${progress.totalXp}",
                    textColor = lingoColors.indigoDark,
                    contentDesc = "$cdXp: ${progress.totalXp}",
                    testTag = "xp_pill"
                )

                StatusStatPill(
                    icon = Icons.Rounded.MonetizationOn,
                    iconTint = lingoColors.amberGold,
                    value = "${progress.goldCoins}",
                    textColor = lingoColors.amberGoldDark,
                    contentDesc = "$cdCoins: ${progress.goldCoins}",
                    testTag = "coins_pill"
                )

                StatusStatPill(
                    icon = Icons.Rounded.Favorite,
                    iconTint = lingoColors.coral,
                    value = heartsText,
                    textColor = lingoColors.coralDark,
                    contentDesc = "$cdHearts: ${progress.hearts} / ${UserProgress.MAX_HEARTS}",
                    testTag = "hearts_pill",
                    onClick = if (progress.hearts < UserProgress.MAX_HEARTS || progress.heartMissProgress > 0) {
                        onRefillHearts
                    } else {
                        null
                    }
                )

                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sound_toggle_button")
                ) {
                    Icon(
                        imageVector = if (progress.soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = cdSound,
                        tint = if (progress.soundEnabled) {
                            lingoColors.coral
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                lingoColors.amberGold.copy(alpha = 0.65f),
                                lingoColors.coral,
                                lingoColors.amberGold.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun StatusStatPill(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    textColor: Color,
    contentDesc: String,
    testTag: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 5.dp, vertical = 6.dp)
            .testTag(testTag)
            .semantics { contentDescription = contentDesc },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = textColor
        )
    }
}
