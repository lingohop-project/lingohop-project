package com.example.ui.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.FlashcardItem
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors
import kotlin.random.Random

private fun sanitizeCardPool(cards: List<FlashcardItem>): List<FlashcardItem> {
    val clean = cards.filter { it.term.length in 3..10 && !it.term.contains(" ") && it.meaning.isNotBlank() }
    return if (clean.size >= 4) clean else listOf(
        FlashcardItem("df1", "APPLE", "Fruit", "Elma", ""),
        FlashcardItem("df2", "WATER", "Drink", "Su", ""),
        FlashcardItem("df3", "HOUSE", "Place", "Ev", ""),
        FlashcardItem("df4", "TRAIN", "Travel", "Tren", ""),
        FlashcardItem("df5", "HAPPY", "Feeling", "Mutlu", ""),
        FlashcardItem("df6", "BOOK", "Object", "Kitap", "")
    )
}

/**
 * 11) Harf Çorbası (Scrambled Word Anagram)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScrambledWordGame(cards: List<FlashcardItem>, onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val pool = remember(cards) { sanitizeCardPool(cards).shuffled().take(4) }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val item = pool[round]
    val target = item.term.uppercase()
    val letters = remember(round) { target.toList().shuffled().mapIndexed { i, ch -> i to ch } }
    val pickedIndices = remember(round) { mutableStateListOf<Int>() }
    val formed = pickedIndices.joinToString("") { idx -> letters[idx].second.toString() }

    ArcadeScaffoldShell(
        title = "Harf Çorbası (Anagram)",
        subtitle = "İpucu: ${item.meaning.substringBefore(".")}",
        leftBadge = "Kelime: ${round + 1}/${pool.size}",
        rightBadge = "Skor: $score"
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = lingoColors.navyDeep,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = formed.ifEmpty { "_ ".repeat(target.length) },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = lingoColors.amberGoldSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(22.dp)
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            letters.forEach { (idx, ch) ->
                val used = idx in pickedIndices
                TactileButton(
                    onClick = {
                        if (!used) {
                            pickedIndices.add(idx)
                            val candidate = pickedIndices.joinToString("") { i -> letters[i].second.toString() }
                            if (candidate.length == target.length) {
                                score += if (candidate == target) 30 else 8
                                if (round >= pool.lastIndex) onFinished(score) else round++
                            }
                        }
                    },
                    enabled = !used,
                    containerColor = lingoColors.emerald,
                    shadowColor = lingoColors.emeraldDark
                ) {
                    Text(ch.toString(), fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

/**
 * 12) Kelime Tahmin Kurtarma (Hangman Duel)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HangmanDuelGame(cards: List<FlashcardItem>, onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val pool = remember(cards) { sanitizeCardPool(cards).shuffled().take(3) }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(5) }
    val item = pool[round]
    val target = item.term.uppercase()
    val guessed = remember(round) { mutableStateListOf<Char>() }
    val candidateKeys = remember(round) {
        (target.toSet() + listOf('E', 'A', 'R', 'T', 'S', 'O', 'L')).take(10).shuffled()
    }

    val masked = target.map { if (it in guessed) it else '_' }.joinToString(" ")

    ArcadeScaffoldShell(
        title = "Kelime Kurtarma",
        subtitle = "Anlam: ${item.meaning.substringBefore(".")}",
        leftBadge = "Can: ❤️ $lives",
        rightBadge = "Skor: $score"
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = lingoColors.navyDeep,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = masked,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(22.dp)
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            candidateKeys.forEach { ch ->
                val done = ch in guessed
                TactileButton(
                    onClick = {
                        if (!done) {
                            guessed.add(ch)
                            if (ch in target) score += 10 else lives--
                            val solved = target.all { it in guessed }
                            if (solved || lives <= 0) {
                                if (solved) score += 20
                                if (round >= pool.lastIndex || lives <= 0) {
                                    onFinished(score.coerceAtLeast(30))
                                } else {
                                    round++
                                }
                            }
                        }
                    },
                    enabled = !done,
                    containerColor = lingoColors.royalBlue,
                    shadowColor = lingoColors.royalBlueDark
                ) {
                    Text(ch.toString())
                }
            }
        }
    }
}

/**
 * 13) Doğru mu Yanlış mı? (True or False Vocab)
 */
