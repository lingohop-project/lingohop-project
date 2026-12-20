package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppUiLanguage
import com.example.data.AppUiStrings
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors

private data class TutorialSlide(
    val badge: String,
    val title: String,
    val description: String,
    val tip: String,
    val icon: ImageVector,
    val accentBg: Color
)

@Composable
fun TutorialScreen(
    nickname: String,
    uiLangCode: String,
    appStrings: AppUiStrings,
    onFinishTutorial: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val isTr = AppUiLanguage.fromCode(uiLangCode) == AppUiLanguage.TR
    var stepIndex by remember { mutableIntStateOf(0) }

    val slides = remember(lingoColors, isTr) {
        if (isTr) {
            listOf(
                TutorialSlide(
                    badge = "ADIM 1 / 4",
                    title = "Kademeli Öğrenme Yolu",
                    description = "Türkçe dahil dünyanın en çok konuşulan 7 dilinde parlayan aşama düğümlerine dokun, her üniteden 1–3 yıldız kazan.",
                    tip = "İpucu: Üst çubuktaki bayrağa dokunarak istediğin zaman dil ve arayüz dilini değiştirebilirsin!",
                    icon = Icons.Rounded.Route,
                    accentBg = lingoColors.royalBlue
                ),
                TutorialSlide(
                    badge = "ADIM 2 / 4",
                    title = "Günde 5 Kalp (2 Hata = 1 Kalp)",
                    description = "Her gün 5 Kalp ile başlarsın. İlk yanlışta kalbin çatlar (1/2); iki hata yaptığında 1 kalp gider. Kalpler ertesi gün otomatik dolar!",
                    tip = "İpucu: Üst çubuktaki Kalp simgesine dokunarak kalplerini hemen yenileyebilirsin.",
                    icon = Icons.Rounded.Favorite,
                    accentBg = lingoColors.coral
                ),
                TutorialSlide(
                    badge = "ADIM 3 / 4",
                    title = "Kelime Kartları ve Dinleme",
                    description = "Bilgi kartlarını çevir, kelimeleri eşleştir ve dinleme alıştırmalarında 0.7x Yavaş hızda net telaffuz dinle.",
                    tip = "İpucu: Bir kart destesini tamamlamak da ekstra XP ve Altın kazandırır.",
                    icon = Icons.Rounded.Translate,
                    accentBg = lingoColors.indigo
                ),
                TutorialSlide(
                    badge = "ADIM 4 / 4",
                    title = "Mağaza, Maskot & Özel Ders",
                    description = "Kızgın Kuş, Turbo Yarış ve Kart Düellosu 21 ile kulüp puanı topla; Görevler sekmesinden altın kazan! Mağazada Plus (₺59/ay), Pro (₺119/ay) ve Maskot Özel Ders Pass (₺15/ay) seni bekliyor.",
                    tip = "İpucu: Alt menüden Mağaza, Görevler ve Maskot Hoppy sekmelerine tek dokunuşla ulaşabilirsin!",
                    icon = Icons.Rounded.SportsEsports,
                    accentBg = lingoColors.amberGoldDark
                )
            )
        } else {
            listOf(
                TutorialSlide(
                    badge = "STEP 1 OF 4",
                    title = "Multi-Language Learning Path",
                    description = "Master Turkish, English, Spanish, French, German, Arabic, and Japanese across 150+ stages per language with 12+ sections each.",
                    tip = "Tip: Tap the flag pill in the top bar anytime to switch courses or switch UI between English and Türkçe!",
                    icon = Icons.Rounded.Route,
                    accentBg = lingoColors.royalBlue
                ),
                TutorialSlide(
                    badge = "STEP 2 OF 4",
                    title = "5 Daily Hearts (2 Fails = 1 Heart)",
                    description = "You get 5 Hearts every day! Every 2 mistakes deduct 1 Heart, and you always keep effort XP & Gold Coins.",
                    tip = "Tip: Tap the Heart pill in the top bar anytime for an instant refill.",
                    icon = Icons.Rounded.Favorite,
                    accentBg = lingoColors.coral
                ),
                TutorialSlide(
                    badge = "STEP 3 OF 4",
                    title = "Flashcards & Voice Speed",
                    description = "Flip vocabulary flashcards, match word pairs, and tap 0.7x Slow in Listening challenges to hear every syllable clearly.",
                    tip = "Tip: Completing a Flashcard deck also awards bonus XP and Gold Coins.",
                    icon = Icons.Rounded.Translate,
                    accentBg = lingoColors.indigo
                ),
                TutorialSlide(
                    badge = "STEP 4 OF 4",
                    title = "Store, Mascot & Gamepasses",
                    description = "Complete challenges in the Quests tab, dress & chat with Hoppy the Mascot, or unlock 1-on-1 Private Lessons (₺15/mo), Plus (₺59/mo), and Premium Pro (₺119/mo) in the Store!",
                    tip = "Tip: Use the bottom bar to switch between Learn, Quests, Mascot, Store, and Club anytime!",
                    icon = Icons.Rounded.SportsEsports,
                    accentBg = lingoColors.amberGoldDark
                )
            )
        }
    }

    val currentSlide = slides[stepIndex]
    val isLast = stepIndex == slides.lastIndex

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isTr) "Hızlı Rehber • $nickname" else "Quick Guide • $nickname",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = onFinishTutorial,
                    modifier = Modifier.testTag("tutorial_skip_button")
                ) {
                    Text(appStrings.skipCta)
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    slides.indices.forEach { idx ->
                        val active = idx == stepIndex
                        Box(
                            modifier = Modifier
                                .size(width = if (active) 24.dp else 8.dp, height = 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) lingoColors.royalBlue else lingoColors.border
                                )
                        )
                    }
                }

                TactileButton(
                    onClick = {
                        if (isLast) onFinishTutorial() else stepIndex++
                    },
                    fillWidth = true,
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .testTag("tutorial_next_button")
                ) {
                    Text(if (isLast) appStrings.startLearningCta else appStrings.nextTipCta)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (isLast) Icons.Rounded.Leaderboard else Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = stepIndex,
                transitionSpec = {
                    (slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(200)))
                        .togetherWith(slideOutHorizontally(tween(180)) { -it / 3 } + fadeOut(tween(140)))
                },
                label = "tutorial_slide_anim",
                modifier = Modifier.widthIn(max = 520.dp)
            ) { idx ->
                val slide = slides[idx]
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = slide.accentBg.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = slide.badge,
                            style = MaterialTheme.typography.labelMedium,
                            color = slide.accentBg,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(116.dp)
                            .clip(RoundedCornerShape(30.dp))
                            .background(slide.accentBg)
                    ) {
                        Icon(
                            imageVector = slide.icon,
                            contentDescription = slide.title,
                            tint = Color.White,
                            modifier = Modifier.size(56.dp)
                        )
                    }

                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = slide.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, lingoColors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = slide.tip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}
