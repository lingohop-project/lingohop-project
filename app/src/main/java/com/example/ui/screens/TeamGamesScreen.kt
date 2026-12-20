package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Grid3x3
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppUiLanguage
import com.example.data.CourseData
import com.example.data.FlashcardItem
import com.example.data.StudyTeamDoc
import com.example.ui.components.TactileButton
import com.example.ui.games.AngrySlingshotGame
import com.example.ui.games.BalloonPopGame
import com.example.ui.games.BrickBreakerGame
import com.example.ui.games.CardDuelGame
import com.example.ui.games.CategoryOddOneOutGame
import com.example.ui.games.FlappyHoppyGame
import com.example.ui.games.HangmanDuelGame
import com.example.ui.games.HigherLowerGame
import com.example.ui.games.MathSprintGame
import com.example.ui.games.MemoryFlipGameContent
import com.example.ui.games.MeteorCatcherGame
import com.example.ui.games.MissingLetterGame
import com.example.ui.games.PatternSequenceGame
import com.example.ui.games.PenaltyKickGame
import com.example.ui.games.ReactionTapGame
import com.example.ui.games.RpsArenaGame
import com.example.ui.games.SafeCrackerGame
import com.example.ui.games.ScrambledWordGame
import com.example.ui.games.SimonSaysGame
import com.example.ui.games.SpinWheelGame
import com.example.ui.games.TicTacToeGame
import com.example.ui.games.TreasureChestGame
import com.example.ui.games.TrueOrFalseVocabGame
import com.example.ui.games.TurboCarGame
import com.example.ui.games.WhackAMoleGame
import com.example.ui.games.WordBlitzGameContent
import com.example.ui.theme.LocalLingoColors

private enum class ClubGameMode {
    HUB,
    ANGRY_BIRDS,
    TURBO_CAR,
    CARD_DUEL,
    BRICK_BREAKER,
    WORD_BLITZ,
    MEMORY_FLIP,
    WHACK_A_MOLE,
    METEOR_CATCHER,
    BALLOON_POP,
    REACTION_TAP,
    FLAPPY_HOPPY,
    SCRAMBLED_WORD,
    HANGMAN_DUEL,
    TRUE_OR_FALSE,
    MISSING_LETTER,
    ODD_ONE_OUT,
    SIMON_SAYS,
    MATH_SPRINT,
    TIC_TAC_TOE,
    RPS_ARENA,
    PATTERN_SEQUENCE,
    HIGHER_LOWER,
    TREASURE_CHEST,
    PENALTY_KICK,
    SAFE_CRACKER,
    SPIN_WHEEL,
    RESULT
}

private enum class GameCategory(val labelTr: String, val labelEn: String) {
    ALL("Tümü (26)", "All (26)"),
    ACTION("Aksiyon", "Action"),
    WORD("Kelime & Dil", "Words"),
    PUZZLE("Zeka & Sayı", "Logic"),
    CHANCE("Şans & Spor", "Arcade")
}

private data class ArcadeGameMeta(
    val mode: ClubGameMode,
    val category: GameCategory,
    val title: String,
    val description: String,
    val baseRewardPts: Int,
    val icon: ImageVector,
    val accent: Color,
    val accentDark: Color,
    val ctaLabel: String,
    val testTag: String
)

