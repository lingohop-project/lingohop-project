package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SoundEffectsEngine
import com.example.data.LessonData
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors
import kotlinx.coroutines.delay

@Composable
fun AppStartupLoadingScreen(
    soundEngine: SoundEffectsEngine,
    onFinished: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    var targetProgress by remember { mutableFloatStateOf(0.18f) }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "startup_loading_bar"
    )

    val introAlpha = remember { Animatable(0f) }
    val introScale = remember { Animatable(0.92f) }

    LaunchedEffect(Unit) {
        introAlpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        introScale.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        soundEngine.playAppLaunchJingle()
        delay(220L)
        targetProgress = 0.56f
        delay(340L)
        targetProgress = 1.0f
        delay(260L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C1222))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    alpha = introAlpha.value
                    scaleX = introScale.value
                    scaleY = introScale.value
                },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(36.dp),
                color = Color(0xFF141C32),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .size(164.dp)
                    .testTag("startup_logo_image")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo_lingohop_clean),
                    contentDescription = "LingoHop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 56.dp, vertical = 42.dp)
                .widthIn(max = 260.dp)
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = animatedProgress.coerceIn(0.08f, 1f)
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(lingoColors.emerald)
            )
        }
    }
}


@Composable
fun LevelLoadingScreen(
    lesson: LessonData,
    unitTitle: String,
    onReadyToEnter: () -> Unit,
    onCancel: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    var targetProgress by remember { mutableStateOf(0.18f) }

    BackHandler(onBack = onCancel)

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
        label = "level_loading_progress"
    )

    val bounceTransition = rememberInfiniteTransition(label = "level_logo_float")
    val hopY by bounceTransition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "level_hop_y"
    )

    LaunchedEffect(lesson.id) {
        delay(160L)
        targetProgress = 0.6f
        delay(340L)
        targetProgress = 1.0f
        delay(280L)
        onReadyToEnter()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        lingoColors.navyDeep,
                        lingoColors.navyContainer
                    )
                )
            )
            .drawBehind {
                drawCircle(
                    color = lingoColors.coral.copy(alpha = 0.2f),
                    radius = size.width * 0.42f,
                    center = Offset(size.width * 0.88f, size.height * 0.12f)
                )
                drawCircle(
                    color = lingoColors.emerald.copy(alpha = 0.18f),
                    radius = size.width * 0.42f,
                    center = Offset(size.width * 0.12f, size.height * 0.88f)
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = lingoColors.indigo.copy(alpha = 0.24f),
                border = BorderStroke(1.5.dp, lingoColors.indigo.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = Color(0xFFEDE9FE),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = unitTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFEDE9FE)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFF171A3D),
                border = BorderStroke(2.5.dp, lingoColors.amberGold),
                modifier = Modifier
                    .size(124.dp)
                    .graphicsLayer { translationY = hopY }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo_lingohop_clean),
                    contentDescription = "LingoHop Aşama Hazırlığı",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "ARENA HAZIRLANIYOR...",
                    style = MaterialTheme.typography.labelMedium,
                    color = lingoColors.amberGold,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFFFF8F1),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = lesson.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD6D3EE),
                    textAlign = TextAlign.Center
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RewardPreviewPill(
                    icon = Icons.Rounded.AutoAwesome,
                    text = "${lesson.exercises.size} Bölüm • +${lesson.xpReward} XP",
                    tint = Color(0xFFFFEAE4),
                    bg = lingoColors.coral.copy(alpha = 0.25f)
                )
                RewardPreviewPill(
                    icon = Icons.Rounded.MonetizationOn,
                    text = "+${lesson.coinReward} Altın",
                    tint = Color(0xFFFEF3C7),
                    bg = lingoColors.amberGold.copy(alpha = 0.25f)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = animatedProgress.coerceIn(0.06f, 1f)
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(lingoColors.coral, lingoColors.emerald)
                            )
                        )
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = lingoColors.amberGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "İpucu: Günde 5 kalp hakkın var; 2 hata yaptığında 1 kalp gider. Kombo yaparak ekstra XP kazan!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFF8F1)
                    )
                }
            }

            TactileButton(
                onClick = onReadyToEnter,
                fillWidth = true,
                containerColor = lingoColors.coral,
                shadowColor = lingoColors.coralDark,
                modifier = Modifier.testTag("level_loading_start_now_button")
            ) {
                Text("HEMEN BAŞLA")
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }

            TextButton(onClick = onCancel) {
                Text("Geri Dön", color = Color(0xFFD6D3EE))
            }
        }
    }
}

@Composable
private fun RewardPreviewPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color,
    bg: Color
) {
    Surface(shape = RoundedCornerShape(12.dp), color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = tint)
        }
    }
}
