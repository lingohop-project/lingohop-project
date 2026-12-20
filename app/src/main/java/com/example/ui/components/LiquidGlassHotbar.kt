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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.MainTab
import com.example.ui.theme.LocalLingoColors
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.tanh

private data class HotbarTabSpec(
    val tab: MainTab,
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String
)

/**
 * Apple iOS Liquid Glass floating navigation dock:
 * - Multi-layer translucent crystal capsule with specular rim catchlights
 * - Gelatinous magnifying droplet pill behind the active/dragged tab
 * - Interactive rubber-band pull & slide physics when pulled horizontally or vertically
 */
@Composable
fun LingoLiquidGlassHotbar(
    activeTab: MainTab,
    appStrings: AppUiStrings,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val tabs = remember(appStrings, lingoColors) {
        listOf(
            HotbarTabSpec(
                tab = MainTab.LEARN,
                label = appStrings.navLearn,
                icon = Icons.Rounded.Route,
                accent = lingoColors.coral,
                testTag = "nav_tab_learn"
            ),
            HotbarTabSpec(
                tab = MainTab.QUESTS,
                label = appStrings.navQuests,
                icon = Icons.Rounded.CardGiftcard,
                accent = lingoColors.amberGoldDark,
                testTag = "nav_tab_quests"
            ),
            HotbarTabSpec(
                tab = MainTab.MASCOT,
                label = appStrings.navMascot,
                icon = Icons.Rounded.School,
                accent = Color(0xFF00B4D8),
                testTag = "nav_tab_mascot"
            ),
            HotbarTabSpec(
                tab = MainTab.STORE,
                label = appStrings.navStore,
                icon = Icons.Rounded.Storefront,
                accent = lingoColors.emerald,
                testTag = "nav_tab_store"
            ),
            HotbarTabSpec(
                tab = MainTab.HUB,
                label = appStrings.navHub,
                icon = Icons.Rounded.Groups,
                accent = lingoColors.indigo,
                testTag = "nav_tab_hub"
            )
        )
    }

    val activeIndex = tabs.indexOfFirst { it.tab == activeTab }.coerceAtLeast(0)
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { mutableStateOf(false) }
    var pointerXFrac by remember { mutableFloatStateOf(0f) }
    var rawPullX by remember { mutableFloatStateOf(0f) }
    var rawPullY by remember { mutableFloatStateOf(0f) }
    var lastHapticIndex by remember { mutableIntStateOf(activeIndex) }

    val targetIndexFloat = if (isDragging) {
        (pointerXFrac * tabs.size - 0.5f).coerceIn(0f, (tabs.size - 1).toFloat())
    } else {
        activeIndex.toFloat()
    }

    val hoveredIndex = if (isDragging) {
        targetIndexFloat.roundToInt().coerceIn(0, tabs.lastIndex)
    } else {
        activeIndex
    }
    val focusedSpec = tabs[hoveredIndex]

    val animatedIndex by animateFloatAsState(
        targetValue = targetIndexFloat,
        animationSpec = if (isDragging) {
            spring(dampingRatio = 0.72f, stiffness = 750f)
        } else {
            spring(dampingRatio = 0.56f, stiffness = 360f)
        },
        label = "liquid_glass_lens_index"
    )

    // Apple rubber-band stretch response on dock pull
    val targetOffsetX = if (isDragging) (tanh(rawPullX / 240f) * 20f) else 0f
    val targetOffsetY = if (isDragging) (tanh(rawPullY / 160f) * 24f) else 0f
    val pullMagnitude = abs(targetOffsetX) + abs(targetOffsetY)

    val rubberOffsetX by animateFloatAsState(
        targetValue = targetOffsetX,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = if (isDragging) 900f else 320f),
        label = "liquid_glass_pull_x"
    )
    val rubberOffsetY by animateFloatAsState(
        targetValue = targetOffsetY,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = if (isDragging) 900f else 300f),
        label = "liquid_glass_pull_y"
    )

    // Squish & stretch along horizontal/vertical pull axis (Apple fluid deform)
    val targetScaleX = if (isDragging) {
        1f + (abs(targetOffsetX) / 260f).coerceAtMost(0.06f) - (abs(targetOffsetY) / 480f).coerceAtMost(0.025f)
    } else {
        1f
    }
    val targetScaleY = if (isDragging) {
        1f + (abs(targetOffsetY) / 180f).coerceAtMost(0.095f) + 0.025f
    } else {
        1f
    }
    val dockScaleX by animateFloatAsState(
        targetValue = targetScaleX,
        animationSpec = spring(dampingRatio = 0.50f, stiffness = 360f),
        label = "liquid_glass_scale_x"
    )
    val dockScaleY by animateFloatAsState(
        targetValue = targetScaleY,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = 360f),
        label = "liquid_glass_scale_y"
    )

    val dropletLift by animateFloatAsState(
        targetValue = if (isDragging) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f),
        label = "liquid_glass_droplet_lift"
    )

    val dockShape = RoundedCornerShape(32.dp)
    val isDark = lingoColors.isDark

    val dockFillBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF283A5E).copy(alpha = 0.78f),
                Color(0xFF131D34).copy(alpha = 0.84f),
                Color(0xFF1D2D4E).copy(alpha = 0.88f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.88f),
                Color(0xFFEAF3FF).copy(alpha = 0.78f),
                Color(0xFFDAE9FF).copy(alpha = 0.84f)
            )
        )
    }

    val dockRimBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.52f),
                focusedSpec.accent.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.20f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.96f),
                focusedSpec.accent.copy(alpha = 0.38f),
                Color(0xFF9EC5FF).copy(alpha = 0.55f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .onSizeChanged { barWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(tabs) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            isDragging = true
                            rawPullX = 0f
                            rawPullY = 0f
                            val frac = (startOffset.x / barWidthPx).coerceIn(0f, 1f)
                            pointerXFrac = frac
                            val idx = (frac * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
                            lastHapticIndex = idx
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            rawPullX += dragAmount.x
                            rawPullY += dragAmount.y
                            val frac = (change.position.x / barWidthPx).coerceIn(0f, 1f)
                            pointerXFrac = frac
                            val idx = (frac * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
                            if (idx != lastHapticIndex) {
                                lastHapticIndex = idx
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = {
                            val selectedIdx = (pointerXFrac * tabs.size).toInt().coerceIn(0, tabs.lastIndex)
                            isDragging = false
                            rawPullX = 0f
                            rawPullY = 0f
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSelectTab(tabs[selectedIdx].tab)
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
                    scaleX = dockScaleX
                    scaleY = dockScaleY
                    transformOrigin = TransformOrigin(0.5f, 0.75f)
                }
                .shadow(
                    elevation = if (isDragging) 22.dp else 14.dp,
                    shape = dockShape,
                    ambientColor = focusedSpec.accent.copy(alpha = 0.42f),
                    spotColor = Color(0xFF0A162E).copy(alpha = 0.45f)
                )
                .clip(dockShape)
                .background(dockFillBrush)
                .border(width = 1.4.dp, brush = dockRimBrush, shape = dockShape)
        ) {
            // Refractive top glass highlight + sliding specular reflection sheen
            Canvas(modifier = Modifier.matchParentSize()) {
                if (size.width <= 1f || size.height <= 1f) return@Canvas
                val lensCenterX = ((animatedIndex + 0.5f) / tabs.size.toFloat()) * size.width
                val glowRadius = (size.width * 0.24f).coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            focusedSpec.accent.copy(alpha = if (isDragging) 0.28f else 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(lensCenterX, size.height * 0.52f),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = Offset(lensCenterX, size.height * 0.52f)
                )

                // Top crisp iOS specular edge sheen
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = if (isDark) 0.45f else 0.90f),
                            Color.White.copy(alpha = 0.14f)
                        )
                    ),
                    topLeft = Offset(18.dp.toPx(), 1.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(
                        width = (size.width - 36.dp.toPx()).coerceAtLeast(10f),
                        height = 2.dp.toPx()
                    ),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            ) {
                val slotWidth: Dp = maxWidth / tabs.size.toFloat()
                val lensWidth: Dp = (slotWidth - 4.dp).coerceAtLeast(48.dp)
                val lensOffsetPx = with(density) { (slotWidth * animatedIndex + 2.dp).toPx().roundToInt() }

                // Gelatinous Apple Liquid Glass Droplet Pill behind focused tab
                Box(
                    modifier = Modifier
                        .offset { IntOffset(lensOffsetPx, 0) }
                        .width(lensWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            val horizontalDragStretch = if (isDragging) {
                                1f + (abs(rawPullX) / 600f).coerceAtMost(0.14f)
                            } else {
                                1f
                            }
                            scaleX = dropletLift * horizontalDragStretch
                            scaleY = dropletLift + (pullMagnitude / 320f).coerceAtMost(0.08f)
                        }
                        .shadow(
                            elevation = if (isDragging) 12.dp else 6.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = focusedSpec.accent.copy(alpha = 0.4f),
                            spotColor = focusedSpec.accent.copy(alpha = 0.35f)
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                if (isDark) {
                                    listOf(
                                        Color.White.copy(alpha = if (isDragging) 0.28f else 0.20f),
                                        focusedSpec.accent.copy(alpha = if (isDragging) 0.34f else 0.24f),
                                        Color.White.copy(alpha = 0.08f)
                                    )
                                } else {
                                    listOf(
                                        Color.White.copy(alpha = if (isDragging) 0.98f else 0.92f),
                                        focusedSpec.accent.copy(alpha = if (isDragging) 0.20f else 0.14f),
                                        Color.White.copy(alpha = 0.72f)
                                    )
                                }
                            )
                        )
                        .border(
                            width = 1.25.dp,
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (isDark) 0.65f else 0.98f),
                                    focusedSpec.accent.copy(alpha = if (isDragging) 0.75f else 0.45f)
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { idx, spec ->
                        val focused = idx == hoveredIndex
                        LiquidGlassHotbarItem(
                            spec = spec,
                            focused = focused,
                            isDragging = isDragging,
                            isDark = isDark,
                            onClick = { onSelectTab(spec.tab) },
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

@Composable
private fun LiquidGlassHotbarItem(
    spec: HotbarTabSpec,
    focused: Boolean,
    isDragging: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconScale by animateFloatAsState(
        targetValue = when {
            focused && isDragging -> 1.24f
            focused -> 1.12f
            else -> 0.96f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 460f),
        label = "glass_item_scale"
    )
    val tintColor by animateColorAsState(
        targetValue = when {
            focused -> spec.accent
            isDark -> Color.White.copy(alpha = 0.72f)
            else -> Color(0xFF334155)
        },
        label = "glass_item_tint"
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            focused && isDark -> Color.White
            focused && !isDark -> Color(0xFF0F172A)
            isDark -> Color.White.copy(alpha = 0.68f)
            else -> Color(0xFF475569)
        },
        label = "glass_label_color"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .graphicsLayer {
                scaleX = iconScale
                scaleY = iconScale
            }
            .padding(horizontal = 2.dp, vertical = 2.dp)
    ) {
        Icon(
            imageVector = spec.icon,
            contentDescription = spec.label,
            tint = tintColor,
            modifier = Modifier.size(if (focused) 22.dp else 20.dp)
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