@Composable
fun TeamGamesScreen(
    team: StudyTeamDoc?,
    course: CourseData,
    isUserPro: Boolean,
    uiLangCode: String,
    onScoreClubPoints: (clubPoints: Int, personalXp: Int) -> Unit,
    onViewClubsLeaderboard: () -> Unit,
    onExit: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val isTurkish = AppUiLanguage.fromCode(uiLangCode) == AppUiLanguage.TR
    val multiplier = if (isUserPro) 2 else 1

    var mode by remember { mutableStateOf(ClubGameMode.HUB) }
    var selectedCategory by remember { mutableStateOf(GameCategory.ALL) }
    var lastEarnedClubPoints by remember { mutableIntStateOf(0) }
    var lastEarnedXp by remember { mutableIntStateOf(0) }
    var lastGameTitle by remember { mutableStateOf("") }

    BackHandler {
        if (mode == ClubGameMode.HUB) onExit() else mode = ClubGameMode.HUB
    }

    val allFlashcards = remember(course) {
        course.units.flatMap { it.flashcards }.ifEmpty {
            listOf(
                FlashcardItem("f1", "Hello", "Selamlaşma", "Merhaba", ""),
                FlashcardItem("f2", "Thank you", "İfade", "Teşekkür ederim", ""),
                FlashcardItem("f3", "Good morning", "Selamlaşma", "Günaydın", ""),
                FlashcardItem("f4", "See you soon", "Veda", "Yakında görüşürüz", "")
            )
        }
    }

    val catalog = remember(lingoColors) {
        listOf(
            // Original 6
            ArcadeGameMeta(ClubGameMode.ANGRY_BIRDS, GameCategory.ACTION, "Kızgın Kuş Sapanı", "Sapanı çek, açını ayarla ve yeşil hedefleri vur!", 90, Icons.Rounded.GpsFixed, lingoColors.coral, lingoColors.coralDark, "SAPANI ÇEK", "play_angry_birds_button"),
            ArcadeGameMeta(ClubGameMode.TURBO_CAR, GameCategory.ACTION, "Turbo Yarışçı", "3 şeritli otobanda trafikten kaç ve Nitro kalkanı kap!", 100, Icons.Rounded.DirectionsCar, lingoColors.royalBlue, lingoColors.royalBlueDark, "YARIŞA BAŞLA", "play_turbo_car_button"),
            ArcadeGameMeta(ClubGameMode.CARD_DUEL, GameCategory.CHANCE, "Kart Düellosu 21", "Robo-Usta'ya karşı 21'e yaklaş ve puanları katla!", 80, Icons.Rounded.Style, lingoColors.emerald, lingoColors.emeraldDark, "KART ÇEK", "play_card_duel_button"),
            ArcadeGameMeta(ClubGameMode.BRICK_BREAKER, GameCategory.ACTION, "Tuğla Kırıcı Arena", "Enerji topunu sektir, renkli tuğlaları temizle!", 110, Icons.Rounded.Extension, lingoColors.indigo, lingoColors.indigoDark, "ARENAYA GİR", "play_brick_breaker_button"),
            ArcadeGameMeta(ClubGameMode.WORD_BLITZ, GameCategory.WORD, "Hızlı Kelime Avı", "5 hızlı kelime sorusunu süre dolmadan çöz!", 70, Icons.Rounded.Bolt, lingoColors.emerald, lingoColors.emeraldDark, "KELİME AVI", "play_word_blitz_button"),
            ArcadeGameMeta(ClubGameMode.MEMORY_FLIP, GameCategory.WORD, "Hafıza Kartı Eşleştirme", "Kartları en az hamlede çevirip eşleştir!", 60, Icons.Rounded.GridView, lingoColors.amberGold, lingoColors.amberGoldDark, "EŞLEŞTİR", "play_memory_match_button"),
            // 20 New Playable Minigames
            ArcadeGameMeta(ClubGameMode.WHACK_A_MOLE, GameCategory.ACTION, "Köstebek Yakala", "Altın köstebeklere hızla bas, bombalardan kaç!", 95, Icons.Rounded.Pets, lingoColors.amberGold, lingoColors.amberGoldDark, "OYNA", "play_whack_mole_button"),
            ArcadeGameMeta(ClubGameMode.METEOR_CATCHER, GameCategory.ACTION, "Yıldız Yağmuru", "Sepetini kaydırarak gökten düşen yıldızları topla!", 95, Icons.Rounded.Star, lingoColors.skyCyan, lingoColors.skyCyanDark, "YILDIZ TOPLA", "play_meteor_catcher_button"),
            ArcadeGameMeta(ClubGameMode.BALLOON_POP, GameCategory.ACTION, "Balon Patlatma Avı", "Ödüllü balonları patlat, tuzaklara dokunma!", 90, Icons.Rounded.Celebration, lingoColors.berryRose, lingoColors.berryRoseDark, "PATLAT", "play_balloon_pop_button"),
            ArcadeGameMeta(ClubGameMode.REACTION_TAP, GameCategory.ACTION, "Işık Hızı Refleks Testi", "Yeşil ışığı gördüğün milisaniyede dokun!", 85, Icons.Rounded.Timer, lingoColors.emerald, lingoColors.emeraldDark, "TEST ET", "play_reaction_tap_button"),
            ArcadeGameMeta(ClubGameMode.FLAPPY_HOPPY, GameCategory.ACTION, "Zıpzıp Hoppy", "Hoppy'yi zümrüt boruların arasından uçur!", 110, Icons.Rounded.Flight, lingoColors.skyCyan, lingoColors.skyCyanDark, "UÇUR", "play_flappy_hoppy_button"),
            ArcadeGameMeta(ClubGameMode.SCRAMBLED_WORD, GameCategory.WORD, "Harf Çorbası (Anagram)", "Karışık harfleri sırayla seçip kelimeyi kur!", 90, Icons.Rounded.Abc, lingoColors.indigo, lingoColors.indigoDark, "ÇÖZ", "play_scrambled_word_button"),
            ArcadeGameMeta(ClubGameMode.HANGMAN_DUEL, GameCategory.WORD, "Kelime Kurtarma", "Canın bitmeden gizli kelimenin harflerini bul!", 85, Icons.Rounded.Spellcheck, lingoColors.royalBlue, lingoColors.royalBlueDark, "KURTAR", "play_hangman_button"),
            ArcadeGameMeta(ClubGameMode.TRUE_OR_FALSE, GameCategory.WORD, "Doğru mu Yanlış mı?", "Kelime-anlam eşleşmelerine yıldırım hızıyla karar ver!", 80, Icons.Rounded.FactCheck, lingoColors.emerald, lingoColors.emeraldDark, "KARAR VER", "play_true_false_button"),
            ArcadeGameMeta(ClubGameMode.MISSING_LETTER, GameCategory.WORD, "Eksik Harfi Bul", "Kelimenin ortasındaki kayıp harfi tamamla!", 85, Icons.Rounded.Quiz, lingoColors.coral, lingoColors.coralDark, "TAMAMLA", "play_missing_letter_button"),
            ArcadeGameMeta(ClubGameMode.ODD_ONE_OUT, GameCategory.WORD, "Farklı Olanı Bul", "4 kelime içinden gruba uymayanı yakala!", 80, Icons.Rounded.Search, lingoColors.indigo, lingoColors.indigoDark, "YAKALA", "play_odd_one_out_button"),
            ArcadeGameMeta(ClubGameMode.SIMON_SAYS, GameCategory.PUZZLE, "Renk Hafıza Dizisi", "Yanan renk sırasını aklında tut ve tekrarla!", 95, Icons.Rounded.Palette, lingoColors.berryRose, lingoColors.berryRoseDark, "İZLE & TEKRARLA", "play_simon_says_button"),
            ArcadeGameMeta(ClubGameMode.MATH_SPRINT, GameCategory.PUZZLE, "Hızlı Matematik Düellosu", "Art arda gelen işlemleri hatasız çöz!", 90, Icons.Rounded.Calculate, lingoColors.royalBlue, lingoColors.royalBlueDark, "HESAPLA", "play_math_sprint_button"),
            ArcadeGameMeta(ClubGameMode.TIC_TAC_TOE, GameCategory.PUZZLE, "Üç Taş (XOX) Arenası", "Strateji tahtasında LingoBot'a karşı kazan!", 100, Icons.Rounded.Grid3x3, lingoColors.coral, lingoColors.coralDark, "XOX OYNA", "play_tic_tac_toe_button"),
            ArcadeGameMeta(ClubGameMode.RPS_ARENA, GameCategory.CHANCE, "Taş Kağıt Makas", "5 ellik düelloda robot rakibini alt et!", 80, Icons.Rounded.Psychology, lingoColors.indigo, lingoColors.indigoDark, "DÜELLO", "play_rps_arena_button"),
            ArcadeGameMeta(ClubGameMode.PATTERN_SEQUENCE, GameCategory.PUZZLE, "Sayı Örüntü Ustası", "Sayı dizisinin mantığını çöz ve sonraki adımı bul!", 95, Icons.Rounded.AutoAwesome, lingoColors.emerald, lingoColors.emeraldDark, "MANTIK ÇÖZ", "play_pattern_seq_button"),
            ArcadeGameMeta(ClubGameMode.HIGHER_LOWER, GameCategory.CHANCE, "Büyük mü Küçük mü?", "Sıradaki iskambil kartını tahmin edip seri yap!", 90, Icons.Rounded.SwapVert, lingoColors.amberGold, lingoColors.amberGoldDark, "TAHMİN ET", "play_higher_lower_button"),
            ArcadeGameMeta(ClubGameMode.TREASURE_CHEST, GameCategory.CHANCE, "Hazine Sandığı Avı", "Doğru sandıkları aç, örümcek tuzaklarından kaç!", 100, Icons.Rounded.EmojiEvents, lingoColors.amberGold, lingoColors.amberGoldDark, "SANDIK AÇ", "play_treasure_chest_button"),
            ArcadeGameMeta(ClubGameMode.PENALTY_KICK, GameCategory.CHANCE, "Süper Penaltı Atışı", "5 şutta köşeyi seç, kaleciyi avla!", 95, Icons.Rounded.SportsSoccer, lingoColors.emerald, lingoColors.emeraldDark, "ŞUT ÇEK", "play_penalty_kick_button"),
            ArcadeGameMeta(ClubGameMode.SAFE_CRACKER, GameCategory.PUZZLE, "Şifre Kırıcı Kasa", "Büyük/küçük ipuçlarıyla gizli kasa rakamını bul!", 95, Icons.Rounded.LockOpen, lingoColors.navyDeep, Color(0xFF1F2A44), "KASAYI AÇ", "play_safe_cracker_button"),
            ArcadeGameMeta(ClubGameMode.SPIN_WHEEL, GameCategory.CHANCE, "Şans Çarkı Turnuvası", "Renkli çarkı 3 kez çevir, ekstra kulüp puanı kap!", 110, Icons.Rounded.Casino, lingoColors.berryRose, lingoColors.berryRoseDark, "ÇARKI ÇEVİR", "play_spin_wheel_button")
        )
    }

    val filteredGames = remember(catalog, selectedCategory) {
        if (selectedCategory == GameCategory.ALL) catalog
        else catalog.filter { it.category == selectedCategory }
    }

    fun finishMiniGame(title: String, basePoints: Int) {
        val totalPts = (basePoints * multiplier).coerceAtLeast(15)
        val personalXp = (totalPts / 2).coerceAtLeast(10)
        lastEarnedClubPoints = totalPts
        lastEarnedXp = personalXp
        lastGameTitle = title
        onScoreClubPoints(totalPts, personalXp)
        mode = ClubGameMode.RESULT
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(color = lingoColors.navyDeep, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = { if (mode == ClubGameMode.HUB) onExit() else mode = ClubGameMode.HUB },
                                modifier = Modifier.size(48.dp).testTag("team_games_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = if (isTurkish) "Geri" else "Back",
                                    tint = Color.White
                                )
                            }
                            Column {
                                Text(
                                    text = team?.name ?: if (isTurkish) "LingoHop Oyun Salonu" else "LingoHop Arcade",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isTurkish) "${catalog.size} Mini Oyun • XP & Kulüp Puanı" else "${catalog.size} Arcade Games • XP & Club Points",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isUserPro) lingoColors.amberGold else lingoColors.coral,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = if (isUserPro) "PRO 2x PUAN" else "1x PUAN",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isUserPro) Color.Black else Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth().height(3.dp).background(lingoColors.emerald)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (mode) {
                ClubGameMode.HUB -> {
                    LazyColumn(
                        modifier = Modifier.widthIn(max = 580.dp).fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "arcade_score_hero") {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = lingoColors.navyDeep,
                                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (team != null) "KULÜP SKORU" else "SERBEST OYUN MODU • ${catalog.size} OYUN",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = lingoColors.amberGoldSoft
                                        )
                                        Text(
                                            text = if (team != null) "${team.totalTeamXp} PTS" else "XP & ALTIN KAZAN",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = if (team != null) "${team.clubGamesPlayed} kulüp oyunu oynandı"
                                            else "Aksiyon, kelime, bulmaca ve şans oyunlarıyla puan topla!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = lingoColors.amberGold,
                                        modifier = Modifier.size(46.dp)
                                    )
                                }
                            }
                        }

                        item(key = "arcade_category_filter") {
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GameCategory.entries.forEach { cat ->
                                    val selected = cat == selectedCategory
                                    Surface(
                                        onClick = { selectedCategory = cat },
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (selected) lingoColors.emerald else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.5.dp, if (selected) lingoColors.emeraldDark else lingoColors.border)
                                    ) {
                                        Text(
                                            text = if (isTurkish) cat.labelTr else cat.labelEn,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }

                        items(filteredGames, key = { it.mode.name }) { item ->
                            val rewardPts = item.baseRewardPts * multiplier
                            ClubGameChoiceCard(
                                title = item.title,
                                description = item.description,
                                rewardLabel = if (isUserPro) "+$rewardPts PTS (PRO 2x)" else "+$rewardPts PTS",
                                icon = item.icon,
                                accent = item.accent,
                                accentDark = item.accentDark,
                                ctaLabel = item.ctaLabel,
                                testTag = item.testTag,
                                onClick = { mode = item.mode }
                            )
                        }
                    }
                }

                ClubGameMode.ANGRY_BIRDS -> AngrySlingshotGame { finishMiniGame("Kızgın Kuş Sapanı", it) }
                ClubGameMode.TURBO_CAR -> TurboCarGame { finishMiniGame("Turbo Yarışçı", it) }
                ClubGameMode.CARD_DUEL -> CardDuelGame { finishMiniGame("Kart Düellosu 21", it) }
                ClubGameMode.BRICK_BREAKER -> BrickBreakerGame { finishMiniGame("Tuğla Kırıcı Arena", it) }
                ClubGameMode.WORD_BLITZ -> WordBlitzGameContent(allFlashcards, isTurkish) { finishMiniGame("Hızlı Kelime Avı", it) }
                ClubGameMode.MEMORY_FLIP -> MemoryFlipGameContent(allFlashcards, isTurkish) { finishMiniGame("Hafıza Kartı Eşleştirme", it) }
                ClubGameMode.WHACK_A_MOLE -> WhackAMoleGame { finishMiniGame("Köstebek Yakala", it) }
                ClubGameMode.METEOR_CATCHER -> MeteorCatcherGame { finishMiniGame("Yıldız Yağmuru", it) }
                ClubGameMode.BALLOON_POP -> BalloonPopGame { finishMiniGame("Balon Patlatma Avı", it) }
                ClubGameMode.REACTION_TAP -> ReactionTapGame { finishMiniGame("Işık Hızı Refleks", it) }
                ClubGameMode.FLAPPY_HOPPY -> FlappyHoppyGame { finishMiniGame("Zıpzıp Hoppy", it) }
                ClubGameMode.SCRAMBLED_WORD -> ScrambledWordGame(allFlashcards) { finishMiniGame("Harf Çorbası", it) }
                ClubGameMode.HANGMAN_DUEL -> HangmanDuelGame(allFlashcards) { finishMiniGame("Kelime Kurtarma", it) }
                ClubGameMode.TRUE_OR_FALSE -> TrueOrFalseVocabGame(allFlashcards) { finishMiniGame("Doğru mu Yanlış mı?", it) }
                ClubGameMode.MISSING_LETTER -> MissingLetterGame(allFlashcards) { finishMiniGame("Eksik Harfi Bul", it) }
                ClubGameMode.ODD_ONE_OUT -> CategoryOddOneOutGame { finishMiniGame("Farklı Olanı Bul", it) }
                ClubGameMode.SIMON_SAYS -> SimonSaysGame { finishMiniGame("Renk Hafıza Dizisi", it) }
                ClubGameMode.MATH_SPRINT -> MathSprintGame { finishMiniGame("Hızlı Matematik", it) }
                ClubGameMode.TIC_TAC_TOE -> TicTacToeGame { finishMiniGame("Üç Taş XOX", it) }
                ClubGameMode.RPS_ARENA -> RpsArenaGame { finishMiniGame("Taş Kağıt Makas", it) }
                ClubGameMode.PATTERN_SEQUENCE -> PatternSequenceGame { finishMiniGame("Sayı Örüntü Ustası", it) }
                ClubGameMode.HIGHER_LOWER -> HigherLowerGame { finishMiniGame("Büyük mü Küçük mü?", it) }
                ClubGameMode.TREASURE_CHEST -> TreasureChestGame { finishMiniGame("Hazine Sandığı Avı", it) }
                ClubGameMode.PENALTY_KICK -> PenaltyKickGame { finishMiniGame("Süper Penaltı", it) }
                ClubGameMode.SAFE_CRACKER -> SafeCrackerGame { finishMiniGame("Şifre Kırıcı Kasa", it) }
                ClubGameMode.SPIN_WHEEL -> SpinWheelGame { finishMiniGame("Şans Çarkı", it) }
                ClubGameMode.RESULT -> GameResultView(
                    team = team,
                    gameTitle = lastGameTitle,
                    clubPoints = lastEarnedClubPoints,
                    personalXp = lastEarnedXp,
                    onViewClubsLeaderboard = onViewClubsLeaderboard,
                    onPlayAnother = { mode = ClubGameMode.HUB }
                )
            }
        }
    }
}