@Composable
fun TrueOrFalseVocabGame(cards: List<FlashcardItem>, onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val pool = remember(cards) { sanitizeCardPool(cards) }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val shown = remember(round) {
        val c = pool[round % pool.size]
        val truth = Random.nextBoolean()
        val shownMeaning = if (truth) c.meaning else pool.firstOrNull { it.id != c.id }?.meaning ?: c.meaning
        Triple(c.term, shownMeaning.substringBefore("."), truth)
    }

    ArcadeScaffoldShell(
        title = "Doğru mu Yanlış mı?",
        subtitle = "Kelime ile anlamı eşleşiyor mu?",
        leftBadge = "Tur: ${round + 1}/6",
        rightBadge = "Skor: $score"
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = lingoColors.navyDeep,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(shown.first, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Text("=", style = MaterialTheme.typography.titleLarge, color = lingoColors.amberGold)
                Text(shown.second, style = MaterialTheme.typography.titleLarge, color = lingoColors.skyCyanSoft)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TactileButton(
                onClick = {
                    score += if (shown.third) 22 else 4
                    if (round >= 5) onFinished(score) else round++
                },
                containerColor = lingoColors.emerald,
                shadowColor = lingoColors.emeraldDark,
                modifier = Modifier.weight(1f)
            ) { Text("DOĞRU ✓") }
            TactileButton(
                onClick = {
                    score += if (!shown.third) 22 else 4
                    if (round >= 5) onFinished(score) else round++
                },
                containerColor = lingoColors.coral,
                shadowColor = lingoColors.coralDark,
                modifier = Modifier.weight(1f)
            ) { Text("YANLIŞ ✗") }
        }
    }
}

/**
 * 14) Eksik Harf Tamamlama (Missing Letter)
 */
@Composable
fun MissingLetterGame(cards: List<FlashcardItem>, onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val pool = remember(cards) { sanitizeCardPool(cards).shuffled().take(5) }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val item = pool[round]
    val upper = item.term.uppercase()
    val hideIdx = (upper.length / 2).coerceIn(0, upper.lastIndex)
    val missingChar = upper[hideIdx]
    val masked = upper.replaceRange(hideIdx, hideIdx + 1, "_")
    val options = remember(round) {
        (setOf(missingChar) + listOf('A', 'E', 'I', 'O', 'U', 'R', 'N')).take(4).shuffled()
    }

    ArcadeScaffoldShell(
        title = "Eksik Harfi Bul",
        subtitle = "Anlam: ${item.meaning.substringBefore(".")}",
        leftBadge = "Kelime: ${round + 1}/${pool.size}",
        rightBadge = "Skor: $score"
    ) {
        Surface(shape = RoundedCornerShape(20.dp), color = lingoColors.navyDeep, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = masked,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(24.dp)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { ch ->
                TactileButton(
                    onClick = {
                        score += if (ch == missingChar) 24 else 6
                        if (round >= pool.lastIndex) onFinished(score) else round++
                    },
                    containerColor = lingoColors.indigo,
                    shadowColor = lingoColors.indigoDark,
                    modifier = Modifier.weight(1f)
                ) { Text(ch.toString()) }
            }
        }
    }
}

/**
 * 15) Farklı Olanı Bul (Odd One Out)
 */
@Composable
fun CategoryOddOneOutGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val rounds = remember {
        listOf(
            Pair("Elma, Muz, Portakal, Otobüs", "Otobüs") to listOf("Elma", "Muz", "Portakal", "Otobüs"),
            Pair("Kırmızı, Mavi, Köpek, Yeşil", "Köpek") to listOf("Kırmızı", "Mavi", "Köpek", "Yeşil"),
            Pair("Pazartesi, Masa, Cuma, Pazar", "Masa") to listOf("Pazartesi", "Masa", "Cuma", "Pazar"),
            Pair("Doktor, Pilot, Öğretmen, Çilek", "Çilek") to listOf("Doktor", "Pilot", "Öğretmen", "Çilek")
        )
    }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val (meta, opts) = rounds[round]

    ArcadeScaffoldShell(
        title = "Farklı Olanı Bul",
        subtitle = "Gruptan anlamca farklı olan kelimeyi seç!",
        leftBadge = "Soru: ${round + 1}/${rounds.size}",
        rightBadge = "Skor: $score"
    ) {
        opts.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { word ->
                    TactileButton(
                        onClick = {
                            score += if (word == meta.second) 26 else 6
                            if (round >= rounds.lastIndex) onFinished(score) else round++
                        },
                        containerColor = lingoColors.royalBlue,
                        shadowColor = lingoColors.royalBlueDark,
                        modifier = Modifier.weight(1f)
                    ) { Text(word) }
                }
            }
        }
    }
}

