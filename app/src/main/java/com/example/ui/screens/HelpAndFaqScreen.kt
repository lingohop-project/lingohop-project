package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HelpCenter
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.ai.GeminiChatMessage
import com.example.ai.GeminiHelpState
import com.example.ui.components.LuxuryAccentHairline
import com.example.ui.components.TactileButton
import com.example.ui.components.luxuryAtmosphere
import com.example.ui.components.luxuryHeaderBackground
import com.example.ui.theme.LocalLingoColors

private data class FaqEntry(
    val id: String,
    val question: String,
    val answer: String
)

private val faqItems = listOf(
    FaqEntry(
        id = "faq_pro",
        question = "Mağaza abonelikleri, Plus, Pro ve Özel Ders ücretli mi?",
        answer = "Evet! Maskot Hoppy ile 1'e 1 Özel Ders Pass aylık ₺15, LingoHop Plus Gamepass enflasyon güncellemeli aylık ₺59 (10 kişilik kulüp ve 1.5x XP) ve Premium Pro Gamepass aylık ₺119 (sınırsız kulüp, 2x Kulüp Puanı + Özel Ders dahil) olarak Google Play Store üzerinden sunulur."
    ),
    FaqEntry(
        id = "faq_play",
        question = "Google Play ile ödeme ve abonelik iptali nasıl çalışır?",
        answer = "Tıpkı popüler oyunlarda olduğu gibi 'Google Play ile Al' butonuna bastığında resmi Google Play ödeme penceresi açılır. İptal etmek istediğinde Google Play Store > Ödemeler ve Abonelikler > Abonelikler bölümünden yönetebilirsin."
    ),
    FaqEntry(
        id = "faq_games",
        question = "Oyun Salonundaki 6 oyun nasıl puan ve ödül verir?",
        answer = "Ana sayfadaki veya Takımlar sekmesindeki Oyun Salonunda 6 oyun bulunur: Kızgın Kuş Sapanı, Turbo Yarışçı (Araba Oyunu), Kart Düellosu 21, Tuğla Kırıcı Arena, Hızlı Kelime Avı ve Hafıza Kartları. Her oyun hem kişisel XP/Altın hem de kulübün için Kulüp Sıralama Puanı kazandırır!"
    ),
    FaqEntry(
        id = "faq_clubs",
        question = "Kulüp (Takım) kurma ve 3 üye sınırı nasıl işler?",
        answer = "Takımlar sekmesinden ücretsiz olarak kulüp kurabilir veya 6 haneli davet koduyla katılabilirsin. Ücretsiz kurulan kulüpler en fazla 3 üye alabilir; Pro Gamepass sahiplerinin kulüpleri ise sınırsız (∞) üyeye açıktır."
    ),
    FaqEntry(
        id = "faq_hearts",
        question = "Günlük 5 Kalp sistemi nasıl çalışır?",
        answer = "Her gün hesabına otomatik olarak 5 Kalp tanımlanır. Bir aşamada yanlış yaptığında ilk hata uyarı verir (1/2); 2 kez üst üste veya toplamda her 2 hata yaptığında 1 kalp gider. Kalplerin biterse bile o ana kadarki XP ve Altınları alırsın; üst çubuktaki Kalp simgesine dokunarak kalplerini yenileyebilirsin."
    ),
    FaqEntry(
        id = "faq_privacy",
        question = "Çerezler, Kullanım Şartları ve verilerim güvende mi?",
        answer = "Uygulamamız yalnızca Google ile güvenli oturum açma, ders ilerlemesi senkronizasyonu ve Play Store abonelik doğrulama çerez/belirteçlerini kullanır. Reklam amaçlı üçüncü taraf izleme çerezi yoktur."
    )
)

@Composable
fun HelpAndFaqScreen(
    geminiMessages: List<GeminiChatMessage>,
    geminiHelpState: GeminiHelpState,
    onSendGeminiMessage: (String) -> Unit,
    onClearGeminiChat: () -> Unit,
    onOpenLegalSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Gemini AI Help, 1 = SSS (FAQ)

    Column(
        modifier = modifier
            .fillMaxSize()
            .luxuryAtmosphere(
                baseColor = MaterialTheme.colorScheme.background,
                topTint = lingoColors.skyCyan,
                bottomTint = lingoColors.amberGold,
                isDark = lingoColors.isDark
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .luxuryHeaderBackground(accent = lingoColors.skyCyan)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(lingoColors.skyCyan.copy(alpha = 0.22f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SupportAgent,
                            contentDescription = "Yardım ve SSS",
                            tint = lingoColors.skyCyan
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LingoHop Agent & SSS",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Canlı LingoHop Agent koçu + Sıkça Sorulan Sorular",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    if (selectedMode == 0) {
                        IconButton(
                            onClick = onClearGeminiChat,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("clear_gemini_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "Sohbeti temizle",
                                tint = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // Segmented toggle: Gemini AI Eklentisi | Sıkça Sorulan Sorular (SSS)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HelpModePill(
                        label = "LingoHop Agent",
                        selected = selectedMode == 0,
                        onClick = { selectedMode = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("help_tab_gemini")
                    )
                    HelpModePill(
                        label = "SSS (FAQ)",
                        selected = selectedMode == 1,
                        onClick = { selectedMode = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("help_tab_faq")
                    )
                }

                LuxuryAccentHairline(accent = lingoColors.skyCyan, goldHint = lingoColors.amberGold)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            if (selectedMode == 0) {
                GeminiHelpPluginContent(
                    messages = geminiMessages,
                    helpState = geminiHelpState,
                    onSendMessage = onSendGeminiMessage
                )
            } else {
                FaqListContent(
                    onOpenLegalSheet = onOpenLegalSheet,
                    onAskGemini = { selectedMode = 0 }
                )
            }
        }
    }
}

@Composable
private fun HelpModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) lingoColors.skyCyan else Color.Transparent)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.72f)
        )
    }
}

