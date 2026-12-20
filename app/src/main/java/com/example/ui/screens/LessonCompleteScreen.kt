package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CourseUiStrings
import com.example.ui.LessonSummary
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors

@Composable
fun LessonCompleteScreen(
    summary: LessonSummary,
    uiStrings: CourseUiStrings,
    onRefillAndRetry: () -> Unit,
    onBackToStages: () -> Unit
) {
    BackHandler {
        onBackToStages()
    }

    val lingoColors = LocalLingoColors.current
    val heroScale = remember { Animatable(0.86f) }
    val heroAlpha = remember { Animatable(0f) }

    LaunchedEffect(summary) {
        heroAlpha.animateTo(1f, animationSpec = tween(200))
        heroScale.animateTo(1f, animationSpec = tween(240))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = lingoColors.navyDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!summary.passed) {
                    TactileButton(
                        onClick = onRefillAndRetry,
                        containerColor = lingoColors.coral,
                        shadowColor = lingoColors.coralDark,
                        fillWidth = true,
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .testTag("effort_retry_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(uiStrings.refillAndRetryLabel)
                    }
                }

                TactileButton(
                    onClick = onBackToStages,
                    containerColor = if (summary.passed) lingoColors.emerald else Color.White.copy(alpha = 0.14f),
                    shadowColor = if (summary.passed) lingoColors.emeraldDark else Color(0xFF0C0A20),
                    contentColor = Color.White,
                    borderColor = if (summary.passed) null else Color.White.copy(alpha = 0.28f),
                    fillWidth = true,
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .testTag("complete_continue_button")
                ) {
                    Text(uiStrings.backToStagesLabel)
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(lingoColors.navyDeep, lingoColors.navyContainer)
                    )
                )
                .padding(innerPadding)
                .statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color(0xFF171A3D),
                    border = BorderStroke(
                        2.5.dp,
                        if (summary.passed) lingoColors.amberGold else lingoColors.coral
                    ),
                    modifier = Modifier
                        .size(140.dp)
                        .graphicsLayer {
                            scaleX = heroScale.value
                            scaleY = heroScale.value
                            alpha = heroAlpha.value
                        }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo_lingohop_clean),
                        contentDescription = "LingoHop Aşama Tamamlandı",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (summary.passed) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (star in 1..3) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (star <= summary.starsEarned) {
                                    lingoColors.amberGold
                                } else {
                                    Color.White.copy(alpha = 0.2f)
                                },
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = lingoColors.amberGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.5.dp, lingoColors.amberGold)
                    ) {
                        Text(
                            text = "ÇABA ÖDÜLÜ",
                            style = MaterialTheme.typography.labelMedium,
                            color = lingoColors.amberGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Text(
                    text = if (summary.passed) uiStrings.lessonCompleteTitle else uiStrings.lessonEffortTitle,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFF8F1),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${summary.lessonTitle} • ${summary.correctQuestions}/${summary.totalQuestions} doğru",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFD6F5F1),
                    textAlign = TextAlign.Center
                )

                if (summary.bestCombo >= 2) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = lingoColors.coral.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, lingoColors.coral)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = lingoColors.amberGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "En İyi Kombo: x${summary.bestCombo} (+${summary.bestCombo * 2} Bonus XP)",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFF8F1)
                            )
                        }
                    }
                }

                Text(
                    text = if (summary.passed) uiStrings.lessonCompleteSubtitle else uiStrings.lessonEffortSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFFBDB8D9),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryStatCard(
                        label = uiStrings.xpEarnedLabel,
                        value = "+${summary.xpEarned}",
                        accentColor = lingoColors.coral,
                        icon = Icons.Rounded.AutoAwesome,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("summary_xp_card")
                    )

                    SummaryStatCard(
                        label = uiStrings.coinsEarnedLabel,
                        value = "+${summary.coinsEarned}",
                        accentColor = lingoColors.amberGold,
                        icon = Icons.Rounded.MonetizationOn,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("summary_coins_card")
                    )

                    SummaryStatCard(
                        label = uiStrings.accuracyLabel,
                        value = "${summary.accuracyPercent}%",
                        accentColor = lingoColors.emerald,
                        icon = Icons.Rounded.GpsFixed,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("summary_accuracy_card")
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF232048),
        border = BorderStroke(2.dp, accentColor),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}
