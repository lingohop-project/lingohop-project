package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.GeminiChatMessage
import com.example.ai.GeminiHelpState
import com.example.ai.HoppyVoicePersona
import com.example.ai.PrivateTutorTrack
import com.example.billing.PlayBillingState
import com.example.data.AppUiLanguage
import com.example.data.CourseData
import com.example.data.StoreSubscriptionSku
import com.example.data.UserProfileDoc
import com.example.data.UserProgress
import com.example.ui.components.Hoppy3DCharacterRig
import com.example.ui.components.HoppyEmotion
import com.example.ui.components.TactileButton
import com.example.ui.components.hoppyEmotionFromMood
import com.example.ui.components.LuxuryAccentHairline
import com.example.ui.components.liquidGlassCard
import com.example.ui.components.luxuryAtmosphere
import com.example.ui.components.luxuryHeaderBackground
import com.example.ui.theme.LocalLingoColors

private fun Context.findActivityForMascot(): Activity? =
    generateSequence(this) { (it as? ContextWrapper)?.baseContext }
        .filterIsInstance<Activity>()
        .firstOrNull()

@Composable
fun MascotScreen(
    course: CourseData,
    progress: UserProgress,
    profile: UserProfileDoc?,
    uiLangCode: String,
    mascotMood: String,
    mascotReactionNote: String,
    chatMessages: List<GeminiChatMessage>,
    chatState: GeminiHelpState,
    privateMessages: List<GeminiChatMessage>,
    privateState: GeminiHelpState,
    selectedTrack: PrivateTutorTrack,
    billingState: PlayBillingState,
    isSocialBusy: Boolean,
    isSpeaking: Boolean = false,
    speechAmplitude: Float = 0f,
    isHumanVoiceActive: Boolean = false,
    selectedVoicePersona: HoppyVoicePersona = HoppyVoicePersona.AOEDE,
    onPlayCallRing: () -> Unit = {},
    onInteractMascot: (action: String) -> Unit,
    onEquipAccessory: (String) -> Unit,
    onSpeakText: (text: String, speechRate: Float?) -> Unit,
    onStopSpeaking: () -> Unit = {},
    onSendChatMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onSelectTutorTrack: (PrivateTutorTrack) -> Unit,
    onSelectVoicePersona: (HoppyVoicePersona) -> Unit = {},
    onSendPrivateLessonMessage: (String) -> Unit,
    onClearPrivateLesson: () -> Unit,
    onPurchasePrivateLessons: (Activity) -> Unit,
    onOpenStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val context = LocalContext.current
    val isTr = AppUiLanguage.fromCode(uiLangCode) == AppUiLanguage.TR
    val hasPrivateAccess = progress.hasPrivateLessonsAccess || (profile?.hasPrivateLessonsAccess == true)

    var selectedModeIndex by remember { mutableIntStateOf(if (hasPrivateAccess) 1 else 0) } // 0 = Sohbet, 1 = Özel Ders
    var isVideoCallOpen by remember { mutableStateOf(false) }

    if (isVideoCallOpen && hasPrivateAccess) {
        PrivateVideoCallDialog(
            course = course,
            isTr = isTr,
            selectedTrack = selectedTrack,
            messages = privateMessages,
            callAiState = privateState,
            isSpeaking = isSpeaking,
            speechAmplitude = speechAmplitude,
            isHumanVoiceActive = isHumanVoiceActive,
            selectedVoicePersona = selectedVoicePersona,
            equippedAccessory = progress.equippedMascotAccessory,
            onPlayCallRing = onPlayCallRing,
            onSpeakText = onSpeakText,
            onStopSpeaking = onStopSpeaking,
            onSelectTutorTrack = onSelectTutorTrack,
            onSelectVoicePersona = onSelectVoicePersona,
            onSendPrompt = onSendPrivateLessonMessage,
            onEndCall = { isVideoCallOpen = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .luxuryAtmosphere(
                baseColor = MaterialTheme.colorScheme.background,
                topTint = lingoColors.emerald,
                bottomTint = lingoColors.amberGold,
                isDark = lingoColors.isDark
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .luxuryHeaderBackground(accent = lingoColors.emerald)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(lingoColors.emerald.copy(alpha = 0.22f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = "Özel Ders",
                                tint = lingoColors.emerald
                            )
                        }
                        Column {
                            Text(
                                text = "Özel Ders • ${course.languageName}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isTr) {
                                    "Hoppy Öğretmen • Dostluk XP: ${progress.mascotFriendshipXp}"
                                } else {
                                    "Tutor Hoppy • Friendship XP: ${progress.mascotFriendshipXp}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            if (selectedModeIndex == 0) onClearChat() else onClearPrivateLesson()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Sohbeti temizle",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MascotTabPill(
                        label = if (isTr) "Hoppy Sohbet (Ücretsiz)" else "Hoppy Chat (Free)",
                        selected = selectedModeIndex == 0,
                        accent = lingoColors.emerald,
                        onClick = { selectedModeIndex = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mascot_tab_chat")
                    )
                    MascotTabPill(
                        label = if (hasPrivateAccess) {
                            if (isTr) "Canlı Özel Ders ✓" else "Live Call Tutor ✓"
                        } else {
                            if (isTr) "Özel Ders • ₺15/ay" else "Private Call • ₺15/mo"
                        },
                        selected = selectedModeIndex == 1,
                        accent = lingoColors.amberGoldDark,
                        onClick = { selectedModeIndex = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mascot_tab_private")
                    )
                }

                LuxuryAccentHairline(accent = lingoColors.emerald, goldHint = lingoColors.amberGold)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            if (selectedModeIndex == 1 && !hasPrivateAccess) {
                PrivateLessonPaywallContent(
                    course = course,
                    isTr = isTr,
                    billingState = billingState,
                    isBusy = isSocialBusy || billingState.isLaunchingFlow,
                    onPurchaseClick = {
                        context.findActivityForMascot()?.let { act ->
                            onPurchasePrivateLessons(act)
                        }
                    },
                    onOpenStore = onOpenStore
                )
            } else {
                val activeMessages = if (selectedModeIndex == 0) chatMessages else privateMessages
                val activeState = if (selectedModeIndex == 0) chatState else privateState
                val isBusy = activeState is GeminiHelpState.Loading || activeState is GeminiHelpState.Streaming

                MascotInteractiveChatContent(
                    course = course,
                    progress = progress,
                    isTr = isTr,
                    isPrivateLessonMode = selectedModeIndex == 1,
                    isSpeaking = isSpeaking,
                    speechAmplitude = speechAmplitude,
                    isHumanVoiceActive = isHumanVoiceActive,
                    selectedVoicePersona = selectedVoicePersona,
                    mascotMood = mascotMood,
                    mascotReactionNote = mascotReactionNote,
                    selectedTrack = selectedTrack,
                    messages = activeMessages,
                    helpState = activeState,
                    isBusy = isBusy,
                    onInteractMascot = onInteractMascot,
                    onEquipAccessory = onEquipAccessory,
                    onOpenStore = onOpenStore,
                    onSpeakText = { text -> onSpeakText(text, if (selectedModeIndex == 1) 1.06f else 1.02f) },
                    onSelectTutorTrack = onSelectTutorTrack,
                    onSelectVoicePersona = onSelectVoicePersona,
                    onStartVideoCall = { isVideoCallOpen = true },
                    onSendMessage = { text ->
                        if (selectedModeIndex == 0) onSendChatMessage(text)
                        else onSendPrivateLessonMessage(text)
                    }
                )
            }
        }
    }
}

@Composable
private fun MascotTabPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent else Color.Transparent)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.74f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
    }
}

@Composable
private fun MascotInteractiveChatContent(
    course: CourseData,
    progress: UserProgress,
    isTr: Boolean,
    isPrivateLessonMode: Boolean,
    isSpeaking: Boolean,
    speechAmplitude: Float,
    isHumanVoiceActive: Boolean,
    selectedVoicePersona: HoppyVoicePersona,
    mascotMood: String,
    mascotReactionNote: String,
    selectedTrack: PrivateTutorTrack,
    messages: List<GeminiChatMessage>,
    helpState: GeminiHelpState,
    isBusy: Boolean,
    onInteractMascot: (String) -> Unit,
    onEquipAccessory: (String) -> Unit,
    onOpenStore: () -> Unit,
    onSpeakText: (String) -> Unit,
    onSelectTutorTrack: (PrivateTutorTrack) -> Unit,
    onSelectVoicePersona: (HoppyVoicePersona) -> Unit,
    onStartVideoCall: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    val lingoColors = LocalLingoColors.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val heroMotion = rememberInfiniteTransition(label = "private_hero_anim")
    val heroAvatarBob by heroMotion.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hero_bob"
    )
    val heroRingScale by heroMotion.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hero_ring"
    )

    val quickPrompts = if (isPrivateLessonMode) {
        listOf(
            selectedTrack.starterPromptTr,
            "Bana ${course.languageName} dilinde 3 cümlelik ödev ver",
            "Önceki cümlemi daha doğal hale getir"
        )
    } else {
        listOf(
            "Merhaba Hoppy! Bana bugün 1 yeni kelime öğret",
            "${course.languageName} çalışırken nasıl motive olurum?",
            "Benimle kısa bir kelime tahmin oyunu oyna!"
        )
    }

    LaunchedEffect(messages.size, (helpState as? GeminiHelpState.Streaming)?.partialText) {
        val total = listState.layoutInfo.totalItemsCount
        if (total > 0) {
            listState.animateScrollToItem((total - 1).coerceAtLeast(0))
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
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isPrivateLessonMode) {
                item(key = "snapchat_call_hero") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF0A0E1B),
                        border = BorderStroke(2.dp, Color(0xFF3BF0FF)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0A0E1B), Color(0xFF10203A), Color(0xFF0B1325))
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(66.dp)
                                            .graphicsLayer {
                                                scaleX = heroRingScale
                                                scaleY = heroRingScale
                                            }
                                            .clip(CircleShape)
                                            .border(2.dp, Color(0xFF3BF0FF).copy(alpha = 0.45f), CircleShape)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .graphicsLayer { translationY = heroAvatarBob }
                                            .clip(CircleShape)
                                            .background(Color(0xFF0E1B36))
                                            .border(2.dp, Color(0xFF3BF0FF), CircleShape)
                                    ) {
                                        Hoppy3DCharacterRig(
                                            emotion = HoppyEmotion.CALLING,
                                            equippedAccessory = progress.equippedMascotAccessory,
                                            showTutorHeadset = true,
                                            interactiveTouch = false,
                                            showStudioStage = false,
                                            speechAmplitude = speechAmplitude,
                                            contentDesc = "Hoppy Öğretmen",
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(2.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isTr) "ÖZEL DERS ARAMASI" else "LIVE VIDEO TUTOR",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF3BF0FF)
                                    )
                                    Text(
                                        text = if (isTr) "Hoppy seni aramaya hazır!" else "Hoppy is ready on video call!",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isTr) "Akıcı doğal insan sesi ve canlı koçluk." else "Fluent human voice and live coaching.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                            }
                            TactileButton(
                                onClick = onStartVideoCall,
                                fillWidth = true,
                                containerColor = Color(0xFF3BF0FF),
                                shadowColor = Color(0xFF0891B2),
                                contentColor = Color.Black,
                                modifier = Modifier.testTag("start_private_video_call_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VideoCall,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isTr) "GÖRÜNTÜLÜ ÖZEL DERSİ BAŞLAT" else "START LIVE VIDEO CALL")
                            }
                        }
                    }
                }
            }

            item(key = "mascot_stage_card") {
                HoppyStageCard(
                    mood = mascotMood,
                    isSpeaking = isSpeaking,
                    speechAmplitude = speechAmplitude,
                    isThinking = isBusy,
                    reactionNote = mascotReactionNote,
                    friendshipXp = progress.mascotFriendshipXp,
                    equippedAccessory = progress.equippedMascotAccessory,
                    unlockedAccessories = progress.unlockedMascotAccessories,
                    isPrivateLesson = isPrivateLessonMode,
                    onInteract = onInteractMascot,
                    onEquipAccessory = onEquipAccessory,
                    onOpenStore = onOpenStore,
                    onSpeakGreeting = {
                        val lastHoppy = messages.lastOrNull { !it.isUser }?.text
                            ?: "Merhaba! Ben Hoppy, bugün harika öğrenmeye hazır mısın?"
                        onSpeakText(lastHoppy)
                    }
                )
            }

            if (isPrivateLessonMode) {
                item(key = "private_voice_persona_bar") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isHumanVoiceActive) "ÖĞRETMEN SESİ (GERÇEK İNSAN SESİ AKTİF)" else "ÖĞRETMEN SESİ SEÇ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF3BF0FF)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HoppyVoicePersona.entries.forEach { persona ->
                                val active = persona == selectedVoicePersona
                                Box(
                                    modifier = Modifier
                                        .liquidGlassCard(
                                            isDark = lingoColors.isDark,
                                            accent = if (active) Color(0xFF3BF0FF) else Color.White,
                                            shape = RoundedCornerShape(12.dp),
                                            borderWidth = if (active) 1.5.dp else 1.dp
                                        )
                                        .clickable { onSelectVoicePersona(persona) }
                                        .testTag("voice_persona_${persona.voiceName}")
                                ) {
                                    Text(
                                        text = if (isTr) persona.labelTr else persona.labelEn,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (active) Color(0xFF3BF0FF) else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isPrivateLessonMode) {
                item(key = "private_lesson_track_bar") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ÖZEL DERS MODÜLÜ SEÇ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = lingoColors.amberGoldDark
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PrivateTutorTrack.entries.forEach { track ->
                                val active = track == selectedTrack
                                Surface(
                                    onClick = { onSelectTutorTrack(track) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) lingoColors.amberGold else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (active) lingoColors.amberGoldDark else lingoColors.border
                                    )
                                ) {
                                    Text(
                                        text = if (isTr) track.labelTr else track.labelEn,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (active) Color.Black else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(messages.distinctBy { it.id }, key = { it.id }) { msg ->
                MascotChatBubble(
                    text = msg.text,
                    isUser = msg.isUser,
                    isPrivateLesson = isPrivateLessonMode,
                    onSpeak = if (!msg.isUser) ({ onSpeakText(msg.text) }) else null
                )
            }

            if (helpState is GeminiHelpState.Loading) {
                item(key = "mascot_loading") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = lingoColors.selectedBg,
                        border = BorderStroke(1.dp, lingoColors.emerald.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(
                                text = if (isPrivateLessonMode) "Hoppy özel ders notunu hazırlıyor..." else "Hoppy kanat çırpıyor ve yanıtlıyor...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = lingoColors.emeraldDark
                            )
                        }
                    }
                }
            }

            if (helpState is GeminiHelpState.Streaming && helpState.partialText.isNotBlank()) {
                item(key = "mascot_streaming") {
                    MascotChatBubble(
                        text = helpState.partialText,
                        isUser = false,
                        isPrivateLesson = isPrivateLessonMode,
                        onSpeak = null
                    )
                }
            }

            if (helpState is GeminiHelpState.Error) {
                item(key = "mascot_error") {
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

        // Quick prompt chips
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
                    color = if (isPrivateLessonMode) lingoColors.amberGoldSoft else lingoColors.correctBg,
                    border = BorderStroke(
                        1.dp,
                        if (isPrivateLessonMode) lingoColors.amberGold else lingoColors.emerald.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (isPrivateLessonMode) lingoColors.amberGoldDark else lingoColors.emeraldDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isPrivateLessonMode) lingoColors.amberGoldDark else lingoColors.emeraldDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Input Bar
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
                        placeholder = {
                            Text(
                                if (isPrivateLessonMode) "Özel ders cevabını veya sorunu yaz..."
                                else "Hoppy ile sohbet et..."
                            )
                        },
                        singleLine = true,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isPrivateLessonMode) lingoColors.amberGoldDark else lingoColors.emerald,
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
                            .testTag("mascot_chat_input")
                    )

                    TactileButton(
                        onClick = {
                            if (inputText.isNotBlank() && !isBusy) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        },
                        enabled = inputText.isNotBlank() && !isBusy,
                        containerColor = if (isPrivateLessonMode) lingoColors.amberGold else lingoColors.emerald,
                        shadowColor = if (isPrivateLessonMode) lingoColors.amberGoldDark else lingoColors.emeraldDark,
                        contentColor = if (isPrivateLessonMode) Color.Black else Color.White,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.testTag("mascot_chat_send_button")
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
private fun HoppyStageCard(
    mood: String,
    isSpeaking: Boolean,
    speechAmplitude: Float,
    isThinking: Boolean,
    reactionNote: String,
    friendshipXp: Int,
    equippedAccessory: String,
    unlockedAccessories: Set<String>,
    isPrivateLesson: Boolean,
    onInteract: (String) -> Unit,
    onEquipAccessory: (String) -> Unit,
    onOpenStore: () -> Unit,
    onSpeakGreeting: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val haptic = LocalHapticFeedback.current
    var tapCount by remember { mutableIntStateOf(0) }
    val bounceScale by animateFloatAsState(
        targetValue = if (tapCount % 2 == 1) 1.07f else 1.0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 550f),
        label = "hoppy_tap_bounce"
    )

    val stageGradient = if (isPrivateLesson) {
        listOf(lingoColors.navyDeep, Color(0xFF423107))
    } else {
        listOf(lingoColors.navyDeep, Color(0xFF1B433B))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = lingoColors.navyDeep,
        border = BorderStroke(
            1.5.dp,
            if (isPrivateLesson) lingoColors.amberGold else lingoColors.emerald.copy(alpha = 0.55f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .background(Brush.verticalGradient(stageGradient))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(104.dp)
                        .graphicsLayer {
                            scaleX = bounceScale
                            scaleY = bounceScale
                        }
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .testTag("mascot_character_canvas")
                ) {
                    HoppyMascotCharacter(
                        mood = mood,
                        isSpeaking = isSpeaking,
                        speechAmplitude = speechAmplitude,
                        isThinking = isThinking,
                        isTutor = isPrivateLesson,
                        equippedAccessory = equippedAccessory,
                        onTap = {
                            tapCount++
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onInteract("pet")
                        },
                        modifier = Modifier.size(96.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isPrivateLesson) lingoColors.amberGold else lingoColors.emerald
                        ) {
                            Text(
                                text = if (isPrivateLesson) "ÖZEL HOCA HOPPY" else "DOST HOPPY • ❤️ $friendshipXp",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isPrivateLesson) Color.Black else Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = reactionNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFF6FFF9)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MascotActionPill(
                            icon = Icons.Rounded.Favorite,
                            label = "Sev",
                            tint = lingoColors.coral,
                            onClick = {
                                tapCount++
                                onInteract("pet")
                            }
                        )
                        MascotActionPill(
                            icon = Icons.Rounded.WavingHand,
                            label = "Selam",
                            tint = lingoColors.amberGold,
                            onClick = {
                                tapCount++
                                onInteract("cheer")
                            }
                        )
                        MascotActionPill(
                            icon = Icons.Rounded.LocalCafe,
                            label = "Kahve",
                            tint = lingoColors.skyCyan,
                            onClick = {
                                tapCount++
                                onInteract("treat")
                            }
                        )
                        MascotActionPill(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            label = "Sesli Oku",
                            tint = lingoColors.emerald,
                            onClick = onSpeakGreeting
                        )
                    }
                }
            }

            // Accessory Quick-Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kostüm:",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
                AccessoryMiniChip(
                    label = "Doğal",
                    selected = equippedAccessory.isEmpty(),
                    unlocked = true,
                    onClick = { onEquipAccessory("") }
                )
                AccessoryMiniChip(
                    label = "👑 Taç",
                    selected = equippedAccessory == "crown",
                    unlocked = "crown" in unlockedAccessories,
                    onClick = {
                        if ("crown" in unlockedAccessories) onEquipAccessory("crown") else onOpenStore()
                    }
                )
                AccessoryMiniChip(
                    label = "🕶️ Gözlük",
                    selected = equippedAccessory == "sunglasses",
                    unlocked = "sunglasses" in unlockedAccessories,
                    onClick = {
                        if ("sunglasses" in unlockedAccessories) onEquipAccessory("sunglasses") else onOpenStore()
                    }
                )
                AccessoryMiniChip(
                    label = "🎀 Papyon",
                    selected = equippedAccessory == "bowtie",
                    unlocked = "bowtie" in unlockedAccessories,
                    onClick = {
                        if ("bowtie" in unlockedAccessories) onEquipAccessory("bowtie") else onOpenStore()
                    }
                )
            }
        }
    }
}