@Composable
private fun GeminiHelpPluginContent(
    messages: List<GeminiChatMessage>,
    helpState: GeminiHelpState,
    onSendMessage: (String) -> Unit
) {
    val lingoColors = LocalLingoColors.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val isBusy = helpState is GeminiHelpState.Loading || helpState is GeminiHelpState.Streaming

    val quickPrompts = remember {
        listOf(
            "Present Simple kuralını özetle",
            "Kulüp puanı nasıl kazanırım?",
            "Mağaza: Plus, Pro ve ₺15 Özel Ders neler sunar?",
            "Kızgın Kuş & Kart 21 taktikleri"
        )
    }

    LaunchedEffect(messages.size, (helpState as? GeminiHelpState.Streaming)?.partialText) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize()
            .imePadding()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages.distinctBy { it.id }, key = { it.id }) { msg ->
                GeminiBubble(
                    text = msg.text,
                    isUser = msg.isUser
                )
            }

            if (helpState is GeminiHelpState.Loading) {
                item(key = "gemini_loading") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = lingoColors.selectedBg,
                        border = BorderStroke(1.dp, lingoColors.royalBlue.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(
                                text = "LingoHop Agent düşünüyor...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = lingoColors.royalBlue
                            )
                        }
                    }
                }
            }

            if (helpState is GeminiHelpState.Streaming && helpState.partialText.isNotBlank()) {
                item(key = "gemini_streaming") {
                    GeminiBubble(
                        text = helpState.partialText,
                        isUser = false
                    )
                }
            }

            if (helpState is GeminiHelpState.Error) {
                item(key = "gemini_error") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = lingoColors.wrongBg,
                        border = BorderStroke(1.5.dp, lingoColors.wrongBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = helpState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = lingoColors.wrongText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Quick question chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPrompts.forEach { prompt ->
                Surface(
                    onClick = { if (!isBusy) onSendMessage(prompt) },
                    shape = RoundedCornerShape(999.dp),
                    color = lingoColors.selectedBg,
                    border = BorderStroke(1.dp, lingoColors.royalBlue.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("gemini_quick_prompt")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = lingoColors.royalBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelMedium,
                            color = lingoColors.royalBlue
                        )
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(lingoColors.border)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("LingoHop Agent'a bir soru sor...") },
                        singleLine = true,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = lingoColors.royalBlue,
                            unfocusedBorderColor = lingoColors.border
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (inputText.isNotBlank() && !isBusy) {
                                    onSendMessage(inputText)
                                    inputText = ""
                                }
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gemini_help_input")
                    )

                    TactileButton(
                        onClick = {
                            if (inputText.isNotBlank() && !isBusy) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        },
                        enabled = inputText.isNotBlank() && !isBusy,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.testTag("gemini_help_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Gönder",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GeminiBubble(
    text: String,
    isUser: Boolean
) {
    val lingoColors = LocalLingoColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) lingoColors.royalBlue else MaterialTheme.colorScheme.surface,
            border = if (isUser) null else BorderStroke(1.5.dp, lingoColors.border),
            modifier = Modifier.widthIn(max = 440.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = lingoColors.royalBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "LingoHop Agent",
                            style = MaterialTheme.typography.labelSmall,
                            color = lingoColors.royalBlue
                        )
                    }
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun FaqListContent(
    onOpenLegalSheet: () -> Unit,
    onAskGemini: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    var expandedId by remember { mutableStateOf(faqItems.firstOrNull()?.id.orEmpty()) }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "faq_header_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = lingoColors.royalBlue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HelpCenter,
                        contentDescription = null,
                        tint = lingoColors.amberGoldSoft,
                        modifier = Modifier.size(32.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sıkça Sorulan Sorular",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Yanıtını bulamazsan LingoHop Agent sekmesine geç!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }

        items(faqItems, key = { it.id }) { item ->
            val expanded = expandedId == item.id
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.5.dp,
                    if (expanded) lingoColors.royalBlue else lingoColors.border
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { expandedId = if (expanded) "" else item.id }
                    .testTag("faq_item_${item.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.question,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "Daralt" else "Genişlet",
                            tint = lingoColors.royalBlue
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Text(
                            text = item.answer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }
        }

        item(key = "faq_actions") {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                TactileButton(
                    onClick = onAskGemini,
                    fillWidth = true,
                    containerColor = lingoColors.royalBlue,
                    shadowColor = lingoColors.royalBlueDark,
                    modifier = Modifier.testTag("faq_ask_gemini_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("LİNGOHOP AGENT'A SOR")
                }

                TactileButton(
                    onClick = onOpenLegalSheet,
                    fillWidth = true,
                    containerColor = MaterialTheme.colorScheme.surface,
                    shadowColor = lingoColors.border,
                    borderColor = lingoColors.border,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("faq_open_legal_button")
                ) {
                    Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ÇEREZLER & KULLANIM ŞARTLARINI GÖR")
                }
            }
        }
    }
}
