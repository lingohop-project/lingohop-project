package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Rich layered obsidian-to-midnight header backdrop with a translucent crystal sheen,
 * luminous top-right accent bloom, and subtle specular catchlight.
 */
fun Modifier.luxuryHeaderBackground(
    accent: Color,
    deepBase: Color = Color(0xFF070A16),
    midBase: Color = Color(0xFF141C38)
): Modifier = this
    .background(
        Brush.verticalGradient(
            colors = listOf(deepBase, midBase.copy(alpha = 0.94f))
        )
    )
    .drawBehind {
        if (size.width <= 1f || size.height <= 1f) return@drawBehind
        // Translucent jewel bloom in top-right quadrant
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.20f),
                radius = (size.width * 0.62f).coerceAtLeast(1f)
            ),
            center = Offset(size.width * 0.88f, size.height * 0.20f),
            radius = (size.width * 0.62f).coerceAtLeast(1f)
        )
        // Secondary pearl refractive catchlight on top-left
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.12f), Color.Transparent),
                center = Offset(size.width * 0.14f, 0f),
                radius = (size.width * 0.50f).coerceAtLeast(1f)
            ),
            center = Offset(size.width * 0.14f, 0f),
            radius = (size.width * 0.50f).coerceAtLeast(1f)
        )
        // Diagonal crystal glass sheen
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.08f),
                    Color.Transparent,
                    Color.White.copy(alpha = 0.04f)
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
    }

/**
 * Delicate metallic champagne/accent hairline strip separating headers from content.
 */
@Composable
fun LuxuryAccentHairline(
    accent: Color,
    goldHint: Color = Color(0xFFD9A74A),
    height: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        goldHint.copy(alpha = 0.72f),
                        accent,
                        goldHint.copy(alpha = 0.55f),
                        Color.Transparent
                    )
                )
            )
    )
}

/**
 * True multi-orb refractive Apple iOS Liquid Glass background wash.
 * Paints luminous overlapping gradient orbs beneath a subtle frosted crystal glaze
 * so every translucent card floats visibly over fluid glass depth.
 */
fun Modifier.liquidGlassBackdrop(
    baseColor: Color,
    primaryOrb: Color,
    secondaryOrb: Color,
    tertiaryOrb: Color = Color(0xFF14B1D1),
    isDark: Boolean
): Modifier = this
    .background(
        Brush.verticalGradient(
            colors = if (isDark) {
                listOf(Color(0xFF070B18), Color(0xFF0D142A), Color(0xFF090E1E))
            } else {
                listOf(Color(0xFFEAF1FB), Color(0xFFF3F0F8), Color(0xFFECF4F6))
            }
        )
    )
    .drawBehind {
        if (size.width <= 1f || size.height <= 1f) return@drawBehind
        val alphaTop = if (isDark) 0.30f else 0.24f
        val alphaMid = if (isDark) 0.22f else 0.18f
        val alphaBot = if (isDark) 0.24f else 0.18f

        // Top-right liquid orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryOrb.copy(alpha = alphaTop), Color.Transparent),
                center = Offset(size.width * 0.86f, size.height * 0.10f),
                radius = (size.width * 0.85f).coerceAtLeast(1f)
            ),
            center = Offset(size.width * 0.86f, size.height * 0.10f),
            radius = (size.width * 0.85f).coerceAtLeast(1f)
        )
        // Mid-left liquid orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryOrb.copy(alpha = alphaMid), Color.Transparent),
                center = Offset(size.width * 0.12f, size.height * 0.44f),
                radius = (size.width * 0.82f).coerceAtLeast(1f)
            ),
            center = Offset(size.width * 0.12f, size.height * 0.44f),
            radius = (size.width * 0.82f).coerceAtLeast(1f)
        )
        // Bottom-right liquid orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tertiaryOrb.copy(alpha = alphaBot), Color.Transparent),
                center = Offset(size.width * 0.80f, size.height * 0.86f),
                radius = (size.width * 0.80f).coerceAtLeast(1f)
            ),
            center = Offset(size.width * 0.80f, size.height * 0.86f),
            radius = (size.width * 0.80f).coerceAtLeast(1f)
        )
        // Frosted crystalline specular veil across the whole viewport
        drawRect(
            brush = Brush.linearGradient(
                colors = if (isDark) {
                    listOf(
                        Color.White.copy(alpha = 0.05f),
                        Color.Transparent,
                        Color.White.copy(alpha = 0.03f)
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.34f)
                    )
                },
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
    }

/**
 * Backwards-compatible helper routed straight into the richer Liquid Glass multi-orb wash
 * so every screen using [luxuryAtmosphere] automatically gets a cohesive Liquid Glass backdrop.
 */
fun Modifier.luxuryAtmosphere(
    baseColor: Color,
    topTint: Color,
    bottomTint: Color = topTint.copy(alpha = 0.65f),
    isDark: Boolean
): Modifier = liquidGlassBackdrop(
    baseColor = baseColor,
    primaryOrb = topTint,
    secondaryOrb = bottomTint,
    tertiaryOrb = if (isDark) Color(0xFF14B1D1) else Color(0xFF6E4BFF),
    isDark = isDark
)

/**
 * Frosted translucent Liquid Glass card surface with diagonal specular gloss
 * and crisp double-tone white-to-accent rim border.
 */
fun Modifier.liquidGlassCard(
    isDark: Boolean,
    accent: Color = Color.White,
    shape: Shape = RoundedCornerShape(22.dp),
    borderWidth: Dp = 1.25.dp
): Modifier = this
    .clip(shape)
    .background(
        brush = Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = 0.14f),
                    Color(0xFF1A2444).copy(alpha = 0.56f),
                    Color.White.copy(alpha = 0.06f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.80f),
                    Color.White.copy(alpha = 0.58f),
                    Color.White.copy(alpha = 0.72f)
                )
            }
        )
    )
    .border(
        width = borderWidth,
        brush = Brush.verticalGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = 0.42f),
                    accent.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.12f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.96f),
                    accent.copy(alpha = 0.32f),
                    Color.White.copy(alpha = 0.52f)
                )
            }
        ),
        shape = shape
    )

/**
 * Luminous metallic gradient rim border for premium cards and hero containers.
 */
fun Modifier.luxuryMetallicBorder(
    accent: Color,
    width: Dp = 1.25.dp,
    shape: Shape = RoundedCornerShape(22.dp),
    topHighlightAlpha: Float = 0.45f
): Modifier = this.border(
    width = width,
    brush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = topHighlightAlpha),
            accent.copy(alpha = 0.55f),
            accent.copy(alpha = 0.18f)
        )
    ),
    shape = shape
)