@Composable
private fun MascotActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun AccessoryMiniChip(
    label: String,
    selected: Boolean,
    unlocked: Boolean,
    onClick: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = when {
            selected -> lingoColors.amberGold
            unlocked -> Color.White.copy(alpha = 0.16f)
            else -> Color.White.copy(alpha = 0.06f)
        },
        border = BorderStroke(
            1.dp,
            if (selected) lingoColors.amberGoldDark else Color.White.copy(alpha = 0.18f)
        )
    ) {
        Text(
            text = if (unlocked) label else "🔒 $label",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.Black else Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun HoppyMascotCharacter(
    mood: String,
    equippedAccessory: String,
    modifier: Modifier = Modifier,
    isSpeaking: Boolean = false,
    speechAmplitude: Float = 0f,
    isThinking: Boolean = false,
    isTutor: Boolean = false,
    onTap: (() -> Unit)? = null
) {
    Hoppy3DCharacterRig(
        emotion = hoppyEmotionFromMood(
            mood = mood,
            isSpeaking = isSpeaking,
            isThinking = isThinking
        ),
        equippedAccessory = equippedAccessory,
        showTutorHeadset = isTutor,
        interactiveTouch = onTap != null,
        showStudioStage = true,
        speechAmplitude = speechAmplitude,
        contentDesc = "3D Hareketli Hoppy Öğretmen",
        onTapCharacter = onTap,
        modifier = modifier
    )
}

@Composable
private fun MascotChatBubble(
    text: String,
    isUser: Boolean,
    isPrivateLesson: Boolean,
    onSpeak: (() -> Unit)?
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
            color = if (isUser) {
                if (isPrivateLesson) lingoColors.amberGoldDark else lingoColors.indigo
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = if (isUser) null else BorderStroke(
                1.5.dp,
                if (isPrivateLesson) lingoColors.amberGold else lingoColors.border
            ),
            modifier = Modifier.widthIn(max = 440.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isPrivateLesson) Icons.Rounded.School else Icons.Rounded.Pets,
                                contentDescription = null,
                                tint = if (isPrivateLesson) lingoColors.amberGoldDark else lingoColors.emeraldDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isPrivateLesson) "Hoppy Özel Ders" else "Hoppy",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isPrivateLesson) lingoColors.amberGoldDark else lingoColors.emeraldDark
                            )
                        }
                        if (onSpeak != null) {
                            IconButton(
                                onClick = onSpeak
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Sesli dinle",
                                    tint = lingoColors.indigo,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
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
private fun PrivateLessonPaywallContent(
    course: CourseData,
    isTr: Boolean,
    billingState: PlayBillingState,
    isBusy: Boolean,
    onPurchaseClick: () -> Unit,
    onOpenStore: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val livePrice = billingState.formattedPrices[StoreSubscriptionSku.PRIVATE_LESSONS.skuId] ?: "₺15,00 / ay"

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "paywall_hero") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = lingoColors.navyDeep,
                border = BorderStroke(2.dp, lingoColors.amberGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mascot_private_paywall_card")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        HoppyMascotCharacter(
                            mood = "smart",
                            isTutor = true,
                            equippedAccessory = "crown",
                            modifier = Modifier.size(88.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = lingoColors.amberGold
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isTr) "ÜCRETLİ ÖZEL DERS PASS • ₺15 / AY" else "PAID PRIVATE TUTOR PASS • ₺15 / MO",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }
                    }

                    Text(
                        text = if (isTr) {
                            "Hoppy ile Canlı Görüntülü ${course.languageName} Özel Dersi"
                        } else {
                            "Live 3D Video Call ${course.languageName} Private Lessons"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (isTr) {
                            "Satın aldığında Hoppy Öğretmeni doğrudan görüntülü arayabilir, sesli konuşup anlık düzeltme alabilirsin! Aylık yalnızca ₺15 (Pro Gamepass'e de dahil)."
                        } else {
                            "Call our Hoppy Tutor in a live video call anytime! Just ₺15/month (also included free with Premium Pro)."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PrivateTrackPreviewRow("1. Gramer Koçu", "Seviyene özel kurallar + anında hata düzeltme")
                            PrivateTrackPreviewRow("2. Konuşma Rol Yapma", "Kafe, seyahat ve iş senaryolarında diyalog pratiği")
                            PrivateTrackPreviewRow("3. Telaffuz & Kelime", "Sesli dinleme (TTS) + günlük deyimler")
                            PrivateTrackPreviewRow("4. Çeviri Atölyesi", "Cümle kurma ve daha akıcı ifade önerileri")
                        }
                    }

                    if (billingState.errorNote != null || billingState.statusNote != null) {
                        val isErr = billingState.errorNote != null
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isErr) lingoColors.wrongBg else lingoColors.correctBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = billingState.errorNote ?: billingState.statusNote.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isErr) lingoColors.wrongText else lingoColors.correctText,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    TactileButton(
                        onClick = onPurchaseClick,
                        enabled = !isBusy,
                        fillWidth = true,
                        containerColor = lingoColors.amberGold,
                        shadowColor = lingoColors.amberGoldDark,
                        contentColor = Color.Black,
                        modifier = Modifier.testTag("mascot_unlock_private_lessons_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Payment,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            if (isTr) {
                                "GOOGLE PLAY İLE ÖZEL DERSİ AÇ • $livePrice"
                            } else {
                                "UNLOCK PRIVATE LESSONS • $livePrice"
                            }
                        )
                    }

                    TextButton(
                        onClick = onOpenStore,
                        modifier = Modifier.testTag("paywall_open_store_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = lingoColors.amberGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isTr) "Mağazada Plus / Pro Paketlerini İncele" else "Explore Store Plans",
                            color = lingoColors.amberGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivateTrackPreviewRow(
    title: String,
    desc: String
) {
    val lingoColors = LocalLingoColors.current
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = lingoColors.amberGold,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.78f)
            )
        }
    }
}