/**
 * 16) Büyük mü Küçük mü? (Higher or Lower Card)
 */
@Composable
fun HigherLowerGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    var currentCard by remember { mutableIntStateOf(Random.nextInt(3, 11)) }
    var turn by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("Sıradaki kart bundan büyük mü küçük mü?") }

    fun guess(higher: Boolean) {
        val next = Random.nextInt(1, 14)
        val win = if (higher) next >= currentCard else next <= currentCard
        score += if (win) 24 else 6
        note = if (win) "Bildin! Kart $next çıktı (+24)" else "Kart $next çıktı (+6)"
        currentCard = next
        if (turn >= 5) onFinished(score) else turn++
    }

    ArcadeScaffoldShell(
        title = "Büyük mü Küçük mü?",
        subtitle = note,
        leftBadge = "El: $turn/5",
        rightBadge = "Skor: $score"
    ) {
        Surface(shape = RoundedCornerShape(22.dp), color = lingoColors.navyDeep, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "🃏 $currentCard",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.ExtraBold,
                color = lingoColors.amberGoldSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(28.dp)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TactileButton(
                onClick = { guess(false) },
                containerColor = lingoColors.coral,
                shadowColor = lingoColors.coralDark,
                modifier = Modifier.weight(1f)
            ) { Text("DAHA KÜÇÜK ↓") }
            TactileButton(
                onClick = { guess(true) },
                containerColor = lingoColors.emerald,
                shadowColor = lingoColors.emeraldDark,
                modifier = Modifier.weight(1f)
            ) { Text("DAHA BÜYÜK ↑") }
        }
    }
}

/**
 * 17) Hazine Sandığı Avı (Treasure Hunt 3x3)
 */
