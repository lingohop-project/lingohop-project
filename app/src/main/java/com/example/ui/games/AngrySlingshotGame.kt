package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot

private data class SlingshotTarget(
    val id: Int,
    var xRatio: Float,
    var yRatio: Float,
    val radiusRatio: Float,
    val isPig: Boolean,
    var alive: Boolean = true
)

private fun buildSlingshotWave(wave: Int): List<SlingshotTarget> {
    return when (wave) {
        1 -> listOf(
            SlingshotTarget(1, 0.72f, 0.78f, 0.038f, isPig = false),
            SlingshotTarget(2, 0.84f, 0.78f, 0.038f, isPig = false),
            SlingshotTarget(3, 0.78f, 0.79f, 0.042f, isPig = true),
            SlingshotTarget(4, 0.78f, 0.65f, 0.042f, isPig = true)
        )
        2 -> listOf(
            SlingshotTarget(10, 0.68f, 0.78f, 0.036f, isPig = false),
            SlingshotTarget(11, 0.86f, 0.78f, 0.036f, isPig = false),
            SlingshotTarget(12, 0.77f, 0.64f, 0.036f, isPig = false),
            SlingshotTarget(13, 0.77f, 0.79f, 0.040f, isPig = true),
            SlingshotTarget(14, 0.77f, 0.52f, 0.040f, isPig = true),
            SlingshotTarget(15, 0.89f, 0.67f, 0.038f, isPig = true)
        )
        else -> listOf(
            SlingshotTarget(20, 0.64f, 0.78f, 0.035f, isPig = false),
            SlingshotTarget(21, 0.76f, 0.78f, 0.035f, isPig = false),
            SlingshotTarget(22, 0.88f, 0.78f, 0.035f, isPig = false),
            SlingshotTarget(23, 0.70f, 0.65f, 0.040f, isPig = true),
            SlingshotTarget(24, 0.82f, 0.65f, 0.040f, isPig = true),
            SlingshotTarget(25, 0.76f, 0.51f, 0.042f, isPig = true),
            SlingshotTarget(26, 0.88f, 0.56f, 0.038f, isPig = true)
        )
    }
}

