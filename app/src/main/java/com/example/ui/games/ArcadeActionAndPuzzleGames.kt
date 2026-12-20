package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

/**
 * 1) Köstebek Yakala (Whack-a-Mole)
 */
@Composable
fun WhackAMoleGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    var activeSlot by remember { mutableIntStateOf(4) }
    var isBomb by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(16) }

    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            activeSlot = Random.nextInt(9)
            isBomb = Random.nextInt(5) == 0
            delay(750L)
            timeLeft--
        }
        onFinished(score.coerceAtLeast(25))
    }

    ArcadeScaffoldShell(
        title = "Köstebek Yakala",
        subtitle = "Altın köstebeklere dokun, bombalardan kaç!",
        leftBadge = "Skor: $score",
        rightBadge = "${timeLeft}s"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until 3) {
                        val idx = row * 3 + col
                        val lit = idx == activeSlot
                        Surface(
                            onClick = {
                                if (lit) {
                                    score = if (isBomb) (score - 15).coerceAtLeast(0) else score + 18
                                    activeSlot = -1
                                }
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                lit && isBomb -> lingoColors.wrongBg
                                lit -> lingoColors.amberGoldSoft
                                else -> lingoColors.navyContainer
                            },
                            border = BorderStroke(
                                2.dp,
                                if (lit) (if (isBomb) lingoColors.coral else lingoColors.amberGold) else lingoColors.border
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(88.dp)
                                .testTag("mole_slot_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = when {
                                        lit && isBomb -> "💣"
                                        lit -> "🐹"
                                        else -> "🕳️"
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
}

/**
 * 2) Yıldız & Meteor Yağmuru (Meteor Catcher Canvas)
 */
@Composable
fun MeteorCatcherGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    var basketX by remember { mutableFloatStateOf(0.5f) }
    var fallX by remember { mutableFloatStateOf(0.5f) }
    var fallY by remember { mutableFloatStateOf(0.05f) }
    var fallBomb by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var roundsLeft by remember { mutableIntStateOf(12) }

    LaunchedEffect(Unit) {
        while (roundsLeft > 0) {
            delay(28L)
            fallY += 0.022f
            if (fallY >= 0.84f) {
                val caught = abs(fallX - basketX) < 0.16f
                if (caught) {
                    score = if (fallBomb) (score - 10).coerceAtLeast(0) else score + 20
                }
                roundsLeft--
                fallY = 0.05f
                fallX = 0.12f + Random.nextFloat() * 0.76f
                fallBomb = Random.nextInt(4) == 0
            }
        }
        onFinished(score.coerceAtLeast(30))
    }

    ArcadeScaffoldShell(
        title = "Yıldız Yağmuru",
        subtitle = "Sepeti sürükle, yıldızları yakala, meteorlardan kaç!",
        leftBadge = "Skor: $score",
        rightBadge = "Kalan: $roundsLeft"
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = lingoColors.navyDeep,
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        basketX = (basketX + dragAmount.x / size.width).coerceIn(0.12f, 0.88f)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val objPos = Offset(size.width * fallX, size.height * fallY)
                drawCircle(
                    color = if (fallBomb) Color(0xFFFF5252) else Color(0xFFFFD54F),
                    radius = 22.dp.toPx(),
                    center = objPos
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.45f),
                    radius = 8.dp.toPx(),
                    center = objPos + Offset(-6f, -6f)
                )
                val bx = size.width * basketX
                val by = size.height * 0.86f
                drawRoundRect(
                    color = Color(0xFF26C6DA),
                    topLeft = Offset(bx - 48.dp.toPx(), by),
                    size = Size(96.dp.toPx(), 18.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
                )
            }
        }
    }
}

/**
 * 3) Balon Patlatma Avı (Balloon Pop)
 */
