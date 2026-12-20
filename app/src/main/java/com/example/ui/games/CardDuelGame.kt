package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors

private data class PlayingCard(
    val rank: String,
    val suit: String,
    val isRed: Boolean,
    val baseValue: Int
)

private fun createShuffledDeck(): MutableList<PlayingCard> {
    val ranks = listOf(
        "A" to 11, "2" to 2, "3" to 3, "4" to 4, "5" to 5, "6" to 6, "7" to 7,
        "8" to 8, "9" to 9, "10" to 10, "J" to 10, "Q" to 10, "K" to 10
    )
    val suits = listOf(
        "♠" to false,
        "♥" to true,
        "♦" to true,
        "♣" to false
    )
    return suits.flatMap { (suit, red) ->
        ranks.map { (rank, value) -> PlayingCard(rank, suit, red, value) }
    }.shuffled().toMutableList()
}

private fun handTotal(cards: List<PlayingCard>): Int {
    var total = cards.sumOf { it.baseValue }
    var aces = cards.count { it.rank == "A" }
    while (total > 21 && aces > 0) {
        total -= 10
        aces--
    }
    return total
}

@Composable
fun CardDuelGame(
    onFinished: (basePoints: Int) -> Unit
) {
    val lingoColors = LocalLingoColors.current

    var round by remember { mutableIntStateOf(1) }
    var totalScore by remember { mutableIntStateOf(0) }
    var stake by remember { mutableIntStateOf(20) }

    val deck = remember { createShuffledDeck() }

    fun drawCard(): PlayingCard {
        if (deck.isEmpty()) deck.addAll(createShuffledDeck())
        return deck.removeFirstOrNull() ?: PlayingCard("A", "♠", false, 11)
    }

    var playerHand by remember { mutableStateOf(listOf(drawCard(), drawCard())) }
    var dealerHand by remember { mutableStateOf(listOf(drawCard(), drawCard())) }
    var roundDone by remember { mutableStateOf(false) }
    var roundMessage by remember { mutableStateOf<String?>(null) }
    var playerWonRound by remember { mutableStateOf<Boolean?>(null) }

    val playerTotal = handTotal(playerHand)
    val dealerTotal = handTotal(dealerHand)

    fun resolveRound(finalDealer: List<PlayingCard>) {
        val pVal = handTotal(playerHand)
        val dVal = handTotal(finalDealer)
        roundDone = true
        when {
            pVal > 21 -> {
                playerWonRound = false
                roundMessage = "21'i geçtin ($pVal)! Robo-Usta eli kazandı."
                totalScore += 5
            }
            dVal > 21 || pVal > dVal -> {
                playerWonRound = true
                val bonus = if (pVal == 21) stake + 10 else stake
                totalScore += bonus
                roundMessage = if (pVal == 21) "21 Blackjack! +$bonus puan kazandın!" else "Tebrikler! Eli kazandın (+$bonus PTS)"
            }
            pVal == dVal -> {
                playerWonRound = null
                totalScore += 10
                roundMessage = "Berabere ($pVal - $dVal)! +10 Teselli Puanı."
            }
            else -> {
                playerWonRound = false
                totalScore += 5
                roundMessage = "Robo-Usta $dVal ile kazandı. +5 Katılım Puanı."
            }
        }
    }

    fun startNextRoundOrFinish() {
        if (round >= 3) {
            onFinished(totalScore.coerceAtLeast(25))
        } else {
            round++
            stake = 20
            playerHand = listOf(drawCard(), drawCard())
            dealerHand = listOf(drawCard(), drawCard())
            roundDone = false
            roundMessage = null
            playerWonRound = null
        }
    }

    Column(
        modifier = Modifier
            .widthIn(max = 580.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // HUD
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(10.dp), color = lingoColors.selectedBg) {
                Text(
                    text = "El $round / 3 • Ödül: $stake",
                    style = MaterialTheme.typography.labelLarge,
                    color = lingoColors.royalBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Surface(shape = RoundedCornerShape(10.dp), color = lingoColors.amberGoldSoft) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = lingoColors.amberGoldDark, modifier = Modifier.size(16.dp))
                    Text(
                        text = "$totalScore PTS",
                        style = MaterialTheme.typography.labelLarge,
                        color = lingoColors.amberGoldDark
                    )
                }
            }
        }

        // Robo-Usta Hand
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = lingoColors.royalBlueDark,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ROBO-USTA ELİ", style = MaterialTheme.typography.labelLarge, color = lingoColors.amberGoldSoft)
                    Text(
                        text = if (roundDone) "Toplam: $dealerTotal" else "Açık: ${dealerHand.firstOrNull()?.baseValue ?: 0}+?",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    dealerHand.forEachIndexed { idx, card ->
                        CardTileView(card = card, hidden = !roundDone && idx > 0)
                    }
                }
            }
        }

        // Player Hand
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, lingoColors.royalBlue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("SENİN ELİN", style = MaterialTheme.typography.labelLarge, color = lingoColors.royalBlue)
                    Text(
                        text = "Toplam: $playerTotal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (playerTotal > 21) lingoColors.coral else lingoColors.emeraldDark
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    playerHand.forEach { card ->
                        CardTileView(card = card, hidden = false)
                    }
                }
            }
        }

        if (roundMessage != null) {
            val bg = when (playerWonRound) {
                true -> lingoColors.correctBg
                false -> lingoColors.wrongBg
                null -> lingoColors.selectedBg
            }
            val border = when (playerWonRound) {
                true -> lingoColors.correctBorder
                false -> lingoColors.wrongBorder
                null -> lingoColors.royalBlue
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = bg,
                border = BorderStroke(1.5.dp, border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = roundMessage.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(14.dp)
                )
            }

            TactileButton(
                onClick = ::startNextRoundOrFinish,
                fillWidth = true,
                containerColor = lingoColors.emerald,
                shadowColor = lingoColors.emeraldDark,
                modifier = Modifier.testTag("card_next_round_button")
            ) {
                Text(if (round < 3) "SONRAKİ EL (${round + 1}/3)" else "SKORU KAYDET")
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TactileButton(
                    onClick = {
                        val updated = playerHand + drawCard()
                        playerHand = updated
                        if (handTotal(updated) >= 21) {
                            resolveRound(dealerHand)
                        }
                    },
                    containerColor = lingoColors.royalBlue,
                    shadowColor = lingoColors.royalBlueDark,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("card_hit_button")
                ) {
                    Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("KART ÇEK")
                }

                TactileButton(
                    onClick = {
                        val mutableDealer = dealerHand.toMutableList()
                        while (handTotal(mutableDealer) < 17) {
                            mutableDealer.add(drawCard())
                        }
                        dealerHand = mutableDealer
                        resolveRound(mutableDealer)
                    },
                    containerColor = lingoColors.emerald,
                    shadowColor = lingoColors.emeraldDark,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("card_stand_button")
                ) {
                    Text("DUR")
                }
            }

            if (playerHand.size == 2 && stake == 20) {
                TactileButton(
                    onClick = {
                        stake = 40
                        val updated = playerHand + drawCard()
                        playerHand = updated
                        val mutableDealer = dealerHand.toMutableList()
                        while (handTotal(mutableDealer) < 17) {
                            mutableDealer.add(drawCard())
                        }
                        dealerHand = mutableDealer
                        resolveRound(mutableDealer)
                    },
                    fillWidth = true,
                    containerColor = lingoColors.amberGold,
                    shadowColor = lingoColors.amberGoldDark,
                    contentColor = Color.Black,
                    modifier = Modifier.testTag("card_double_button")
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("2x ÇİFTLE & ÇEK")
                }
            }
        }
    }
}

@Composable
private fun CardTileView(card: PlayingCard, hidden: Boolean) {
    val lingoColors = LocalLingoColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (hidden) lingoColors.royalBlue else Color.White,
        border = BorderStroke(1.5.dp, if (hidden) lingoColors.amberGold else lingoColors.border),
        modifier = Modifier.size(width = 62.dp, height = 88.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            if (hidden) {
                Text(
                    text = "★",
                    style = MaterialTheme.typography.headlineSmall,
                    color = lingoColors.amberGoldSoft
                )
            } else {
                val ink = if (card.isRed) Color(0xFFDC2626) else Color(0xFF0F172A)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = card.rank,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ink
                    )
                    Text(
                        text = card.suit,
                        style = MaterialTheme.typography.titleLarge,
                        color = ink
                    )
                }
            }
        }
    }
}
