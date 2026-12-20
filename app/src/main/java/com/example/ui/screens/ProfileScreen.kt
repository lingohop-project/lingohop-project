package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HelpCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppUiLanguage
import com.example.data.AppUiStrings
import com.example.data.AppVersionCatalog
import com.example.data.CourseData
import com.example.data.EnglishPlacementLevel
import com.example.data.PlanTier
import com.example.data.ProfileAvatarPreset
import com.example.data.SocialLinkHelper
import com.example.data.UserProfileDoc
import com.example.data.UserProgress
import com.example.ui.components.TactileButton
import com.example.ui.components.UserAvatarBadge
import com.example.ui.components.copyPickedAvatarToInternalStorage
import com.example.ui.components.openExternalUrlSafely
import com.example.ui.components.liquidGlassBackdrop
import com.example.ui.theme.LocalLingoColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfileDoc?,
    progress: UserProgress,
    appStrings: AppUiStrings,
    currentCourse: CourseData,
    currentUiLangCode: String,
    isGuestMode: Boolean = false,
    isBusy: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    onOpenLanguagePicker: () -> Unit,
    onOpenPlacementPicker: () -> Unit,
    onOpenGamepass: () -> Unit,
    onCancelPro: () -> Unit,
    onOpenHelpFaq: () -> Unit,
    onOpenLegalSheet: () -> Unit,
    onReplayTutorial: () -> Unit,
    onSaveProfilePersonality: (
        avatarPresetId: String,
        customAvatarPath: String,
        bio: String,
        youtubeUrl: String,
        instagramHandle: String,
        websiteUrl: String
    ) -> Unit = { _, _, _, _, _, _ -> },
    onRedeemSecretCode: (String) -> Unit = {},
    onSignInToAccount: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val context = LocalContext.current
    val effectivePlan = if (profile != null) PlanTier.fromRaw(profile.planTier) else progress.planTierEnum
    val isPro = effectivePlan == PlanTier.PRO
    val isPlus = effectivePlan == PlanTier.PLUS
    val uiLanguage = AppUiLanguage.fromCode(currentUiLangCode)
    val isTr = uiLanguage == AppUiLanguage.TR
    val handleText = if (isGuestMode || profile == null) "@misafir" else "@${profile.nickname}"

    val effectiveAvatarId = profile?.avatarPresetId?.ifBlank { progress.avatarPresetId } ?: progress.avatarPresetId
    val effectiveBio = profile?.bio?.ifBlank { progress.bio } ?: progress.bio
    val effectiveYoutube = profile?.youtubeUrl?.ifBlank { progress.youtubeUrl } ?: progress.youtubeUrl
    val effectiveInstagram = profile?.instagramHandle?.ifBlank { progress.instagramHandle } ?: progress.instagramHandle
    val effectiveWebsite = profile?.websiteUrl?.ifBlank { progress.websiteUrl } ?: progress.websiteUrl

    var showCustomizeDialog by remember { mutableStateOf(false) }
    var showVersionHistoryDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var secretCodeInput by remember { mutableStateOf("") }

    if (showDeleteAccountDialog) {
        DeleteAccountConfirmDialog(
            isTr = isTr,
            isGuestMode = isGuestMode || profile == null,
            isBusy = isBusy,
            onDismiss = { showDeleteAccountDialog = false },
            onConfirmDelete = {
                showDeleteAccountDialog = false
                onDeleteAccount()
            }
        )
    }

    if (showVersionHistoryDialog) {
        VersionHistoryDialog(
            isTr = isTr,
            onDismiss = { showVersionHistoryDialog = false }
        )
    }

    if (showCustomizeDialog) {
        ProfilePersonalityDialog(
            isTr = isTr,
            initialAvatarId = effectiveAvatarId,
            initialCustomPhotoPath = progress.customAvatarPath,
            initialBio = effectiveBio,
            initialYoutube = effectiveYoutube,
            initialInstagram = effectiveInstagram,
            initialWebsite = effectiveWebsite,
            onDismiss = { showCustomizeDialog = false },
            onSave = { avatarId, customPath, bio, yt, ig, web ->
                onSaveProfilePersonality(avatarId, customPath, bio, yt, ig, web)
                showCustomizeDialog = false
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .liquidGlassBackdrop(
                baseColor = MaterialTheme.colorScheme.background,
                primaryOrb = lingoColors.indigo,
                secondaryOrb = lingoColors.amberGold,
                tertiaryOrb = lingoColors.skyCyan,
                isDark = lingoColors.isDark
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(lingoColors.navyDeep, Color(0xFF171D3B))
                    )
                )
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(lingoColors.indigo.copy(alpha = 0.28f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = appStrings.profileTitle,
                            tint = Color(0xFFE0D9FF)
                        )
                    }
                    Column {
                        Text(
                            text = appStrings.profileTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = handleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = lingoColors.amberGoldSoft
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    lingoColors.amberGold.copy(alpha = 0.72f),
                                    lingoColors.indigo,
                                    Color.Transparent
                                )
                            )
                        )
                )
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
                if (statusMessage != null || errorMessage != null) {
                    item(key = "profile_banner") {
                        val isErr = errorMessage != null
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isErr) lingoColors.wrongBg else lingoColors.correctBg,
                            border = BorderStroke(
                                1.5.dp,
                                if (isErr) lingoColors.wrongBorder else lingoColors.correctBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage ?: statusMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isErr) lingoColors.wrongText else lingoColors.correctText,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Identity Card
                item(key = "identity_card") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = lingoColors.navyDeep,
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { showCustomizeDialog = true }
                                        .testTag("profile_avatar_edit_trigger")
                                ) {
                                    UserAvatarBadge(
                                        avatarPresetId = effectiveAvatarId,
                                        customPhotoPath = progress.customAvatarPath,
                                        size = 68.dp
                                    )
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isGuestMode || profile == null) {
                                            "Misafir Öğrenci"
                                        } else {
                                            "${profile.firstName} ${profile.surname}".trim()
                                        },
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isGuestMode || profile == null) {
                                            "Yerel mod • İlerleme bu cihazda"
                                        } else {
                                            "@${profile.nickname}"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = when {
                                            isPro -> lingoColors.amberGold
                                            isPlus -> lingoColors.indigo
                                            isGuestMode || profile == null -> lingoColors.emerald
                                            else -> Color.White.copy(alpha = 0.18f)
                                        }
                                    ) {
                                        Text(
                                            text = when {
                                                isPro -> "PRO GAMEPASS • ₺119/AY • ∞"
                                                isPlus -> "LINGOHOP PLUS • ₺59/AY"
                                                isGuestMode || profile == null -> "MİSAFİR MODU • ÜCRETSİZ"
                                                else -> if (isTr) "ÜCRETSİZ PLAN • MAKS 3 ÜYE" else "FREE PLAN • MAX 3 TEAM"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isPro) Color.Black else Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            if (effectiveBio.isNotBlank()) {
                                Text(
                                    text = effectiveBio,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }

                            if (effectiveYoutube.isNotBlank() || effectiveInstagram.isNotBlank() || effectiveWebsite.isNotBlank()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (effectiveYoutube.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFFF0000).copy(alpha = 0.24f),
                                            border = BorderStroke(1.dp, Color(0xFFFF5A5F).copy(alpha = 0.7f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    openExternalUrlSafely(
                                                        context,
                                                        SocialLinkHelper.normalizeYoutubeUrl(effectiveYoutube)
                                                    )
                                                }
                                                .testTag("profile_youtube_chip")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = "YouTube",
                                                    tint = Color(0xFFFF8A8A),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "YouTube Kanalım",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }

                                    if (effectiveInstagram.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFEC4899).copy(alpha = 0.24f),
                                            border = BorderStroke(1.dp, Color(0xFFF472B6).copy(alpha = 0.65f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    openExternalUrlSafely(
                                                        context,
                                                        SocialLinkHelper.normalizeInstagramUrl(effectiveInstagram)
                                                    )
                                                }
                                                .testTag("profile_instagram_chip")
                                        ) {
                                            Text(
                                                text = "IG: ${effectiveInstagram.take(24)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }

                                    if (effectiveWebsite.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = lingoColors.skyCyan.copy(alpha = 0.22f),
                                            border = BorderStroke(1.dp, lingoColors.skyCyan.copy(alpha = 0.65f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    openExternalUrlSafely(
                                                        context,
                                                        SocialLinkHelper.normalizeWebsiteUrl(effectiveWebsite)
                                                    )
                                                }
                                                .testTag("profile_website_chip")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Language,
                                                    contentDescription = "Website",
                                                    tint = Color(0xFF8BE9FF),
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = if (isTr) "Web / Sosyal" else "Web / Link",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            TactileButton(
                                onClick = { showCustomizeDialog = true },
                                fillWidth = true,
                                containerColor = lingoColors.indigo,
                                shadowColor = lingoColors.indigoDark,
                                modifier = Modifier.testTag("profile_customize_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isTr) "PROFİL FOTOĞRAFI & SOSYAL LİNKLER" else "CUSTOMIZE AVATAR & LINKS")
                            }

                            if (isGuestMode || profile == null) {
                                TactileButton(
                                    onClick = onSignInToAccount,
                                    fillWidth = true,
                                    containerColor = lingoColors.coral,
                                    shadowColor = lingoColors.coralDark,
                                    modifier = Modifier.testTag("profile_guest_signin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RocketLaunch,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("BULUTA BAĞLAN / HESAP AÇ")
                                }
                            }
                        }
                    }
                }

                // Stats Grid
                item(key = "stats_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileStatCard(
                            icon = Icons.Rounded.AutoAwesome,
                            tint = lingoColors.indigo,
                            badgeBg = lingoColors.violetSoft,
                            label = if (isTr) "Toplam XP" else "Total XP",
                            value = "${progress.totalXp}",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatCard(
                            icon = Icons.Rounded.MonetizationOn,
                            tint = lingoColors.amberGoldDark,
                            badgeBg = lingoColors.amberGoldSoft,
                            label = if (isTr) "Altın" else "Gold Coins",
                            value = "${progress.goldCoins}",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatCard(
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = lingoColors.coral,
                            badgeBg = lingoColors.selectedBg,
                            label = if (isTr) "Seri" else "Streak",
                            value = "${progress.dailyStreak}g",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Language & Interface Card
                item(key = "language_settings_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, lingoColors.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenLanguagePicker)
                            .testTag("profile_language_picker_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(lingoColors.selectedBg)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = appStrings.switchCourseTitle,
                                    tint = lingoColors.royalBlue
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = appStrings.switchCourseTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${currentCourse.flagEmoji} ${currentCourse.languageName}  •  UI: ${uiLanguage.flag} ${uiLanguage.label}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // CEFR English Level Placement Card
                item(key = "english_level_card") {
                    val placement = EnglishPlacementLevel.fromCode(progress.englishPlacementLevel)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, lingoColors.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenPlacementPicker)
                            .testTag("profile_english_level_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(lingoColors.amberGoldSoft)
                            ) {
                                Text(
                                    text = placement.badge,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = lingoColors.amberGoldDark
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isTr) "İngilizce Seviyesi (Otomatik)" else "English Level (Auto)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isTr) {
                                        "${placement.titleTr} • Testi tekrar çöz"
                                    } else {
                                        "${placement.titleTr} • Retake quiz"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Secret Code Redemption Card
                item(key = "secret_code_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, lingoColors.indigo.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_secret_code_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(lingoColors.violetSoft)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = if (isTr) "Gizli Kod" else "Secret Code",
                                        tint = lingoColors.indigo
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isTr) "Gizli Kod Bölümü" else "Secret Code",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isTr) {
                                            "Sürpriz altın, XP, tam kalp veya Hoppy ödülü için kodunu gir."
                                        } else {
                                            "Enter a secret promo code for bonus coins, XP, hearts, or gifts."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (progress.redeemedSecretCodes.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = lingoColors.correctBg
                                    ) {
                                        Text(
                                            text = "${progress.redeemedSecretCodes.size} " +
                                                if (isTr) "kullanıldı" else "used",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = lingoColors.correctText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = secretCodeInput,
                                onValueChange = { secretCodeInput = it.uppercase() },
                                singleLine = true,
                                label = {
                                    Text(if (isTr) "Gizli Kod (ör. HOPPY2026)" else "Secret Code (e.g. HOPPY2026)")
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.CardGiftcard,
                                        contentDescription = null,
                                        tint = lingoColors.indigo
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_secret_code_input")
                            )

                            TactileButton(
                                onClick = {
                                    val submitted = secretCodeInput.trim()
                                    onRedeemSecretCode(submitted)
                                    if (submitted.isNotEmpty()) {
                                        secretCodeInput = ""
                                    }
                                },
                                enabled = !isBusy,
                                fillWidth = true,
                                containerColor = lingoColors.indigo,
                                shadowColor = lingoColors.indigoDark,
                                modifier = Modifier.testTag("profile_redeem_code_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isTr) "KODU KULLAN" else "REDEEM CODE")
                            }
                        }
                    }
                }

                // Contact / Progress Details Card
                item(key = "contact_info_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, lingoColors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (isGuestMode || profile == null) {
                                    if (isTr) "Yerel İlerleme Özeti" else "Local Progress Summary"
                                } else {
                                    if (isTr) "Hesap Bilgileri" else "Account Details"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (!isGuestMode && profile != null) {
                                DetailLine(
                                    icon = Icons.Rounded.Email,
                                    label = if (isTr) "E-posta" else "Email",
                                    value = profile.email
                                )
                                DetailLine(
                                    icon = Icons.Rounded.Phone,
                                    label = if (isTr) "Telefon" else "Telephone",
                                    value = profile.phoneNumber
                                )
                            }
                            DetailLine(
                                icon = Icons.Rounded.CheckCircle,
                                label = if (isTr) "Tamamlanan Seviyeler" else "Completed Stages",
                                value = "${progress.completedLessonIds.size} ${appStrings.levelsCompletedSuffix}"
                            )
                        }
                    }
                }

                // Paid Premium Pro Gamepass Card (₺119 / month inflation-adjusted, Plus ₺59/mo, Private Lessons ₺15/mo)
                item(key = "membership_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isPro) lingoColors.amberGoldSoft else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.5.dp,
                            if (isPro) lingoColors.amberGold else lingoColors.border
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPro) Icons.Rounded.AllInclusive else Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = lingoColors.amberGoldDark,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (isPro) appStrings.gamepassActiveTitle else appStrings.gamepassTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = lingoColors.amberGold
                                        ) {
                                            Text(
                                                text = appStrings.gamepassPriceBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Black,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isPro) appStrings.gamepassActiveSubtitle else appStrings.gamepassNotFreeNote,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (!isPro) {
                                TactileButton(
                                    onClick = onOpenGamepass,
                                    enabled = !isBusy,
                                    fillWidth = true,
                                    containerColor = lingoColors.amberGold,
                                    shadowColor = lingoColors.amberGoldDark,
                                    contentColor = Color.Black,
                                    modifier = Modifier.testTag("profile_open_gamepass_button")
                                ) {
                                    Text(appStrings.gamepassSubscribeCta)
                                }
                            } else {
                                TactileButton(
                                    onClick = onCancelPro,
                                    enabled = !isBusy,
                                    fillWidth = true,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    shadowColor = lingoColors.border,
                                    borderColor = lingoColors.border,
                                    contentColor = lingoColors.wrongText,
                                    modifier = Modifier.testTag("profile_cancel_gamepass_button")
                                ) {
                                    Text(appStrings.gamepassCancelCta)
                                }
                            }
                        }
                    }
                }

                // Tutorial, FAQ/Gemini, Legal & Sign Out
                item(key = "actions_card") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        TactileButton(
                            onClick = onOpenHelpFaq,
                            fillWidth = true,
                            containerColor = lingoColors.royalBlue,
                            shadowColor = lingoColors.royalBlueDark,
                            modifier = Modifier.testTag("profile_open_help_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HelpCenter,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isTr) "SSS & LİNGOHOP AGENT" else "FAQ & LINGOHOP AGENT")
                        }

                        TactileButton(
                            onClick = { showVersionHistoryDialog = true },
                            fillWidth = true,
                            containerColor = MaterialTheme.colorScheme.surface,
                            shadowColor = lingoColors.border,
                            borderColor = lingoColors.border,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("profile_version_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isTr) {
                                    "SÜRÜM GEÇMİŞİ (v${AppVersionCatalog.currentVersionName})"
                                } else {
                                    "VERSION HISTORY (v${AppVersionCatalog.currentVersionName})"
                                }
                            )
                        }

                        TactileButton(
                            onClick = onOpenLegalSheet,
                            fillWidth = true,
                            containerColor = MaterialTheme.colorScheme.surface,
                            shadowColor = lingoColors.border,
                            borderColor = lingoColors.border,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("profile_open_legal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Gavel,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isTr) "ÇEREZLER & KULLANIM ŞARTLARI" else "COOKIES & TERMS OF USE")
                        }

                        TactileButton(
                            onClick = onReplayTutorial,
                            fillWidth = true,
                            containerColor = MaterialTheme.colorScheme.surface,
                            shadowColor = lingoColors.border,
                            borderColor = lingoColors.border,
                            contentColor = lingoColors.royalBlue,
                            modifier = Modifier.testTag("replay_tutorial_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(appStrings.replayTutorialCta)
                        }

                        TactileButton(
                            onClick = if (isGuestMode || profile == null) onSignInToAccount else onSignOut,
                            fillWidth = true,
                            containerColor = if (isGuestMode || profile == null) lingoColors.emerald else lingoColors.coral,
                            shadowColor = if (isGuestMode || profile == null) lingoColors.emeraldDark else lingoColors.coralDark,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = if (isGuestMode || profile == null) Icons.Rounded.RocketLaunch else Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isGuestMode || profile == null) "GİRİŞ EKRANINA DÖN"
                                else appStrings.signOutCta
                            )
                        }

                        TextButton(
                            onClick = { showDeleteAccountDialog = true },
                            enabled = !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_delete_account_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = null,
                                tint = lingoColors.wrongText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isGuestMode || profile == null) {
                                    if (isTr) "Yerel Verilerimi Sıfırla" else "Reset Local Data"
                                } else {
                                    if (isTr) "Hesabımı Kalıcı Olarak Sil" else "Delete My Account"
                                },
                                color = lingoColors.wrongText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    icon: ImageVector,
    tint: Color,
    badgeBg: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, lingoColors.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DeleteAccountConfirmDialog(
    isTr: Boolean,
    isGuestMode: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val keyword = if (isTr) "SİL" else "DELETE"
    var confirmText by remember { mutableStateOf("") }
    val normalizedInput = confirmText.trim().uppercase().replace("İ", "I")
    val normalizedKeyword = keyword.uppercase().replace("İ", "I")
    val isMatch = normalizedInput == normalizedKeyword

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isGuestMode) {
                    if (isTr) "Yerel Veriler Sıfırlansın mı?" else "Reset Local Data?"
                } else {
                    if (isTr) "Hesabını Kalıcı Olarak Sil" else "Delete Account Permanently"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = lingoColors.wrongText
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isGuestMode) {
                        if (isTr) {
                            "Bu cihazdaki XP, altın, seri ve ders ilerlemen geri alınamaz şekilde silinecektir."
                        } else {
                            "Your XP, coins, streak, and lesson progress on this device will be permanently cleared."
                        }
                    } else {
                        if (isTr) {
                            "Profilin, liderlik kaydın, forum gönderilerin, kulüp üyeliğin ve yerel ilerlemen kalıcı olarak silinir. Bu işlem geri alınamaz."
                        } else {
                            "Your profile, leaderboard entry, forum posts, club membership, and local progress will be permanently deleted. This cannot be undone."
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isTr) "Onaylamak için aşağıya \"$keyword\" yaz:" else "Type \"$keyword\" below to confirm:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = confirmText,
                    onValueChange = { confirmText = it },
                    singleLine = true,
                    placeholder = { Text(keyword) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_account_confirm_input")
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmDelete,
                enabled = isMatch && !isBusy,
                modifier = Modifier.testTag("delete_account_confirm_button")
            ) {
                Text(
                    text = if (isTr) "KALICI SİL" else "DELETE",
                    color = if (isMatch && !isBusy) lingoColors.wrongText else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isTr) "VAZGEÇ" else "CANCEL")
            }
        }
    )
}

@Composable
private fun VersionHistoryDialog(
    isTr: Boolean,
    onDismiss: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isTr) "Sürüm Geçmişi" else "Version History",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (isTr) {
                        "Yüklü sürüm: v${AppVersionCatalog.currentVersionName} • İlerlemen güncellemelerde korunur."
                    } else {
                        "Installed: v${AppVersionCatalog.currentVersionName} • Progress is preserved across updates."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                AppVersionCatalog.releases.forEach { release ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, lingoColors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "v${release.versionName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = lingoColors.royalBlue
                                )
                                Text(
                                    text = release.dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (isTr) release.titleTr else release.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            val bullets = if (isTr) release.highlightsTr else release.highlightsEn
                            bullets.forEach { line ->
                                Text(
                                    text = "• $line",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("version_history_close_button")
            ) {
                Text(if (isTr) "TAMAM" else "CLOSE")
            }
        }
    )
}

@Composable
private fun DetailLine(
    icon: ImageVector,
    label: String,
    value: String
) {
    val lingoColors = LocalLingoColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = lingoColors.royalBlue,
            modifier = Modifier.size(20.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value.ifBlank { "—" },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ProfilePersonalityDialog(
    isTr: Boolean,
    initialAvatarId: String,
    initialCustomPhotoPath: String,
    initialBio: String,
    initialYoutube: String,
    initialInstagram: String,
    initialWebsite: String,
    onDismiss: () -> Unit,
    onSave: (
        avatarPresetId: String,
        customAvatarPath: String,
        bio: String,
        youtubeUrl: String,
        instagramHandle: String,
        websiteUrl: String
    ) -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val context = LocalContext.current

    var selectedPresetId by remember { mutableStateOf(initialAvatarId) }
    var customPhotoPath by remember { mutableStateOf(initialCustomPhotoPath) }
    var bio by remember { mutableStateOf(initialBio) }
    var youtubeUrl by remember { mutableStateOf(initialYoutube) }
    var instagramHandle by remember { mutableStateOf(initialInstagram) }
    var websiteUrl by remember { mutableStateOf(initialWebsite) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = copyPickedAvatarToInternalStorage(context, uri)
            if (savedPath != null) {
                customPhotoPath = savedPath
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isTr) "Profilini Kişiselleştir" else "Personalize Your Profile",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UserAvatarBadge(
                        avatarPresetId = selectedPresetId,
                        customPhotoPath = customPhotoPath,
                        size = 58.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = lingoColors.royalBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("pick_gallery_avatar_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isTr) "Galeriden Fotoğraf Seç" else "Pick Photo",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        if (customPhotoPath.isNotBlank()) {
                            Text(
                                text = if (isTr) "Fotoğrafı Kaldır (Avatara Dön)" else "Remove photo",
                                style = MaterialTheme.typography.labelSmall,
                                color = lingoColors.wrongText,
                                modifier = Modifier.clickable { customPhotoPath = "" }
                            )
                        }
                    }
                }

                Text(
                    text = if (isTr) "Veya Karakter Avatarı Seç:" else "Or choose an Avatar Badge:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileAvatarPreset.entries.forEach { preset ->
                        val isChosen = customPhotoPath.isBlank() && selectedPresetId == preset.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isChosen) Color(preset.bgHex).copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                width = if (isChosen) 2.dp else 1.dp,
                                color = if (isChosen) Color(preset.bgHex) else lingoColors.border
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    customPhotoPath = ""
                                    selectedPresetId = preset.id
                                }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                UserAvatarBadge(avatarPresetId = preset.id, size = 34.dp)
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = if (isTr) preset.labelTr else preset.labelEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = bio,
                    onValueChange = { if (it.length <= 160) bio = it },
                    label = { Text(if (isTr) "Hakkında / Motto" else "Bio / Motto") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_bio_input")
                )

                OutlinedTextField(
                    value = youtubeUrl,
                    onValueChange = { if (it.length <= 160) youtubeUrl = it },
                    label = { Text(if (isTr) "YouTube Kanalın (@kullanıcı veya URL)" else "YouTube Channel") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_youtube_input")
                )

                OutlinedTextField(
                    value = instagramHandle,
                    onValueChange = { if (it.length <= 80) instagramHandle = it },
                    label = { Text("Instagram (@kullanici)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = websiteUrl,
                    onValueChange = { if (it.length <= 160) websiteUrl = it },
                    label = { Text(if (isTr) "Web Sitesi / X Linki" else "Website / X URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TactileButton(
                onClick = {
                    onSave(
                        selectedPresetId,
                        customPhotoPath,
                        bio,
                        youtubeUrl,
                        instagramHandle,
                        websiteUrl
                    )
                },
                containerColor = lingoColors.emerald,
                shadowColor = lingoColors.emeraldDark,
                modifier = Modifier.testTag("save_profile_personality_button")
            ) {
                Text(if (isTr) "KAYDET" else "SAVE")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isTr) "İptal" else "Cancel")
            }
        }
    )
}

