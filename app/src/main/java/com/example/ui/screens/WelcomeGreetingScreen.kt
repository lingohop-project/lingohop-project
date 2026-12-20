package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.TactileButton
import com.example.ui.components.liquidGlassBackdrop
import com.example.ui.components.liquidGlassCard
import com.example.ui.components.luxuryMetallicBorder
import com.example.ui.theme.LocalLingoColors

/**
 * Calm Liquid Glass welcome screen shown immediately after accepting the rules,
 * inviting the learner into the automatic Gemini placement quiz (no manual level selection).
 */
@Composable
fun WelcomeGreetingScreen(
    onStartQuiz: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val contentAlpha = remember { Animatable(0f) }
    val contentOffsetY = remember { Animatable(22f) }

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        contentOffsetY.animateTo(0f, tween(380, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .liquidGlassBackdrop(
                baseColor = MaterialTheme.colorScheme.background,
                primaryOrb = lingoColors.amberGold,
                secondaryOrb = lingoColors.indigo,
                tertiaryOrb = lingoColors.skyCyan,
                isDark = lingoColors.isDark
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = contentAlpha.value
                    translationY = contentOffsetY.value
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassCard(
                        isDark = lingoColors.isDark,
                        accent = lingoColors.amberGold,
                        shape = RoundedCornerShape(30.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 30.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        shadowElevation = 14.dp,
                        modifier = Modifier
                            .size(116.dp)
                            .luxuryMetallicBorder(
                                accent = lingoColors.amberGold,
                                width = 1.6.dp,
                                shape = RoundedCornerShape(32.dp),
                                topHighlightAlpha = 0.72f
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo_lingohop_clean),
                            contentDescription = "LingoHop",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Hoş geldin!",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Kuralları kabul ettiğin için teşekkürler. Hadi seviyeni otomatik belirlemek için küçük bir quiz yapalım!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            TactileButton(
                onClick = onStartQuiz,
                fillWidth = true,
                containerColor = lingoColors.royalBlue,
                shadowColor = lingoColors.royalBlueDark,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .height(56.dp)
                    .testTag("welcome_start_quiz_button")
            ) {
                Text(
                    text = "Küçük Quiz'e Başla",
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