@Composable
fun BalloonPopGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val targets = remember { listOf("🎈 +20", "🌟 +35", "💣 -10", "🎈 +20", "🎁 +30", "🎈 +20") }
    var values by remember { mutableStateOf(targets.shuffled()) }
    var score by remember { mutableIntStateOf(0) }
    var popsRemaining by remember { mutableIntStateOf(10) }

    ArcadeScaffoldShell(
        title = "Balon Patlatma Avı",
        subtitle = "Ödül balonlarına hızla dokun, bombalara basma!",
        leftBadge = "Skor: $score",
        rightBadge = "Hak: $popsRemaining"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            values.chunked(2).forEachIndexed { r, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEachIndexed { c, label ->
                        val isTrap = label.startsWith("💣")
                        Surface(
                            onClick = {
                                val delta = when {
                                    isTrap -> -10
                                    label.contains("35") -> 35
                                    label.contains("30") -> 30
                                    else -> 20
                                }
                                score = (score + delta).coerceAtLeast(0)
                                popsRemaining--
                                if (popsRemaining <= 0) {
                                    onFinished(score.coerceAtLeast(35))
                                } else {
                                    values = targets.shuffled()
                                }
                            },
                            shape = RoundedCornerShape(22.dp),
                            color = if (isTrap) lingoColors.wrongBg else lingoColors.skyCyanSoft,
                            border = BorderStroke(
                                2.dp,
                                if (isTrap) lingoColors.coral else lingoColors.skyCyanDark
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(86.dp)
                                .testTag("balloon_btn_${r}_$c")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isTrap) lingoColors.wrongText else lingoColors.navyDeep
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 4) Işık Hızı Refleks Testi (Reaction Tap)
 */
@Composable
fun ReactionTapGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    var round by remember { mutableIntStateOf(1) }
    var state by remember { mutableStateOf("WAIT") } // WAIT, GO, EARLY
    var startMs by remember { mutableStateOf(0L) }
    var totalScore by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("Yeşil olunca hemen dokun!") }

    LaunchedEffect(round, state) {
        if (state == "WAIT") {
            delay(900L + Random.nextLong(1100L))
            startMs = System.currentTimeMillis()
            state = "GO"
        }
    }

    ArcadeScaffoldShell(
        title = "Işık Hızı Refleks Testi",
        subtitle = "5 turda yeşili görünce refleks hızını göster!",
        leftBadge = "Tur: $round/5",
        rightBadge = "Skor: $totalScore"
    ) {
        Surface(
            onClick = {
                when (state) {
                    "WAIT" -> {
                        state = "EARLY"
                        feedback = "Çok erken bastın! Bekle..."
                    }
                    "EARLY" -> {
                        state = "WAIT"
                        feedback = "Hazır ol..."
                    }
                    "GO" -> {
                        val ms = (System.currentTimeMillis() - startMs).coerceAtLeast(80L)
                        val pts = when {
                            ms < 280L -> 35
                            ms < 450L -> 25
                            else -> 15
                        }
                        totalScore += pts
                        feedback = "${ms} ms! +$pts puan"
                        if (round >= 5) {
                            onFinished(totalScore.coerceAtLeast(35))
                        } else {
                            round++
                            state = "WAIT"
                        }
                    }
                }
            },
            shape = RoundedCornerShape(24.dp),
            color = when (state) {
                "GO" -> lingoColors.emerald
                "EARLY" -> lingoColors.coral
                else -> lingoColors.navyDeep
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .testTag("reaction_pad")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = when (state) {
                        "GO" -> "ŞİMDİ DOKUN! ⚡"
                        "EARLY" -> "ERKEN BASTIN! Tekrar Hazırlan"
                        else -> "BEKLE... ⏳"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = feedback,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * 5) Zıpzıp Hoppy Kuşu (Flappy Hoppy Mini Canvas)
 */
@Composable
fun FlappyHoppyGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    var birdY by remember { mutableFloatStateOf(0.5f) }
    var velocity by remember { mutableFloatStateOf(0f) }
    var gateX by remember { mutableFloatStateOf(0.95f) }
    var gateGapY by remember { mutableFloatStateOf(0.45f) }
    var score by remember { mutableIntStateOf(0) }
    var gatesPassed by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (gatesPassed < 8) {
            delay(30L)
            velocity += 0.0045f
            birdY = (birdY + velocity).coerceIn(0.06f, 0.94f)
            gateX -= 0.024f
            if (gateX < 0.25f && gateX > 0.14f) {
                if (abs(birdY - gateGapY) < 0.20f) {
                    // safe in gap
                }
            }
            if (gateX <= 0f) {
                if (abs(birdY - gateGapY) < 0.22f) {
                    score += 22
                } else {
                    score += 8
                }
                gatesPassed++
                gateX = 1.0f
                gateGapY = 0.26f + Random.nextFloat() * 0.48f
            }
        }
        onFinished(score.coerceAtLeast(35))
    }

    ArcadeScaffoldShell(
        title = "Zıpzıp Hoppy",
        subtitle = "Ekrana dokunarak Hoppy'yi zümrüt kapılardan geçir!",
        leftBadge = "Skor: $score",
        rightBadge = "Kapı: $gatesPassed/8"
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = lingoColors.navyDeep,
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .pointerInput(Unit) {
                    detectTapGestures {
                        velocity = -0.042f
                    }
                }
                .testTag("flappy_hoppy_canvas")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gx = size.width * gateX
                val gapCenter = size.height * gateGapY
                val gapHalf = size.height * 0.18f

                // Top & bottom emerald pipes
                drawRect(
                    color = Color(0xFF10B981),
                    topLeft = Offset(gx - 18.dp.toPx(), 0f),
                    size = Size(36.dp.toPx(), (gapCenter - gapHalf).coerceAtLeast(0f))
                )
                drawRect(
                    color = Color(0xFF10B981),
                    topLeft = Offset(gx - 18.dp.toPx(), gapCenter + gapHalf),
                    size = Size(36.dp.toPx(), (size.height - (gapCenter + gapHalf)).coerceAtLeast(0f))
                )
                // Hoppy Bird
                val birdPos = Offset(size.width * 0.2f, size.height * birdY)
                drawCircle(
                    color = Color(0xFF26C6DA),
                    radius = 18.dp.toPx(),
                    center = birdPos
                )
                drawCircle(
                    color = Color(0xFFFFD54F),
                    radius = 6.dp.toPx(),
                    center = birdPos + Offset(12.dp.toPx(), 0f)
                )
            }
        }
    }
}

/**
 * 6) Renk Hafıza Dizisi (Simon Says)
 */
@Composable
fun SimonSaysGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val pads = listOf(lingoColors.coral, lingoColors.emerald, lingoColors.amberGold, lingoColors.royalBlue)
    val sequence = remember { List(5) { Random.nextInt(4) } }
    var stage by remember { mutableIntStateOf(2) }
    var highlighted by remember { mutableIntStateOf(-1) }
    var showing by remember { mutableStateOf(true) }
    var finished by remember { mutableStateOf(false) }
    var inputPos by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }

    LaunchedEffect(stage, showing) {
        if (showing && !finished) {
            delay(350L)
            val safeStage = stage.coerceAtMost(sequence.size)
            for (i in 0 until safeStage) {
                highlighted = sequence[i]
                delay(420L)
                highlighted = -1
                delay(180L)
            }
            showing = false
        }
    }

    ArcadeScaffoldShell(
        title = "Renk Hafıza Dizisi",
        subtitle = if (showing) "Sırayı dikkatlice izle..." else "Şimdi aynı sırayla renklere dokun!",
        leftBadge = "Seviye: ${stage - 1}/4",
        rightBadge = "Skor: $score"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (r in 0 until 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (c in 0 until 2) {
                        val idx = r * 2 + c
                        val isLit = highlighted == idx
                        Surface(
                            onClick = {
                                if (!showing && !finished && inputPos < stage && inputPos < sequence.size) {
                                    if (sequence[inputPos] == idx) {
                                        score += 18
                                        inputPos++
                                        if (inputPos >= stage) {
                                            if (stage >= sequence.size) {
                                                finished = true
                                                onFinished(score.coerceAtLeast(45))
                                            } else {
                                                stage++
                                                inputPos = 0
                                                showing = true
                                            }
                                        }
                                    } else {
                                        finished = true
                                        onFinished(score.coerceAtLeast(25))
                                    }
                                }
                            },
                            shape = RoundedCornerShape(22.dp),
                            color = if (isLit) pads[idx] else pads[idx].copy(alpha = 0.36f),
                            border = BorderStroke(3.dp, pads[idx]),
                            modifier = Modifier
                                .weight(1f)
                                .height(110.dp)
                                .testTag("simon_pad_$idx")
                        ) {}
                    }
                }
            }
        }
    }
}

