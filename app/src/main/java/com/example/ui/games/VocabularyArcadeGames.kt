package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FlashcardItem
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.theme.LocalLingoColors
import kotlinx.coroutines.delay

private data class BlitzQuestion(
    val term: String,
    val correctMeaning: String,
    val options: List<String>
)

private data class MemoryTile(
    val tileId: Int,
    val pairId: String,
    val label: String
)

@Composable
fun WordBlitzGameContent(
    cards: List<FlashcardItem>,
    isTurkish: Boolean,
    onFinished: (basePoints: Int) -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val questions = remember(cards) {
        val pool = if (cards.size >= 4) cards else cards + listOf(
            FlashcardItem("ex1", "Good night", "Greeting", "İyi geceler", ""),
            FlashcardItem("ex2", "Excuse me", "Phrase", "Affedersiniz", ""),
            FlashcardItem("ex3", "How much?", "Question", "Ne kadar?", ""),
            FlashcardItem("ex4", "No problem", "Reply", "Sorun değil", "")
        )
        pool.shuffled().take(5).map { target ->
            val distractors = pool.filter { it.id != target.id }.shuffled().take(3).map {
                it.meaning.substringBefore(".")
            }
            val correct = target.meaning.substringBefore(".")
            BlitzQuestion(
                term = target.term,
                correctMeaning = correct,
                options = (distractors + correct).shuffled()
            )
        }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeftMs by remember { mutableIntStateOf(12_000) }
    var selectedOption by remember { mutableStateOf<String?>(null) }

    val question = questions[currentIndex]

    LaunchedEffect(currentIndex, selectedOption) {
        if (selectedOption != null) {
            delay(500L)
            if (currentIndex < questions.lastIndex) {
                currentIndex++
                selectedOption = null
                timeLeftMs = 12_000
            } else {
                onFinished(score.coerceAtLeast(15))
            }
            return@LaunchedEffect
        }
        while (timeLeftMs > 0) {
            delay(100L)
            timeLeftMs = (timeLeftMs - 100).coerceAtLeast(0)
        }
        selectedOption = "__TIMEOUT__"
    }

    val timerFraction = (timeLeftMs / 12_000f).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isTurkish) "Soru ${currentIndex + 1}/${questions.size}" else "Round ${currentIndex + 1} of ${questions.size}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = lingoColors.amberGoldSoft
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = timerFraction.coerceAtLeast(0.02f)
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (timerFraction > 0.3f) lingoColors.emerald else lingoColors.coral)
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = lingoColors.royalBlue,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isTurkish) "DOĞRU ANLAMI SEÇ" else "PICK THE MATCHING MEANING",
                    style = MaterialTheme.typography.labelMedium,
                    color = lingoColors.amberGoldSoft
                )
                Text(
                    text = question.term,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        question.options.forEachIndexed { idx, opt ->
            val isChosen = selectedOption == opt
            val isCorrectOpt = opt == question.correctMeaning
            val bg = when {
                selectedOption == null -> MaterialTheme.colorScheme.surface
                isCorrectOpt -> lingoColors.correctBg
                isChosen -> lingoColors.wrongBg
                else -> MaterialTheme.colorScheme.surface
            }
            val border = when {
                selectedOption == null -> lingoColors.border
                isCorrectOpt -> lingoColors.correctBorder
                isChosen -> lingoColors.wrongBorder
                else -> lingoColors.border
            }

            TactileSurfaceCard(
                onClick = {
                    if (selectedOption == null) {
                        selectedOption = opt
                        if (isCorrectOpt) {
                            score += 12 + ((timeLeftMs / 3000) * 2)
                        }
                    }
                },
                fillWidth = true,
                containerColor = bg,
                borderColor = border,
                modifier = Modifier.testTag("blitz_option_$idx")
            ) {
                Text(
                    text = opt,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun MemoryFlipGameContent(
    cards: List<FlashcardItem>,
    isTurkish: Boolean,
    onFinished: (basePoints: Int) -> Unit
) {
    val lingoColors = LocalLingoColors.current

    val tiles = remember(cards) {
        val chosen = cards.shuffled().take(4)
        chosen.flatMapIndexed { idx, c ->
            listOf(
                MemoryTile(idx * 2, c.id, c.term),
                MemoryTile(idx * 2 + 1, c.id, c.meaning.substringBefore(".").take(36))
            )
        }.shuffled()
    }

    var firstPickedId by remember { mutableStateOf<Int?>(null) }
    var secondPickedId by remember { mutableStateOf<Int?>(null) }
    var matchedPairIds by remember { mutableStateOf(emptySet<String>()) }
    var moves by remember { mutableIntStateOf(0) }

    LaunchedEffect(firstPickedId, secondPickedId) {
        val aId = firstPickedId
        val bId = secondPickedId
        if (aId != null && bId != null) {
            val a = tiles.firstOrNull { it.tileId == aId }
            val b = tiles.firstOrNull { it.tileId == bId }
            if (a != null && b != null && a.pairId == b.pairId) {
                val updatedMatched = matchedPairIds + a.pairId
                matchedPairIds = updatedMatched
                firstPickedId = null
                secondPickedId = null
                if (updatedMatched.size >= 4) {
                    delay(350L)
                    val bonus = (10 - moves).coerceAtLeast(0) * 3
                    onFinished(45 + bonus)
                }
            } else {
                delay(650L)
                firstPickedId = null
                secondPickedId = null
            }
        }
    }

    Column(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isTurkish) "Eşleşen: ${matchedPairIds.size}/4" else "Matched: ${matchedPairIds.size}/4 Pairs",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = lingoColors.selectedBg
            ) {
                Text(
                    text = if (isTurkish) "$moves Hamle" else "$moves Moves",
                    style = MaterialTheme.typography.labelLarge,
                    color = lingoColors.royalBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(tiles, key = { _, tile -> tile.tileId }) { idx, tile ->
                val isMatched = tile.pairId in matchedPairIds
                val isRevealed = isMatched || tile.tileId == firstPickedId || tile.tileId == secondPickedId

                TactileSurfaceCard(
                    onClick = {
                        if (!isRevealed && secondPickedId == null) {
                            if (firstPickedId == null) {
                                firstPickedId = tile.tileId
                            } else {
                                secondPickedId = tile.tileId
                                moves++
                            }
                        }
                    },
                    fillWidth = true,
                    containerColor = when {
                        isMatched -> lingoColors.correctBg
                        isRevealed -> lingoColors.selectedBg
                        else -> lingoColors.royalBlue
                    },
                    borderColor = when {
                        isMatched -> lingoColors.correctBorder
                        isRevealed -> lingoColors.royalBlue
                        else -> lingoColors.royalBlueDark
                    },
                    horizontalArrangement = Arrangement.Center,
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier
                        .height(106.dp)
                        .testTag("memory_tile_$idx")
                ) {
                    Text(
                        text = if (isRevealed) tile.label else "?",
                        style = if (isRevealed) MaterialTheme.typography.labelLarge else MaterialTheme.typography.headlineMedium,
                        color = if (isRevealed) MaterialTheme.colorScheme.onSurface else Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