@Composable
fun AngrySlingshotGame(
    onFinished: (basePoints: Int) -> Unit
) {
    val lingoColors = LocalLingoColors.current

    var wave by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var birdsLeft by remember { mutableIntStateOf(3) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    var isDragging by remember { mutableStateOf(false) }
    var isFlying by remember { mutableStateOf(false) }
    var settledPendingNext by remember { mutableStateOf(false) }
    var finishedReported by remember { mutableStateOf(false) }

    val anchorXRatio = 0.21f
    val anchorYRatio = 0.64f
    val groundYRatio = 0.86f

    var birdXRatio by remember { mutableFloatStateOf(anchorXRatio) }
    var birdYRatio by remember { mutableFloatStateOf(anchorYRatio) }
    var velXRatio by remember { mutableFloatStateOf(0f) }
    var velYRatio by remember { mutableFloatStateOf(0f) }
    var tickCounter by remember { mutableIntStateOf(0) }

    val targets = remember { mutableStateListOf<SlingshotTarget>().apply { addAll(buildSlingshotWave(1)) } }

    fun resetBirdToSling() {
        birdXRatio = anchorXRatio
        birdYRatio = anchorYRatio
        velXRatio = 0f
        velYRatio = 0f
        isFlying = false
        isDragging = false
        settledPendingNext = false
    }

    fun launchBird(vx: Float, vy: Float) {
        if (isFlying || birdsLeft <= 0 || finishedReported) return
        velXRatio = vx
        velYRatio = vy
        isDragging = false
        isFlying = true
        settledPendingNext = false
    }

    // Physics loop at display frame rate
    LaunchedEffect(isFlying) {
        if (!isFlying) return@LaunchedEffect
        var lastNanos = 0L
        var flightSeconds = 0f
        while (isFlying && !finishedReported) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.004f, 0.035f)
                lastNanos = frameNanos
                flightSeconds += dt

                // Apply gravity in normalized screen space
                velYRatio += 0.92f * dt
                birdXRatio += velXRatio * dt
                birdYRatio += velYRatio * dt

                val birdRadius = 0.032f
                // Ground bounce
                if (birdYRatio + birdRadius >= groundYRatio) {
                    birdYRatio = groundYRatio - birdRadius
                    velYRatio = -abs(velYRatio) * 0.48f
                    velXRatio *= 0.72f
                    if (abs(velYRatio) < 0.08f && abs(velXRatio) < 0.08f) {
                        isFlying = false
                        settledPendingNext = true
                    }
                }

                // Collision check with targets
                for (i in targets.indices) {
                    val t = targets[i]
                    if (!t.alive) continue
                    val dist = hypot(birdXRatio - t.xRatio, birdYRatio - t.yRatio)
                    if (dist <= birdRadius + t.radiusRatio) {
                        targets[i] = t.copy(alive = false)
                        score += if (t.isPig) 35 else 12
                        velXRatio *= 0.72f
                        velYRatio *= 0.72f
                    }
                }

                tickCounter++

                if (birdXRatio > 1.08f || birdXRatio < -0.08f || flightSeconds > 4.0f) {
                    isFlying = false
                    settledPendingNext = true
                }
            }
        }
    }

    // Check wave progression after bird stops or all pigs hit
    LaunchedEffect(settledPendingNext, tickCounter) {
        if (finishedReported) return@LaunchedEffect
        val anyPigAlive = targets.any { it.isPig && it.alive }
        if (!anyPigAlive) {
            isFlying = false
            score += 30 + (birdsLeft * 10)
            delay(450L)
            if (wave < 3) {
                wave++
                birdsLeft = 3
                targets.clear()
                targets.addAll(buildSlingshotWave(wave))
                resetBirdToSling()
            } else {
                finishedReported = true
                onFinished(score.coerceAtLeast(30))
            }
            return@LaunchedEffect
        }

        if (settledPendingNext) {
            delay(300L)
            val remaining = birdsLeft - 1
            if (remaining > 0) {
                birdsLeft = remaining
                resetBirdToSling()
            } else if (wave < 3) {
                wave++
                birdsLeft = 3
                targets.clear()
                targets.addAll(buildSlingshotWave(wave))
                resetBirdToSling()
            } else {
                finishedReported = true
                onFinished(score.coerceAtLeast(25))
            }
        }
    }

    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // HUD
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = lingoColors.selectedBg
            ) {
                Text(
                    text = "Seviye $wave/3",
                    style = MaterialTheme.typography.labelLarge,
                    color = lingoColors.royalBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(3) { index ->
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Kuş Hakkı",
                        tint = if (index < birdsLeft) lingoColors.coral else lingoColors.border,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = lingoColors.amberGoldSoft
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = lingoColors.amberGoldDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$score PTS",
                        style = MaterialTheme.typography.labelLarge,
                        color = lingoColors.amberGoldDark
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, lingoColors.border),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFDBEAFE))
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(isFlying, settledPendingNext, birdsLeft) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                if (!isFlying && !settledPendingNext && birdsLeft > 0) {
                                    isDragging = true
                                    val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                    val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                    val nx = (startOffset.x / w).coerceIn(0.05f, anchorXRatio + 0.04f)
                                    val ny = (startOffset.y / h).coerceIn(0.32f, groundYRatio - 0.05f)
                                    birdXRatio = nx
                                    birdYRatio = ny
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                if (isDragging && !isFlying) {
                                    val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                    val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                    val rawX = change.position.x / w
                                    val rawY = change.position.y / h
                                    val dx = rawX - anchorXRatio
                                    val dy = rawY - anchorYRatio
                                    val maxPull = 0.19f
                                    val d = hypot(dx, dy).coerceAtLeast(0.001f)
                                    val scale = if (d > maxPull) maxPull / d else 1f
                                    birdXRatio = (anchorXRatio + dx * scale).coerceIn(0.04f, anchorXRatio + 0.02f)
                                    birdYRatio = (anchorYRatio + dy * scale).coerceIn(0.30f, groundYRatio - 0.05f)
                                }
                            },
                            onDragEnd = {
                                if (isDragging && !isFlying) {
                                    val pullX = anchorXRatio - birdXRatio
                                    val pullY = anchorYRatio - birdYRatio
                                    if (hypot(pullX, pullY) > 0.025f) {
                                        launchBird(vx = pullX * 8.2f, vy = pullY * 8.2f)
                                    } else {
                                        resetBirdToSling()
                                    }
                                }
                            },
                            onDragCancel = {
                                if (isDragging && !isFlying) resetBirdToSling()
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val groundY = h * groundYRatio

                    // Sky clouds
                    drawCircle(color = Color.White.copy(alpha = 0.7f), radius = w * 0.07f, center = Offset(w * 0.25f, h * 0.2f))
                    drawCircle(color = Color.White.copy(alpha = 0.7f), radius = w * 0.055f, center = Offset(w * 0.31f, h * 0.21f))
                    drawCircle(color = Color.White.copy(alpha = 0.65f), radius = w * 0.08f, center = Offset(w * 0.72f, h * 0.16f))

                    // Grass & earth ground
                    drawRect(
                        color = Color(0xFF16A34A),
                        topLeft = Offset(0f, groundY),
                        size = Size(w, h * 0.04f)
                    )
                    drawRect(
                        color = Color(0xFF78350F),
                        topLeft = Offset(0f, groundY + h * 0.04f),
                        size = Size(w, h - groundY)
                    )

                    val anchor = Offset(w * anchorXRatio, h * anchorYRatio)
                    val birdCenter = Offset(w * birdXRatio, h * birdYRatio)

                    // Slingshot fork
                    drawLine(
                        color = Color(0xFF78350F),
                        start = Offset(anchor.x, groundY),
                        end = Offset(anchor.x, anchor.y + h * 0.06f),
                        strokeWidth = 14f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF92400E),
                        start = Offset(anchor.x, anchor.y + h * 0.06f),
                        end = Offset(anchor.x - 14f, anchor.y - 8f),
                        strokeWidth = 11f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF92400E),
                        start = Offset(anchor.x, anchor.y + h * 0.06f),
                        end = Offset(anchor.x + 14f, anchor.y - 6f),
                        strokeWidth = 11f,
                        cap = StrokeCap.Round
                    )

                    // Rubber band when aiming
                    if (!isFlying) {
                        drawLine(
                            color = Color(0xFF451A03),
                            start = Offset(anchor.x - 12f, anchor.y - 6f),
                            end = birdCenter,
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0xFF451A03),
                            start = Offset(anchor.x + 12f, anchor.y - 4f),
                            end = birdCenter,
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Trajectory preview dots while dragging
                    if (isDragging && !isFlying) {
                        val vx = (anchorXRatio - birdXRatio) * 8.2f
                        val vy = (anchorYRatio - birdYRatio) * 8.2f
                        for (step in 1..8) {
                            val t = step * 0.09f
                            val px = (birdXRatio + vx * t) * w
                            val py = (birdYRatio + vy * t + 0.5f * 0.92f * t * t) * h
                            if (py < groundY) {
                                drawCircle(
                                    color = Color(0xFF1E3A8A).copy(alpha = 0.45f),
                                    radius = 5f,
                                    center = Offset(px, py)
                                )
                            }
                        }
                    }

                    // Targets (blocks & green pigs)
                    targets.forEach { target ->
                        if (target.alive) {
                            val cx = w * target.xRatio
                            val cy = h * target.yRatio
                            val rad = minOf(w, h) * target.radiusRatio * 1.15f
                            if (target.isPig) {
                                drawCircle(color = Color(0xFF22C55E), radius = rad, center = Offset(cx, cy))
                                drawCircle(color = Color(0xFF15803D), radius = rad * 0.42f, center = Offset(cx, cy + rad * 0.1f))
                                drawCircle(color = Color.White, radius = rad * 0.22f, center = Offset(cx - rad * 0.34f, cy - rad * 0.25f))
                                drawCircle(color = Color.White, radius = rad * 0.22f, center = Offset(cx + rad * 0.34f, cy - rad * 0.25f))
                                drawCircle(color = Color.Black, radius = rad * 0.1f, center = Offset(cx - rad * 0.34f, cy - rad * 0.25f))
                                drawCircle(color = Color.Black, radius = rad * 0.1f, center = Offset(cx + rad * 0.34f, cy - rad * 0.25f))
                            } else {
                                drawRoundRect(
                                    color = Color(0xFFD97706),
                                    topLeft = Offset(cx - rad, cy - rad),
                                    size = Size(rad * 2f, rad * 2f),
                                    cornerRadius = CornerRadius(8f, 8f)
                                )
                                drawRoundRect(
                                    color = Color(0xFF92400E),
                                    topLeft = Offset(cx - rad * 0.7f, cy - rad * 0.7f),
                                    size = Size(rad * 1.4f, rad * 1.4f),
                                    cornerRadius = CornerRadius(4f, 4f)
                                )
                            }
                        }
                    }

                    // Angry Red Bird
                    val birdR = minOf(w, h) * 0.042f
                    drawCircle(color = Color(0xFFEF4444), radius = birdR, center = birdCenter)
                    // Eyes & eyebrows
                    drawCircle(color = Color.White, radius = birdR * 0.26f, center = Offset(birdCenter.x + birdR * 0.28f, birdCenter.y - birdR * 0.15f))
                    drawCircle(color = Color.Black, radius = birdR * 0.12f, center = Offset(birdCenter.x + birdR * 0.33f, birdCenter.y - birdR * 0.15f))
                    drawLine(
                        color = Color.Black,
                        start = Offset(birdCenter.x, birdCenter.y - birdR * 0.48f),
                        end = Offset(birdCenter.x + birdR * 0.55f, birdCenter.y - birdR * 0.3f),
                        strokeWidth = 4f
                    )
                    // Beak
                    drawCircle(color = Color(0xFFF59E0B), radius = birdR * 0.24f, center = Offset(birdCenter.x + birdR * 0.72f, birdCenter.y + birdR * 0.1f))
                }
            }
        }

        Text(
            text = "İpucu: Kuşu sapanla geriye çekip bırak veya hızlı atış butonunu kullan!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TactileButton(
            onClick = {
                if (!isFlying && !settledPendingNext && birdsLeft > 0) {
                    launchBird(vx = 0.88f, vy = -0.62f)
                }
            },
            enabled = !isFlying && !settledPendingNext && birdsLeft > 0,
            fillWidth = true,
            containerColor = lingoColors.coral,
            shadowColor = lingoColors.coralDark,
            modifier = Modifier.testTag("slingshot_quick_fire_button")
        ) {
            Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("HIZLI FIRLAT", fontWeight = FontWeight.ExtraBold)
        }
    }
}
