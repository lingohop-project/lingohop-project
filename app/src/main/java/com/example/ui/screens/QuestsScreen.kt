package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppUiLanguage
import com.example.data.CourseData
import com.example.data.UserProgress
import com.example.ui.components.LuxuryAccentHairline
import com.example.ui.components.TactileButton
import com.example.ui.components.luxuryAtmosphere
import com.example.ui.components.luxuryHeaderBackground
import com.example.ui.theme.LocalLingoColors

private data class QuestItemSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val current: Int,
    val target: Int,
    val rewardXp: Int,
    val rewardCoins: Int,
    val accent: Color,
    val isMilestone: Boolean = false
)

@Composable
fun QuestsScreen(
    progress: UserProgress,
    course: CourseData,
    uiLangCode: String,
    statusMessage: String?,
    onStartDailyBlitz: () -> Unit,
    onClaimDailyQuest: (questId: String, bonusXp: Int, bonusCoins: Int) -> Unit,
    onClaimMilestone: (milestoneId: String, bonusXp: Int, bonusCoins: Int) -> Unit,
    onOpenStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val isTr = AppUiLanguage.fromCode(uiLangCode) == AppUiLanguage.TR

    val dailyQuests = listOf(
        QuestItemSpec(
            id = "quest_lesson_1",
            title = if (isTr) "Bugün 1 Ders Tamamla" else "Finish 1 Lesson Today",
            subtitle = if (isTr) "${course.languageName} yolunda bir aşamayı bitir" else "Complete any stage in ${course.languageName}",
            current = progress.dailyLessonsToday.coerceAtMost(1),
            target = 1,
            rewardXp = 25,
            rewardCoins = 20,
            accent = lingoColors.coral
        ),
        QuestItemSpec(
            id = "quest_xp_50",
            title = if (isTr) "50 Günlük XP Topla" else "Earn 50 Daily XP",
            subtitle = if (isTr) "Derslerden veya hız turundan XP kazan" else "Earn XP from lessons or blitz runs",
            current = progress.dailyXpToday.coerceAtMost(50),
            target = 50,
            rewardXp = 40,
            rewardCoins = 30,
            accent = lingoColors.indigo
        ),
        QuestItemSpec(
            id = "quest_game_1",
            title = if (isTr) "Oyun Salonunda 1 Oyun Oyna" else "Play 1 Arcade Game",
            subtitle = if (isTr) "Kızgın Kuş, Turbo Yarış veya Kart 21 oyna" else "Play Angry Birds, Turbo Racer or Card 21",
            current = progress.dailyGamesToday.coerceAtMost(1),
            target = 1,
            rewardXp = 30,
            rewardCoins = 25,
            accent = lingoColors.emerald
        ),
        QuestItemSpec(
            id = "quest_xp_200",
            title = if (isTr) "200 Günlük XP Maratonu" else "200 Daily XP Marathon",
            subtitle = if (isTr) "Büyük altın sandığını açmak için 200 XP'ye ulaş" else "Reach 200 XP today for a mega coin chest",
            current = progress.dailyXpToday.coerceAtMost(200),
            target = 200,
            rewardXp = 75,
            rewardCoins = 50,
            accent = lingoColors.amberGoldDark
        )
    )

    val completedCount = progress.completedLessonIds.size
    val milestoneQuests = listOf(
        QuestItemSpec(
            id = "milestone_5",
            title = if (isTr) "Çırak Kaşif • 5 Seviye" else "Apprentice Explorer • 5 Stages",
            subtitle = if (isTr) "Toplamda 5 aşamayı tamamla" else "Complete 5 stages in total",
            current = completedCount.coerceAtMost(5),
            target = 5,
            rewardXp = 100,
            rewardCoins = 60,
            accent = lingoColors.skyCyanDark,
            isMilestone = true
        ),
        QuestItemSpec(
            id = "milestone_25",
            title = if (isTr) "Dil Gezgini • 25 Seviye" else "Language Traveler • 25 Stages",
            subtitle = if (isTr) "Toplamda 25 aşamayı tamamla" else "Complete 25 stages in total",
            current = completedCount.coerceAtMost(25),
            target = 25,
            rewardXp = 250,
            rewardCoins = 120,
            accent = lingoColors.indigo,
            isMilestone = true
        ),
        QuestItemSpec(
            id = "milestone_100",
            title = if (isTr) "Dil Ustası • 100 Seviye" else "Polyglot Master • 100 Stages",
            subtitle = if (isTr) "Toplamda 100 aşamaya ulaş ve büyük ödülü al" else "Reach 100 completed stages for a grand reward",
            current = completedCount.coerceAtMost(100),
            target = 100,
            rewardXp = 600,
            rewardCoins = 300,
            accent = lingoColors.coral,
            isMilestone = true
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .luxuryAtmosphere(
                baseColor = MaterialTheme.colorScheme.background,
                topTint = lingoColors.coral,
                bottomTint = lingoColors.amberGold,
                isDark = lingoColors.isDark
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .luxuryHeaderBackground(accent = lingoColors.coral)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(lingoColors.coral.copy(alpha = 0.22f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = if (isTr) "Görevler & Sandıklar" else "Quests & Chests",
                                tint = lingoColors.coral
                            )
                        }
                        Column {
                            Text(
                                text = if (isTr) "Görevler & Sandıklar" else "Quests & Chests",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = if (isTr) {
                                    "Bugün ${progress.dailyXpToday} XP • Seri: ${progress.dailyStreak} gün"
                                } else {
                                    "${progress.dailyXpToday} XP today • ${progress.dailyStreak}d streak"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AcUnit,
                                contentDescription = null,
                                tint = lingoColors.skyCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${progress.streakFreezes}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
                LuxuryAccentHairline(accent = lingoColors.coral, goldHint = lingoColors.amberGold)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (statusMessage != null) {
                    item(key = "quest_status_banner") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = lingoColors.correctBg,
                            border = BorderStroke(1.5.dp, lingoColors.correctBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = lingoColors.correctText,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Daily Blitz Feature Card
                item(key = "quests_daily_blitz_card") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = lingoColors.indigo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quests_daily_blitz_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(lingoColors.indigo, Color(0xFF3E2F90))
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(lingoColors.amberGold)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FlashOn,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isTr) "Günün Hız Turu ⚡" else "Daily Speed Blitz ⚡",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isTr) {
                                            "12 karışık ${course.languageName} sorusu • +60 XP & +40 Altın"
                                        } else {
                                            "12 mixed ${course.languageName} questions • +60 XP & +40 Coins"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }
                            TactileButton(
                                onClick = onStartDailyBlitz,
                                fillWidth = true,
                                containerColor = lingoColors.amberGold,
                                shadowColor = lingoColors.amberGoldDark,
                                contentColor = Color.Black,
                                modifier = Modifier.testTag("quests_start_blitz_button")
                            ) {
                                Text(if (isTr) "HIZ TURUNU BAŞLAT" else "START DAILY BLITZ")
                            }
                        }
                    }
                }

                // Daily Quests Section
                item(key = "daily_quests_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isTr) "Günlük Görevler" else "Daily Quests",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = lingoColors.coral,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${progress.dailyStreak} gün seri",
                                style = MaterialTheme.typography.labelLarge,
                                color = lingoColors.coralDark
                            )
                        }
                    }
                }

                items(dailyQuests, key = { it.id }) { quest ->
                    val claimed = quest.id in progress.claimedQuestIdsToday
                    QuestCard(
                        quest = quest,
                        isTr = isTr,
                        isClaimed = claimed,
                        onClaim = { onClaimDailyQuest(quest.id, quest.rewardXp, quest.rewardCoins) }
                    )
                }

                // Milestones Section
                item(key = "milestones_header") {
                    Text(
                        text = if (isTr) "Uzun Vadeli Başarımlar" else "Career Milestones",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(milestoneQuests, key = { it.id }) { quest ->
                    val claimed = quest.id in progress.claimedMilestoneIds
                    QuestCard(
                        quest = quest,
                        isTr = isTr,
                        isClaimed = claimed,
                        onClaim = { onClaimMilestone(quest.id, quest.rewardXp, quest.rewardCoins) }
                    )
                }

                item(key = "quests_to_store_cta") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = lingoColors.amberGoldSoft,
                        border = BorderStroke(1.5.dp, lingoColors.amberGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = lingoColors.amberGoldDark,
                                modifier = Modifier.size(30.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isTr) "Altınların Mağazada Seni Bekliyor!" else "Spend Your Gold in the Store!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.Black
                                )
                                Text(
                                    text = if (isTr) {
                                        "Kalp yenileme, 2x XP iksiri ve Maskot kostümleri alabilirsin."
                                    } else {
                                        "Grab heart refills, 2x XP potions, and Mascot outfits."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF3E2D00)
                                )
                            }
                            TactileButton(
                                onClick = onOpenStore,
                                containerColor = lingoColors.amberGold,
                                shadowColor = lingoColors.amberGoldDark,
                                contentColor = Color.Black,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("quests_open_store_button")
                            ) {
                                Text(if (isTr) "MAĞAZA" else "STORE")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestCard(
    quest: QuestItemSpec,
    isTr: Boolean,
    isClaimed: Boolean,
    onClaim: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val isDone = quest.current >= quest.target
    val frac = (quest.current.toFloat() / quest.target.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.5.dp,
            when {
                isClaimed -> lingoColors.emerald
                isDone -> lingoColors.amberGold
                else -> lingoColors.border
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quest_card_${quest.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(quest.accent.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            imageVector = when {
                                isClaimed -> Icons.Rounded.CheckCircle
                                quest.isMilestone -> Icons.Rounded.EmojiEvents
                                else -> Icons.Rounded.CardGiftcard
                            },
                            contentDescription = null,
                            tint = if (isClaimed) lingoColors.emeraldDark else quest.accent
                        )
                    }
                    Column {
                        Text(
                            text = quest.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = quest.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = "${quest.current}/${quest.target}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = quest.accent
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = frac.coerceAtLeast(0.03f)
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isClaimed) lingoColors.emerald else quest.accent)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isTr) {
                        "Ödül: +${quest.rewardXp} XP  •  +${quest.rewardCoins} Altın"
                    } else {
                        "Reward: +${quest.rewardXp} XP  •  +${quest.rewardCoins} Gold"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                when {
                    isClaimed -> {
                        Text(
                            text = if (isTr) "SANDIK ALINDI ✓" else "CLAIMED ✓",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = lingoColors.emeraldDark
                        )
                    }
                    isDone -> {
                        TactileButton(
                            onClick = onClaim,
                            containerColor = lingoColors.amberGold,
                            shadowColor = lingoColors.amberGoldDark,
                            contentColor = Color.Black,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("claim_quest_${quest.id}")
                        ) {
                            Text(if (isTr) "SANDIĞI AÇ" else "CLAIM CHEST")
                        }
                    }
                    else -> {
                        Text(
                            text = if (isTr) "Devam Ediyor" else "In Progress",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
