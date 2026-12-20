package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * High-energy Arcade Studio Arena palette for the redesigned Question & Stage UI.
 */
object ArenaPalette {
    val CanvasTop = Color(0xFF0E1029)
    val CanvasBottom = Color(0xFF1A1742)
    val TopBarSurface = Color(0xFF131434)
    val DockSurface = Color(0xFF131434)

    val CardSurface = Color(0xFF211F4D)
    val CardSurfaceAlt = Color(0xFF2B2861)
    val CardWell = Color(0xFF121130)
    val CardBorder = Color(0xFF454087)
    val CardShadow = Color(0xFF09081D)

    val TextPrimary = Color(0xFFFFF8F1)
    val TextSecondary = Color(0xFFC5C0E2)
    val TextMuted = Color(0xFF8B86B2)

    val CoralAccent = Color(0xFFFF6B4A)
    val CoralDeep = Color(0xFFD94A2B)
    val CoralTintBg = Color(0xFF461D19)

    val HeartCrimson = Color(0xFFF43F5E)
    val HeartDeep = Color(0xFFBE123C)
    val HeartCrackAmber = Color(0xFFF59E0B)
    val HeartPillBg = Color(0xFF33142B)
    val HeartEmpty = Color(0xFF4A457A)

    val CyanAccent = Color(0xFF22D3EE)
    val CyanDeep = Color(0xFF0891B2)
    val CyanSelectedBg = Color(0xFF143A57)

    val VioletAccent = Color(0xFFA78BFA)
    val VioletDeep = Color(0xFF6D28D9)
    val VioletTintBg = Color(0xFF2E205E)

    val AmberGlow = Color(0xFFFBBF24)
    val AmberDeep = Color(0xFFB45309)
    val AmberTintBg = Color(0xFF3B280A)

    val EmeraldNeon = Color(0xFF2DD4BF)
    val EmeraldDeep = Color(0xFF0D9488)
    val EmeraldTintBg = Color(0xFF0B3B3A)

    val RoseNeon = Color(0xFFFB7185)
    val RoseDeep = Color(0xFFBE123C)
    val RoseTintBg = Color(0xFF471226)

    val LeftColumnBg = Color(0xFF193259)
    val RightColumnBg = Color(0xFF2F1D57)
    val DisabledBg = Color(0xFF181636)
}

@Composable
fun ArenaTactileCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    fillWidth: Boolean = false,
    containerColor: Color = ArenaPalette.CardSurface,
    selectedColor: Color = ArenaPalette.CoralTintBg,
    borderColor: Color = ArenaPalette.CardBorder,
    selectedBorderColor: Color = ArenaPalette.CoralAccent,
    shadowColor: Color = ArenaPalette.CardShadow,
    cornerRadius: Dp = 18.dp,
    lipHeight: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable RowScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val lipPx = with(LocalDensity.current) { lipHeight.toPx() }
    val pressFraction by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1f else 0f,
        animationSpec = spring(stiffness = 950f, dampingRatio = 0.85f),
        label = "arena_card_press"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val effectiveBg = if (selected) selectedColor else containerColor
    val effectiveBorder = if (selected) selectedBorderColor else borderColor
    val effectiveShadow = if (selected) ArenaPalette.CoralDeep else shadowColor

    Box(
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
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
                .graphicsLayer { translationY = pressFraction * lipPx }
                .clip(shape)
                .background(effectiveBg)
                .border(BorderStroke(if (selected) 2.dp else 1.5.dp, effectiveBorder), shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = ArenaPalette.CoralAccent),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                )
                .padding(contentPadding),
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides ArenaPalette.TextPrimary) {
                content()
            }
        }
    }
}
