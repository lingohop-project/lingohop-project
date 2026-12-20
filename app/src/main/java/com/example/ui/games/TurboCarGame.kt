package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private enum class RoadItemType {
    TRAFFIC,
    COIN,
    NITRO
}

private data class RoadItem(
    val id: Int,
    val lane: Int,
    var yRatio: Float,
    val type: RoadItemType
)

@Composable
fun TurboCarGame(
    onFinished: (basePoints: Int) -> Unit
) {
    val lingoColors = LocalLingoColors.current

    var playerLane by remember { mutableIntStateOf(1) } // 0, 1, 2
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var timeLeftSec by remember { mutableIntStateOf(24) }
    var nitroSeconds by remember { mutableFloatStateOf(0f) }
    var roadScroll by remember { mutableFloatStateOf(0f) }
    var finishedReported by remember { mutableStateOf(false) }

    val items = remember { mutableStateListOf<RoadItem>() }

    // 1-second race countdown
    LaunchedEffect(Unit) {
        while (timeLeftSec > 0 && lives > 0 && !finishedReported) {
            delay(1000L)
            timeLeftSec = (timeLeftSec - 1).coerceAtLeast(0)
            score += 3
        }
        if (!finishedReported) {
            finishedReported = true
            onFinished(score.coerceAtLeast(30))
        }
    }

    // 60 FPS highway & spawn loop
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        var spawnTimer = 0f
        var nextId = 1
        while (timeLeftSec > 0 && lives > 0 && !finishedReported) {
            withFrameNanos { frameNanos ->
                if (lastNanos == 0L) {
                    lastNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.004f, 0.04f)
                lastNanos = frameNanos

                val speedMultiplier = if (nitroSeconds > 0f) 1.55f else 1.0f
                if (nitroSeconds > 0f) {
                    nitroSeconds = (nitroSeconds - dt).coerceAtLeast(0f)
                }

                roadScroll = (roadScroll + dt * 1.4f * speedMultiplier) % 1f
                spawnTimer += dt * speedMultiplier

                if (spawnTimer >= 0.62f) {
                    spawnTimer = 0f
                    val lane = Random.nextInt(3)
                    val roll = Random.nextInt(100)
                    val itemType = when {
                        roll < 48 -> RoadItemType.TRAFFIC
                        roll < 86 -> RoadItemType.COIN
                        else -> RoadItemType.NITRO
                    }
                    items.add(RoadItem(nextId++, lane = lane, yRatio = -0.1f, type = itemType))
                }

                val playerY = 0.78f
                val iter = items.listIterator()
                while (iter.hasNext()) {
                    val item = iter.next()
                    item.yRatio += dt * 0.56f * speedMultiplier
                    if (item.lane == playerLane && abs(item.yRatio - playerY) < 0.085f) {
                        when (item.type) {
                            RoadItemType.TRAFFIC -> {
                                if (nitroSeconds <= 0f) {
                                    lives = (lives - 1).coerceAtLeast(0)
                                } else {
                                    score += 10
                                }
                            }
                            RoadItemType.COIN -> score += 12
                            RoadItemType.NITRO -> {
                                score += 20
                                nitroSeconds = 3.2f
                            }
                        }
                        iter.remove()
                    } else if (item.yRatio > 1.12f) {
                        iter.remove()
                    }
                }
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
        // Race HUD
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = lingoColors.selectedBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = lingoColors.royalBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${timeLeftSec}sn",
                        style = MaterialTheme.typography.labelLarge,
                        color = lingoColors.royalBlue
                    )
                }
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

        if (nitroSeconds > 0f) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = lingoColors.royalBlue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "TURBO NİTRO AKTİF! Kalkan açık!",
                    style = MaterialTheme.typography.labelMedium,
                    color = lingoColors.amberGoldSoft,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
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
                    .background(Color(0xFF15803D))
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            if (offset.x < size.width / 2f) {
                                playerLane = (playerLane - 1).coerceAtLeast(0)
                            } else {
                                playerLane = (playerLane + 1).coerceAtMost(2)
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val roadMargin = w * 0.12f
                    val roadW = w - roadMargin * 2f
                    val laneW = roadW / 3f

                    // Asphalt road
                    drawRect(
                        color = Color(0xFF1E293B),
                        topLeft = Offset(roadMargin, 0f),
                        size = Size(roadW, h)
                    )

                    // White road shoulders
                    drawRect(color = Color(0xFFE2E8F0), topLeft = Offset(roadMargin, 0f), size = Size(6f, h))
                    drawRect(color = Color(0xFFE2E8F0), topLeft = Offset(roadMargin + roadW - 6f, 0f), size = Size(6f, h))

                    // Animated dashed lane lines
                    val dashStep = h / 6f
                    val yOffset = roadScroll * dashStep
                    for (laneIdx in 1..2) {
                        val lineX = roadMargin + laneIdx * laneW
                        for (row in -1..6) {
                            val topY = row * dashStep + yOffset
                            drawRect(
                                color = Color.White.copy(alpha = 0.65f),
                                topLeft = Offset(lineX - 3f, topY),
                                size = Size(6f, dashStep * 0.48f)
                            )
                        }
                    }

                    // Draw items
                    items.forEach { item ->
                        val cx = roadMargin + laneW * (item.lane + 0.5f)
                        val cy = h * item.yRatio
                        when (item.type) {
                            RoadItemType.TRAFFIC -> {
                                val cw = laneW * 0.56f
                                val ch = h * 0.11f
                                drawRoundRect(
                                    color = Color(0xFFEF4444),
                                    topLeft = Offset(cx - cw / 2f, cy - ch / 2f),
                                    size = Size(cw, ch),
                                    cornerRadius = CornerRadius(14f, 14f)
                                )
                                drawRoundRect(
                                    color = Color(0xFF991B1B),
                                    topLeft = Offset(cx - cw * 0.36f, cy - ch * 0.25f),
                                    size = Size(cw * 0.72f, ch * 0.45f),
                                    cornerRadius = CornerRadius(8f, 8f)
                                )
                            }
                            RoadItemType.COIN -> {
                                val r = laneW * 0.2f
                                drawCircle(color = Color(0xFFF59E0B), radius = r, center = Offset(cx, cy))
                                drawCircle(color = Color(0xFFFEF3C7), radius = r * 0.55f, center = Offset(cx, cy))
                            }
                            RoadItemType.NITRO -> {
                                val r = laneW * 0.22f
                                drawCircle(color = Color(0xFF3B82F6), radius = r, center = Offset(cx, cy))
                                drawCircle(color = Color.White, radius = r * 0.45f, center = Offset(cx, cy))
                            }
                        }
                    }

                    // Player Turbo Car
                    val px = roadMargin + laneW * (playerLane + 0.5f)
                    val py = h * 0.78f
                    val carW = laneW * 0.58f
                    val carH = h * 0.125f

                    if (nitroSeconds > 0f) {
                        drawCircle(
                            color = Color(0xFF60A5FA).copy(alpha = 0.35f),
                            radius = carW * 0.85f,
                            center = Offset(px, py)
                        )
                    }
                    // Car body
                    drawRoundRect(
                        color = Color(0xFF2563EB),
                        topLeft = Offset(px - carW / 2f, py - carH / 2f),
                        size = Size(carW, carH),
                        cornerRadius = CornerRadius(16f, 16f)
                    )
                    // Racing stripe & windshield
                    drawRoundRect(
                        color = Color(0xFFF59E0B),
                        topLeft = Offset(px - 5f, py - carH / 2f + 4f),
                        size = Size(10f, carH - 8f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = Color(0xFFBFDBFE),
                        topLeft = Offset(px - carW * 0.36f, py - carH * 0.28f),
                        size = Size(carW * 0.72f, carH * 0.34f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
            }
        }

        // Tactile steering controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TactileButton(
                onClick = { playerLane = (playerLane - 1).coerceAtLeast(0) },
                containerColor = lingoColors.royalBlue,
                shadowColor = lingoColors.royalBlueDark,
                modifier = Modifier
                    .weight(1f)
                    .testTag("car_left_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Sol Şerit", modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("SOL ŞERİT")
            }

            TactileButton(
                onClick = { playerLane = (playerLane + 1).coerceAtMost(2) },
                containerColor = lingoColors.royalBlue,
                shadowColor = lingoColors.royalBlueDark,
                modifier = Modifier
                    .weight(1f)
                    .testTag("car_right_button")
            ) {
                Text("SAĞ ŞERİT")
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Sağ Şerit", modifier = Modifier.size(22.dp))
            }
        }
    }
}