@Composable
fun TreasureChestGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val traps = remember { setOf(Random.nextInt(9), Random.nextInt(9)) }
    val opened = remember { mutableStateListOf<Int>() }
    var score by remember { mutableIntStateOf(0) }
    var picksLeft by remember { mutableIntStateOf(5) }

    ArcadeScaffoldShell(
        title = "Hazine Sandığı Avı",
        subtitle = "5 sandık aç, altınları topla ve tuzaklardan kaç!",
        leftBadge = "Hak: $picksLeft",
        rightBadge = "Skor: $score"
    ) {
        for (r in 0 until 3) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (c in 0 until 3) {
                    val idx = r * 3 + c
                    val isOpen = idx in opened
                    val isTrap = idx in traps
                    Surface(
                        onClick = {
                            if (!isOpen && picksLeft > 0) {
                                opened.add(idx)
                                score += if (isTrap) 5 else 26
                                picksLeft--
                                if (picksLeft <= 0) onFinished(score)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isOpen && isTrap -> lingoColors.wrongBg
                            isOpen -> lingoColors.amberGoldSoft
                            else -> lingoColors.navyContainer
                        },
                        border = BorderStroke(2.dp, lingoColors.border),
                        modifier = Modifier.weight(1f).height(84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = when {
                                    isOpen && isTrap -> "🕸️"
                                    isOpen -> "💎"
                                    else -> "🧰"
                                },
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 18) Süper Penaltı Atışı (Penalty Kick)
 */
@Composable
fun PenaltyKickGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    var kick by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("Köşeni seç ve kaleciye şut çek!") }

    fun shoot(dir: Int) {
        val keeper = Random.nextInt(3)
        if (dir != keeper) {
            score += 28
            note = "GOOOL! ⚽ Kaleci ters köşeye yattı! (+28)"
        } else {
            score += 6
            note = "Kaleci kurtardı! 🧤 (+6)"
        }
        if (kick >= 5) onFinished(score) else kick++
    }

    ArcadeScaffoldShell(
        title = "Süper Penaltı Atışı",
        subtitle = note,
        leftBadge = "Şut: $kick/5",
        rightBadge = "Skor: $score"
    ) {
        Surface(shape = RoundedCornerShape(20.dp), color = lingoColors.emeraldDark, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "🥅   🧤   🥅",
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 32.dp)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TactileButton(onClick = { shoot(0) }, modifier = Modifier.weight(1f)) { Text("⬅️ SOL") }
            TactileButton(onClick = { shoot(1) }, modifier = Modifier.weight(1f)) { Text("⬆️ ORTA") }
            TactileButton(onClick = { shoot(2) }, modifier = Modifier.weight(1f)) { Text("SAĞ ➡️") }
        }
    }
}

/**
 * 19) Şifre Kırıcı Kasa (Safe Cracker)
 */
@Composable
fun SafeCrackerGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val secret = remember { Random.nextInt(1, 10) }
    var triesLeft by remember { mutableIntStateOf(4) }
    var hint by remember { mutableStateOf("1–9 arası gizli rakamı tahmin et!") }
    var score by remember { mutableIntStateOf(0) }

    ArcadeScaffoldShell(
        title = "Şifre Kırıcı Kasa",
        subtitle = hint,
        leftBadge = "Hak: $triesLeft",
        rightBadge = "Skor: $score"
    ) {
        for (r in 0 until 3) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (c in 1..3) {
                    val num = r * 3 + c
                    TactileButton(
                        onClick = {
                            if (num == secret) {
                                score += 90 + triesLeft * 10
                                onFinished(score)
                            } else {
                                triesLeft--
                                score += 10
                                hint = if (num < secret) "Daha BÜYÜK bir rakam dene ↑" else "Daha KÜÇÜK bir rakam dene ↓"
                                if (triesLeft <= 0) onFinished(score.coerceAtLeast(30))
                            }
                        },
                        containerColor = lingoColors.navyDeep,
                        shadowColor = lingoColors.navyContainer,
                        modifier = Modifier.weight(1f)
                    ) { Text("$num", color = Color.White, fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
    }
}

/**
 * 20) Şans Çarkı Turnuvası (Spin Wheel)
 */
@Composable
fun SpinWheelGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    var spinsLeft by remember { mutableIntStateOf(3) }
    var score by remember { mutableIntStateOf(0) }
    var targetAngle by remember { mutableFloatStateOf(0f) }
    val animatedAngle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = tween(650),
        label = "wheel_spin"
    )
    var lastPrize by remember { mutableStateOf("Çarkı çevir ve kulüp puanı kazan!") }

    ArcadeScaffoldShell(
        title = "Şans Çarkı Turnuvası",
        subtitle = lastPrize,
        leftBadge = "Çevirme: $spinsLeft",
        rightBadge = "Skor: $score"
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth().height(210.dp)
        ) {
            Canvas(modifier = Modifier.size(180.dp)) {
                val colors = listOf(
                    Color(0xFFEF4444), Color(0xFFF59E0B),
                    Color(0xFF10B981), Color(0xFF3B82F6),
                    Color(0xFF8B5CF6), Color(0xFFEC4899)
                )
                rotate(animatedAngle) {
                    colors.forEachIndexed { idx, col ->
                        drawArc(
                            color = col,
                            startAngle = idx * 60f,
                            sweepAngle = 60f,
                            useCenter = true
                        )
                    }
                }
                drawCircle(color = Color.White, radius = 20.dp.toPx())
            }
        }

        TactileButton(
            onClick = {
                targetAngle += 360f + Random.nextInt(120, 420)
                val reward = listOf(35, 50, 75, 100).random()
                score += reward
                spinsLeft--
                lastPrize = "Tebrikler! +$reward Puan!"
                if (spinsLeft <= 0) onFinished(score)
            },
            fillWidth = true,
            containerColor = lingoColors.amberGold,
            shadowColor = lingoColors.amberGoldDark,
            contentColor = Color.Black,
            modifier = Modifier.testTag("spin_wheel_button")
        ) {
            Text(if (spinsLeft == 1) "SON KEZ ÇEVİR VE BİTİR" else "ÇARKI ÇEVİR 🎯")
        }
    }
}