@Composable
private fun ClubGameChoiceCard(
    title: String,
    description: String,
    rewardLabel: String,
    icon: ImageVector,
    accent: Color,
    accentDark: Color,
    ctaLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, lingoColors.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (accent == lingoColors.navyDeep) Color.White else accentDark,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.15f),
                        modifier = Modifier.padding(top = 3.dp)
                    ) {
                        Text(
                            text = rewardLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (accent == lingoColors.navyDeep) lingoColors.royalBlue else accentDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            TactileButton(
                onClick = onClick,
                fillWidth = true,
                containerColor = accent,
                shadowColor = accentDark,
                contentColor = if (accent == lingoColors.amberGold) Color.Black else Color.White,
                modifier = Modifier.testTag(testTag)
            ) {
                Text(ctaLabel)
            }
        }
    }
}

@Composable
private fun GameResultView(
    team: StudyTeamDoc?,
    gameTitle: String,
    clubPoints: Int,
    personalXp: Int,
    onViewClubsLeaderboard: () -> Unit,
    onPlayAnother: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    Column(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(92.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(lingoColors.emerald)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(52.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (team != null) "Kulüp Puanı Eklendi!" else "Oyun Tamamlandı!",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (team != null) "$gameTitle • ${team.name}" else gameTitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = lingoColors.amberGoldSoft,
                border = BorderStroke(1.5.dp, lingoColors.amberGold),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("+$clubPoints", style = MaterialTheme.typography.headlineMedium, color = lingoColors.amberGoldDark, fontWeight = FontWeight.ExtraBold)
                    Text(if (team != null) "KULÜP PUANI" else "OYUN SKORU", style = MaterialTheme.typography.labelMedium, color = lingoColors.amberGoldDark)
                }
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = lingoColors.selectedBg,
                border = BorderStroke(1.5.dp, lingoColors.royalBlue),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("+$personalXp XP", style = MaterialTheme.typography.headlineMedium, color = lingoColors.royalBlue, fontWeight = FontWeight.ExtraBold)
                    Text("KİŞİSEL XP", style = MaterialTheme.typography.labelMedium, color = lingoColors.royalBlue)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        TactileButton(
            onClick = onViewClubsLeaderboard,
            fillWidth = true,
            containerColor = lingoColors.royalBlue,
            shadowColor = lingoColors.royalBlueDark,
            modifier = Modifier.testTag("view_club_leaderboard_button")
        ) {
            Icon(Icons.Rounded.Leaderboard, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("SIRALAMAYI GÖR")
        }

        Spacer(modifier = Modifier.height(12.dp))
        TactileButton(
            onClick = onPlayAnother,
            fillWidth = true,
            containerColor = MaterialTheme.colorScheme.surface,
            shadowColor = lingoColors.border,
            borderColor = lingoColors.border,
            contentColor = lingoColors.royalBlue
        ) {
            Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("BAŞKA OYUN OYNA (26 OYUN)")
        }
    }
}
