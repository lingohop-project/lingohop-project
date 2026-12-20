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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors
import kotlin.math.abs

private data class ArenaBrick(
    val id: Int,
    val row: Int,
    val col: Int,
    val color: Color,
    val points: Int,
    var alive: Boolean = true
)

@Composable
fun BrickBreakerGame(
    onFinished: (basePoints: Int) -> Unit
) {
    val lingoColors = LocalLingoColors.current

    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var paddleXRatio by remember { mutableFloatStateOf(0.5f) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.76f) }
    var velX by remember { mutableFloatStateOf(0.46f) }
    var velY by remember { mutableFloatStateOf(-0.62f) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var finishedReported by remember { mutableStateOf(false) }

    val cols = 6
    val rows = 4
    val bricks = remember {
        val rowColors = listOf(
            Color(0xFFEF4444) to 12,
            Color(0xFFF59E0B) to 16,
            Color(0xFF10B981) to 10,
            Color(0xFF3B82F6) to 8
        )
        mutableStateListOf<ArenaBrick>().apply {
            var id = 1
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val (clr, pts) = rowColors[r]
                    add(ArenaBrick(id++, row = r, col = c, color = clr, points = pts))
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (lives > 0 && !finishedReported) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.004f, 0.032f)
                lastNanos = frameNanos

                ballX += velX * dt
                ballY += velY * dt

                val ballR = 0.022f
                if (ballX - ballR < 0.02f) {
                    ballX = 0.02f + ballR
                    velX = abs(velX)
                } else if (ballX + ballR > 0.98f) {
                    ballX = 0.98f - ballR
                    velX = -abs(velX)
                }

                if (ballY - ballR < 0.02f) {
                    ballY = 0.02f + ballR
                    velY = abs(velY)
                }

                // Paddle collision
                val paddleHalfW = 0.135f
                val paddleY = 0.86f
                if (velY > 0f &&
                    ballY + ballR >= paddleY - 0.02f &&
                    ballY - ballR <= paddleY + 0.025f &&
                    abs(ballX - paddleXRatio) <= paddleHalfW + ballR
                ) {
                    val offset = ((ballX - paddleXRatio) / paddleHalfW).coerceIn(-1f, 1f)
                    velX = offset * 0.72f
                    velY = -abs(velY).coerceAtLeast(0.58f)
                    ballY = paddleY - 0.02f - ballR
                }

                // Brick collision
                val marginX = 0.05f
                val marginTop = 0.08f
                val brickW = (1f - marginX * 2f) / cols
                val brickH = 0.058f
                for (i in bricks.indices) {
                    val b = bricks[i]
                    if (!b.alive) continue
                    val left = marginX + b.col * brickW + 0.006f
                    val right = left + brickW - 0.012f
                    val top = marginTop + b.row * (brickH + 0.012f)
                    val bottom = top + brickH
                    if (ballX + ballR >= left && ballX - ballR <= right && ballY + ballR >= top && ballY - ballR <= bottom) {
                        bricks[i] = b.copy(alive = false)
                        velY = -velY
                        score += b.points
                        break
                    }
                }

                if (bricks.none { it.alive }) {
                    finishedReported = true
                    onFinished((score + 40).coerceAtLeast(45))
                    return@withFrameNanos
                }

                // Missed paddle
                if (ballY > 1.03f) {
                    lives = (lives - 1).coerceAtLeast(0)
                    if (lives <= 0) {
                        finishedReported = true
                        onFinished(score.coerceAtLeast(25))
                    } else {
                        ballX = paddleXRatio
                        ballY = 0.78f
                        velX = 0.42f
                        velY = -0.60f
                    }
                }
            }
        }
    }

    val remainingBricks = bricks.count { it.alive }

    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(10.dp), color = lingoColors.selectedBg) {
                Text(
                    text = "Kalan Tuğla: $remainingBricks",
                    style = MaterialTheme.typography.labelLarge,
                    color = lingoColors.royalBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { i ->
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Can",
                        tint = if (i < lives) lingoColors.coral else lingoColors.border,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(shape = RoundedCornerShape(10.dp), color = lingoColors.amberGoldSoft) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = lingoColors.amberGoldDark, modifier = Modifier.size(16.dp))
                    Text("$score PTS", style = MaterialTheme.typography.labelLarge, color = lingoColors.amberGoldDark)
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
                    .background(Color(0xFF0F172A))
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val w = canvasSize.width.coerceAtLeast(1).toFloat()
                            paddleXRatio = (change.position.x / w).coerceIn(0.15f, 0.85f)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val marginX = 0.05f * w
                    val marginTop = 0.08f * h
                    val brickW = (w - marginX * 2f) / cols
                    val brickH = 0.058f * h

                    bricks.forEach { b ->
                        if (b.alive) {
                            val left = marginX + b.col * brickW + w * 0.006f
                            val top = marginTop + b.row * (brickH + h * 0.012f)
                            drawRoundRect(
                                color = b.color,
                                topLeft = Offset(left, top),
                                size = Size(brickW - w * 0.012f, brickH),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }

                    // Paddle
                    val pHalfW = 0.135f * w
                    val py = 0.86f * h
                    drawRoundRect(
                        color = Color(0xFF3B82F6),
                        topLeft = Offset(paddleXRatio * w - pHalfW, py - 12f),
                        size = Size(pHalfW * 2f, 24f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )

                    // Energy ball
                    drawCircle(
                        color = Color(0xFFF59E0B),
                        radius = minOf(w, h) * 0.025f,
                        center = Offset(ballX * w, ballY * h)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TactileButton(
                onClick = { paddleXRatio = (paddleXRatio - 0.14f).coerceAtLeast(0.15f) },
                containerColor = lingoColors.royalBlue,
                shadowColor = lingoColors.royalBlueDark,
                modifier = Modifier
                    .weight(1f)
                    .testTag("brick_left_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Sol", modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("SOLA KAYDIR")
            }

            TactileButton(
                onClick = { paddleXRatio = (paddleXRatio + 0.14f).coerceAtMost(0.85f) },
                containerColor = lingoColors.royalBlue,
                shadowColor = lingoColors.royalBlueDark,
                modifier = Modifier
                    .weight(1f)
                    .testTag("brick_right_button")
            ) {
                Text("SAĞA KAYDIR")
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Sağ", modifier = Modifier.size(22.dp))
            }
        }
    }
}
