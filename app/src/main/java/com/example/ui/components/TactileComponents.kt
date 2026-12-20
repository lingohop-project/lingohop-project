package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalLingoColors

/**
 * Refined luxury tactile 3D button with subtle top specular sheen, metallic hairline rim,
 * and GPU-accelerated translationY press animation.
 */
@Composable
fun TactileButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = false,
    enabled: Boolean = true,
    containerColor: Color = LocalLingoColors.current.royalBlue,
    shadowColor: Color = LocalLingoColors.current.royalBlueDark,
    contentColor: Color = Color.White,
    borderColor: Color? = null,
    lipHeight: Dp = 3.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val effectiveBg = if (enabled) containerColor else lingoColors.disabledBg
    val effectiveShadow = if (enabled) shadowColor else lingoColors.disabledShadow
    val effectiveContent = if (enabled) contentColor else lingoColors.disabledText

    val lipPx = with(LocalDensity.current) { lipHeight.toPx() }
    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1f else 0f,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.85f),
        label = "tactile_press"
    )

    val sheenBrush = remember(effectiveBg, enabled) {
        if (enabled) {
            Brush.verticalGradient(
                colors = listOf(
                    lerp(effectiveBg, Color.White, 0.14f),
                    effectiveBg,
                    lerp(effectiveBg, Color.Black, 0.06f)
                )
            )
        } else {
            Brush.verticalGradient(listOf(effectiveBg, effectiveBg))
        }
    }

    val topRimBrush = remember(borderColor, effectiveBg, enabled) {
        if (borderColor != null) {
            Brush.verticalGradient(listOf(borderColor, borderColor))
        } else if (enabled) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.06f),
                    Color.Transparent
                )
            )
        } else {
            Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
        }
    }

    Box(
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(bottom = lipHeight)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { translationY = lipPx }
                .clip(shape)
                .background(effectiveShadow)
        )

        Row(
            modifier = Modifier
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .graphicsLayer { translationY = pressProgress * lipPx }
                .clip(shape)
                .background(sheenBrush)
                .border(
                    width = if (borderColor != null) 1.6.dp else 1.dp,
                    brush = topRimBrush,
                    shape = shape
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(color = effectiveContent.copy(alpha = 0.18f)),
                    role = Role.Button,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                )
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides effectiveContent) {
                ProvideTextStyle(value = MaterialTheme.typography.labelLarge) {
                    content()
                }
            }
        }
    }
}

/**
 * Refined luxury tactile 3D surface card/chip for choices, quiz answers, and word banks.
 */
@Composable
fun TactileSurfaceCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = false,
    enabled: Boolean = true,
    selected: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    selectedContainerColor: Color = LocalLingoColors.current.selectedBg,
    borderColor: Color = LocalLingoColors.current.border,
    selectedBorderColor: Color = LocalLingoColors.current.selectedBorder,
    lipHeight: Dp = 2.5.dp,
    shape: Shape = RoundedCornerShape(18.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable RowScope.() -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val effectiveBg = if (selected) selectedContainerColor else containerColor
    val effectiveBorder = if (selected) selectedBorderColor else borderColor
    val lipPx = with(LocalDensity.current) { lipHeight.toPx() }
    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1f else 0f,
        animationSpec = spring(stiffness = 900f, dampingRatio = 0.85f),
        label = "card_press"
    )

    val surfaceSheen = remember(effectiveBg, selected, lingoColors.isDark) {
        if (lingoColors.isDark) {
            Brush.verticalGradient(
                listOf(
                    lerp(effectiveBg, Color.White, if (selected) 0.10f else 0.05f),
                    effectiveBg
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    lerp(effectiveBg, Color.White, 0.35f),
                    effectiveBg
                )
            )
        }
    }

    Box(
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(bottom = lipHeight)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { translationY = lipPx }
                .clip(shape)
                .background(effectiveBorder.copy(alpha = if (selected) 0.92f else 0.72f))
        )

        Row(
            modifier = Modifier
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .graphicsLayer { translationY = pressProgress * lipPx }
                .clip(shape)
                .background(surfaceSheen)
                .border(BorderStroke(if (selected) 1.8.dp else 1.25.dp, effectiveBorder), shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(),
                    role = Role.Button,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                )
                .padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = horizontalArrangement
        ) {
            content()
        }
    }
}
