package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppUiStrings
import com.example.ui.HubSubTab
import com.example.ui.theme.LocalLingoColors
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.tanh

private data class HubSubTabSpec(
    val subTab: HubSubTab,
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String
)

/**
 * Apple iOS Liquid Glass capsule bar for the Community (HUB) sub-tabs:
 * Takım, Sıra, Forum, Yardım, Profil.
 * Matches [LingoLiquidGlassHotbar] with layered crystal glass, specular catchlights,
 * a sliding spring-animated magnifying droplet, and rubber-band drag physics tuned
 * for the dark navy top header.
 */
@Composable
fun LingoLiquidGlassHubSubTabBar(
    selectedSubTab: HubSubTab,
    appStrings: AppUiStrings,
    onSelectSubTab: (HubSubTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val specs = remember(appStrings, lingoColors) {
        listOf(
            HubSubTabSpec(
                subTab = HubSubTab.TEAMS,
                label = appStrings.navTeams,
                icon = Icons.Rounded.Groups,
                accent = lingoColors.emerald,
                testTag = "hub_subtab_teams"
            ),
            HubSubTabSpec(
                subTab = HubSubTab.LEADERBOARD,
                label = appStrings.navRanks,
                icon = Icons.Rounded.Leaderboard,
                accent = lingoColors.amberGoldDark,
                testTag = "hub_subtab_leaderboard"
            ),
            HubSubTabSpec(
                subTab = HubSubTab.FORUM,
                label = appStrings.navForum,
                icon = Icons.Rounded.Forum,
                accent = lingoColors.coral,
                testTag = "hub_subtab_forum"
            ),
            HubSubTabSpec(
                subTab = HubSubTab.HELP,
                label = appStrings.navHelp,
                icon = Icons.Rounded.SupportAgent,
                accent = lingoColors.skyCyan,
                testTag = "hub_subtab_help"
            ),
            HubSubTabSpec(
                subTab = HubSubTab.PROFILE,
                label = appStrings.navProfile,
                icon = Icons.Rounded.Person,
                accent = lingoColors.indigo,
                testTag = "hub_subtab_profile"
            )
        )
    }

    val activeIndex = specs.indexOfFirst { it.subTab == selectedSubTab }.coerceAtLeast(0)
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { mutableStateOf(false) }
    var pointerXFrac by remember { mutableFloatStateOf(0f) }
    var rawPullX by remember { mutableFloatStateOf(0f) }
    var rawPullY by remember { mutableFloatStateOf(0f) }
    var lastHapticIndex by remember { mutableIntStateOf(activeIndex) }

    val targetIndexFloat = if (isDragging) {
        (pointerXFrac * specs.size - 0.5f).coerceIn(0f, (specs.size - 1).toFloat())
    } else {
        activeIndex.toFloat()
    }

    val hoveredIndex = if (isDragging) {
        targetIndexFloat.roundToInt().coerceIn(0, specs.lastIndex)
    } else {
        activeIndex
    }
    val focusedSpec = specs[hoveredIndex]

    val animatedIndex by animateFloatAsState(
        targetValue = targetIndexFloat,
        animationSpec = if (isDragging) {
            spring(dampingRatio = 0.72f, stiffness = 750f)
        } else {
            spring(dampingRatio = 0.56f, stiffness = 360f)
        },
        label = "hub_glass_lens_index"
    )

    val targetOffsetX = if (isDragging) (tanh(rawPullX / 240f) * 16f) else 0f
    val targetOffsetY = if (isDragging) (tanh(rawPullY / 160f) * 10f) else 0f
    val pullMagnitude = abs(targetOffsetX) + abs(targetOffsetY)

    val rubberOffsetX by animateFloatAsState(
        targetValue = targetOffsetX,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = if (isDragging) 900f else 320f),
        label = "hub_glass_pull_x"
    )
    val rubberOffsetY by animateFloatAsState(
        targetValue = targetOffsetY,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = if (isDragging) 900f else 300f),
        label = "hub_glass_pull_y"
    )

    val targetScaleX = if (isDragging) {
        1f + (abs(targetOffsetX) / 260f).coerceAtMost(0.05f) - (abs(targetOffsetY) / 480f).coerceAtMost(0.02f)
    } else {
        1f
    }
    val targetScaleY = if (isDragging) {
        1f + (abs(targetOffsetY) / 180f).coerceAtMost(0.08f) + 0.02f
    } else {
        1f
    }
    val capsuleScaleX by animateFloatAsState(
        targetValue = targetScaleX,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = 360f),
        label = "hub_glass_scale_x"
    )
    val capsuleScaleY by animateFloatAsState(
        targetValue = targetScaleY,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = 360f),
        label = "hub_glass_scale_y"
    )
    val dropletLift by animateFloatAsState(
        targetValue = if (isDragging) 1.12f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f),
        label = "hub_glass_droplet_lift"
    )

    val capsuleShape = RoundedCornerShape(26.dp)
    val dropletShape = RoundedCornerShape(21.dp)

    val capsuleFillBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.16f),
            Color.White.copy(alpha = 0.07f),
            Color(0xFF283A5E).copy(alpha = 0.42f)
        )
    )
    val capsuleRimBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.52f),
            focusedSpec.accent.copy(alpha = 0.36f),
            Color.White.copy(alpha = 0.18f)
        )
    )

    Surface(
        color = lingoColors.navyDeep,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(specs) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                isDragging = true
                                rawPullX = 0f
                                rawPullY = 0f
                                val frac = (startOffset.x / barWidthPx).coerceIn(0f, 1f)
                                pointerXFrac = frac
                                val idx = (frac * specs.size).toInt().coerceIn(0, specs.lastIndex)
                                lastHapticIndex = idx
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                rawPullX += dragAmount.x
                                rawPullY += dragAmount.y
                                val frac = (change.position.x / barWidthPx).coerceIn(0f, 1f)
                                pointerXFrac = frac
                                val idx = (frac * specs.size).toInt().coerceIn(0, specs.lastIndex)
                                if (idx != lastHapticIndex) {
                                    lastHapticIndex = idx
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onDragEnd = {
                                val selectedIdx = (pointerXFrac * specs.size).toInt().coerceIn(0, specs.lastIndex)
                                isDragging = false
                                rawPullX = 0f
                                rawPullY = 0f
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSelectSubTab(specs[selectedIdx].subTab)
                            },
                            onDragCancel = {
                                isDragging = false
                                rawPullX = 0f
                                rawPullY = 0f
                            }
                        )
                    }
                    .graphicsLayer {
                        translationX = rubberOffsetX
                        translationY = rubberOffsetY
                        scaleX = capsuleScaleX
                        scaleY = capsuleScaleY
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                    }
                    .shadow(
                        elevation = if (isDragging) 16.dp else 10.dp,
                        shape = capsuleShape,
                        ambientColor = focusedSpec.accent.copy(alpha = 0.42f),
                        spotColor = Color.Black.copy(alpha = 0.45f)
                    )
                    .clip(capsuleShape)
                    .background(capsuleFillBrush)
                    .border(width = 1.25.dp, brush = capsuleRimBrush, shape = capsuleShape)
            ) {
                // Sliding accent glow + crisp top crystal specular catchlight
                Canvas(modifier = Modifier.matchParentSize()) {
                    if (size.width <= 1f || size.height <= 1f) return@Canvas
                    val lensCenterX = ((animatedIndex + 0.5f) / specs.size.toFloat()) * size.width
                    val glowRadius = (size.width * 0.24f).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                focusedSpec.accent.copy(alpha = if (isDragging) 0.34f else 0.20f),
                                Color.Transparent
                            ),
                            center = Offset(lensCenterX, size.height * 0.52f),
                            radius = glowRadius
                        ),
                        radius = glowRadius,
                        center = Offset(lensCenterX, size.height * 0.52f)
                    )

                    // Top edge crystal highlight sheen
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.10f),
                                Color.White.copy(alpha = 0.55f),
                                Color.White.copy(alpha = 0.10f)
                            )
                        ),
                        topLeft = Offset(16.dp.toPx(), 1.dp.toPx()),
                        size = Size(
                            width = (size.width - 32.dp.toPx()).coerceAtLeast(10f),
                            height = 1.6.dp.toPx()
                        ),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 5.dp, vertical = 4.dp)
                ) {
                    val slotWidth: Dp = maxWidth / specs.size.toFloat()
                    val lensWidth: Dp = (slotWidth - 3.dp).coerceAtLeast(48.dp)
                    val lensOffsetPx = with(density) { (slotWidth * animatedIndex + 1.5.dp).toPx().roundToInt() }

                    // Gelatinous Liquid Glass droplet pill behind the focused sub-tab
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(lensOffsetPx, 0) }
                            .width(lensWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                val horizontalDragStretch = if (isDragging) {
                                    1f + (abs(rawPullX) / 620f).coerceAtMost(0.12f)
                                } else {
                                    1f
                                }
                                scaleX = dropletLift * horizontalDragStretch
                                scaleY = dropletLift + (pullMagnitude / 340f).coerceAtMost(0.07f)
                            }
                            .shadow(
                                elevation = if (isDragging) 10.dp else 5.dp,
                                shape = dropletShape,
                                ambientColor = focusedSpec.accent.copy(alpha = 0.48f),
                                spotColor = focusedSpec.accent.copy(alpha = 0.40f)
                            )
                            .clip(dropletShape)
                            .background(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (isDragging) 0.32f else 0.24f),
                                        focusedSpec.accent.copy(alpha = if (isDragging) 0.46f else 0.36f),
                                        Color.White.copy(alpha = 0.10f)
                                    )
                                )
                            )
                            .border(
                                width = 1.2.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.78f),
                                        focusedSpec.accent.copy(alpha = if (isDragging) 0.85f else 0.58f)
                                    )
                                ),
                                shape = dropletShape
                            )
                    ) {
                        // Subtle inner specular highlight along top arc of the droplet
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (size.width <= 16f) return@Canvas
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.42f),
                                        Color.Transparent
                                    )
                                ),
                                topLeft = Offset(size.width * 0.18f, 2.dp.toPx()),
                                size = Size(size.width * 0.64f, 1.5.dp.toPx()),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        specs.forEachIndexed { idx, spec ->
                            val focused = idx == hoveredIndex
                            LiquidGlassHubSubTabItem(
                                spec = spec,
                                focused = focused,
                                isDragging = isDragging,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectSubTab(spec.subTab)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag(spec.testTag)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassHubSubTabItem(
    spec: HubSubTabSpec,
    focused: Boolean,
    isDragging: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val itemScale by animateFloatAsState(
        targetValue = when {
            focused && isDragging -> 1.18f
            focused -> 1.07f
            else -> 0.96f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 460f),
        label = "hub_glass_item_scale"
    )
    val iconTint by animateColorAsState(
        targetValue = if (focused) {
            lerp(spec.accent, Color.White, 0.42f)
        } else {
            Color.White.copy(alpha = 0.72f)
        },
        label = "hub_glass_item_icon_tint"
    )
    val labelColor by animateColorAsState(
        targetValue = if (focused) {
            Color.White
        } else {
            Color.White.copy(alpha = 0.70f)
        },
        label = "hub_glass_item_label_color"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .graphicsLayer {
                scaleX = itemScale
                scaleY = itemScale
            }
            .padding(horizontal = 2.dp, vertical = 2.dp)
    ) {
        Icon(
            imageVector = spec.icon,
            contentDescription = spec.label,
            tint = iconTint,
            modifier = Modifier.size(if (focused) 19.dp else 17.dp)
        )
        Text(
            text = spec.label,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = if (focused) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