/**
 * 7) Hızlı Matematik Düellosu (Math Sprint)
 */
@Composable
fun MathSprintGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    var round by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var a by remember { mutableIntStateOf(Random.nextInt(4, 15)) }
    var b by remember { mutableIntStateOf(Random.nextInt(3, 12)) }
    val correct = a + b
    val options = remember(round, a, b) {
        setOf(correct, correct + 2, (correct - 3).coerceAtLeast(1), correct + 5).shuffled()
    }

    ArcadeScaffoldShell(
        title = "Hızlı Matematik Düellosu",
        subtitle = "5 hızlı toplama sorusunu çöz, kulübüne puan ekle!",
        leftBadge = "Soru: $round/5",
        rightBadge = "Skor: $score"
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = lingoColors.navyDeep,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "$a + $b = ?",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 28.dp)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            options.forEach { opt ->
                TactileButton(
                    onClick = {
                        if (opt == correct) score += 24 else score += 5
                        if (round >= 5) {
                            onFinished(score)
                        } else {
                            round++
                            a = Random.nextInt(5, 22)
                            b = Random.nextInt(4, 18)
                        }
                    },
                    containerColor = lingoColors.royalBlue,
                    shadowColor = lingoColors.royalBlueDark,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("$opt", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

/**
 * 8) Üç Taş (XOX) Arenası (Tic Tac Toe)
 */
@Composable
fun TicTacToeGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val board = remember { mutableStateListOf(*Array(9) { "" }) }
    var statusText by remember { mutableStateOf("Hamleni yap (X)") }
    var finished by remember { mutableStateOf(false) }

    fun checkWinner(b: List<String>): String? {
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (line in lines) {
            val first = b[line[0]]
            if (first.isNotEmpty() && first == b[line[1]] && first == b[line[2]]) return first
        }
        return if (b.all { it.isNotEmpty() }) "DRAW" else null
    }

    ArcadeScaffoldShell(
        title = "Üç Taş (XOX) Arenası",
        subtitle = statusText,
        leftBadge = "Sen: X",
        rightBadge = "Bot: O"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val mark = board[idx]
                        Surface(
                            onClick = {
                                if (!finished && mark.isEmpty()) {
                                    board[idx] = "X"
                                    val w1 = checkWinner(board)
                                    if (w1 != null) {
                                        finished = true
                                        onFinished(if (w1 == "X") 100 else 55)
                                    } else {
                                        val emptyIdx = board.indices.filter { board[it].isEmpty() }.randomOrNull()
                                        if (emptyIdx == null) {
                                            finished = true
                                            onFinished(55)
                                        } else {
                                            board[emptyIdx] = "O"
                                            val w2 = checkWinner(board)
                                            if (w2 != null) {
                                                finished = true
                                                onFinished(if (w2 == "O") 35 else 55)
                                            }
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = when (mark) {
                                "X" -> lingoColors.selectedBg
                                "O" -> lingoColors.wrongBg
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(2.dp, lingoColors.border),
                            modifier = Modifier
                                .weight(1f)
                                .height(82.dp)
                                .testTag("xox_cell_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = mark,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (mark == "X") lingoColors.royalBlue else lingoColors.coral
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 9) Taş Kağıt Makas Turnuvası (Rock Paper Scissors Arena)
 */
@Composable
fun RpsArenaGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val choices = listOf("🪨 Taş", "📄 Kağıt", "✂️ Makas")
    var round by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var lastResult by remember { mutableStateOf("Hamleni seç!") }

    ArcadeScaffoldShell(
        title = "Taş Kağıt Makas Turnuvası",
        subtitle = lastResult,
        leftBadge = "El: $round/5",
        rightBadge = "Skor: $score"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            choices.forEachIndexed { idx, label ->
                TactileButton(
                    onClick = {
                        val bot = Random.nextInt(3)
                        val pts = when {
                            idx == bot -> {
                                lastResult = "Berabere! Bot: ${choices[bot]} (+12)"
                                12
                            }
                            (idx == 0 && bot == 2) || (idx == 1 && bot == 0) || (idx == 2 && bot == 1) -> {
                                lastResult = "Kazandın! Bot: ${choices[bot]} (+25)"
                                25
                            }
                            else -> {
                                lastResult = "Bot kazandı: ${choices[bot]} (+6)"
                                6
                            }
                        }
                        score += pts
                        if (round >= 5) onFinished(score) else round++
                    },
                    containerColor = lingoColors.indigo,
                    shadowColor = lingoColors.indigoDark,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/**
 * 10) Sayı & Sembol Örüntüsü (Pattern Sequence)
 */
@Composable
fun PatternSequenceGame(onFinished: (Int) -> Unit) {
    val lingoColors = LocalLingoColors.current
    val puzzles = remember {
        listOf(
            Triple("2, 4, 6, 8, ?", "10", listOf("9", "10", "12", "14")),
            Triple("5, 10, 15, 20, ?", "25", listOf("22", "24", "25", "30")),
            Triple("3, 6, 12, 24, ?", "48", listOf("36", "48", "42", "54")),
            Triple("100, 90, 80, 70, ?", "60", listOf("50", "55", "60", "65"))
        )
    }
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val current = puzzles[idx]

    ArcadeScaffoldShell(
        title = "Sayı Örüntü Ustası",
        subtitle = "Sıradaki sayıyı bul!",
        leftBadge = "Soru: ${idx + 1}/${puzzles.size}",
        rightBadge = "Skor: $score"
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = lingoColors.navyDeep,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = current.first,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = lingoColors.amberGoldSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 24.dp, horizontal = 12.dp)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            current.third.forEach { opt ->
                TactileButton(
                    onClick = {
                        if (opt == current.second) score += 26 else score += 6
                        if (idx >= puzzles.lastIndex) onFinished(score) else idx++
                    },
                    containerColor = lingoColors.emerald,
                    shadowColor = lingoColors.emeraldDark,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(opt, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
internal fun ArcadeScaffoldShell(
    title: String,
    subtitle: String,
    leftBadge: String,
    rightBadge: String,
    content: @Composable () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = lingoColors.amberGoldSoft,
                border = BorderStroke(1.5.dp, lingoColors.amberGold)
            ) {
                Text(
                    text = leftBadge,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = lingoColors.amberGoldDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = lingoColors.selectedBg,
                border = BorderStroke(1.5.dp, lingoColors.royalBlue)
            ) {
                Text(
                    text = rightBadge,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = lingoColors.royalBlue,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        content()
    }
}
