package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.billing.PlayBillingState
import com.example.data.AppUiLanguage
import com.example.data.AppUiStrings
import com.example.data.CourseData
import com.example.data.CourseMeta
import com.example.data.CourseRegistry
import com.example.data.LanguageRegion
import com.example.data.StoreSubscriptionSku
import com.example.ui.theme.LocalLingoColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

private fun Context.findActivity(): Activity? =
    generateSequence(this) { (it as? ContextWrapper)?.baseContext }
        .filterIsInstance<Activity>()
        .firstOrNull()

@Composable
fun GamepassCheckoutDialog(
    uiLangCode: String,
    isBusy: Boolean,
    billingState: PlayBillingState,
    selectedSku: StoreSubscriptionSku = StoreSubscriptionSku.PRO_GAMEPASS,
    onDismiss: () -> Unit,
    onLaunchGooglePlayBilling: (Activity, StoreSubscriptionSku) -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val context = LocalContext.current
    val isTurkish = AppUiLanguage.fromCode(uiLangCode) == AppUiLanguage.TR
    val liveFormattedPrice = billingState.formattedPrices[selectedSku.skuId]
        ?: "₺${selectedSku.monthlyPriceTry},00 / ay"

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, lingoColors.amberGold),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(lingoColors.amberGoldSoft)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = lingoColors.amberGoldDark
                            )
                        }
                        Text(
                            text = if (isTurkish) selectedSku.titleTr else selectedSku.titleEn,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = if (isTurkish) "Kapat" else "Close"
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = lingoColors.royalBlue,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = selectedSku.inflationBadgeTr,
                            style = MaterialTheme.typography.labelMedium,
                            color = lingoColors.amberGoldSoft
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = liveFormattedPrice.substringBefore("/").trim().ifBlank { "₺${selectedSku.monthlyPriceTry},00" },
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = if (isTurkish) "TL / ay (Google Play)" else "TRY / month (Google Play)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }
                }

                BenefitLine(
                    icon = Icons.Rounded.AllInclusive,
                    tint = lingoColors.royalBlue,
                    text = if (isTurkish) {
                        "Sınırsız (∞) takım/kulüp üye kapasitesi (Plus: 10, Ücretsiz: 3)"
                    } else {
                        "Infinite (∞) team & club member limit (Plus: 10, Free: 3)"
                    }
                )
                BenefitLine(
                    icon = Icons.Rounded.SportsEsports,
                    tint = lingoColors.emeraldDark,
                    text = if (isTurkish) {
                        "6 Kulüp Oyununda 2x Kulüp Sıralama Puanı + Maskot Özel Ders dahil"
                    } else {
                        "2x Club Game points + Mascot Private Lessons Pass included"
                    }
                )
                BenefitLine(
                    icon = Icons.Rounded.Bolt,
                    tint = lingoColors.amberGoldDark,
                    text = if (isTurkish) {
                        "+${selectedSku.welcomeCoinsBonus} Altın hoş geldin bonusu & altın PRO rozeti"
                    } else {
                        "+${selectedSku.welcomeCoinsBonus} Gold Coins bonus & Golden PRO badge"
                    }
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ödeme doğrudan Google Play Store üzerinden gerçekleştirilir (Ürün Kodu: ${selectedSku.skuId}).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                if (billingState.errorNote != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = lingoColors.wrongBg,
                        border = BorderStroke(1.5.dp, lingoColors.wrongBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = billingState.errorNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = lingoColors.wrongText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else if (billingState.statusNote != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = lingoColors.correctBg,
                        border = BorderStroke(1.5.dp, lingoColors.correctBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = billingState.statusNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = lingoColors.correctText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                TactileButton(
                    onClick = {
                        context.findActivity()?.let { act ->
                            onLaunchGooglePlayBilling(act, selectedSku)
                        }
                    },
                    enabled = !isBusy && !billingState.isLaunchingFlow,
                    fillWidth = true,
                    containerColor = lingoColors.amberGold,
                    shadowColor = lingoColors.amberGoldDark,
                    contentColor = Color.Black,
                    modifier = Modifier.testTag("confirm_gamepass_purchase_button")
                ) {
                    if (billingState.isLaunchingFlow || isBusy) {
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
                        if (isTurkish) {
                            "GOOGLE PLAY İLE ÖDE • ₺${selectedSku.monthlyPriceTry}/AY"
                        } else {
                            "PAY VIA GOOGLE PLAY • ₺${selectedSku.monthlyPriceTry}/MO"
                        }
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(if (isTurkish) "Vazgeç" else "Not now")
                }
            }
        }
    }
}

@Composable
private fun BenefitLine(
    icon: ImageVector,
    tint: Color,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun LanguagePickerOverlay(
    selectedCourseCode: String,
    selectedUiCode: String,
    appStrings: AppUiStrings,
    onSelectCourseLanguage: (CourseData) -> Unit,
    onSelectAppUiLanguage: (AppUiLanguage) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val isTurkish = AppUiLanguage.fromCode(selectedUiCode) == AppUiLanguage.TR
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf(LanguageRegion.ALL) }
    var loadingCourseCode by remember { mutableStateOf<String?>(null) }

    val allMetas = CourseRegistry.allLanguageMetas
    val numberLocale = remember(isTurkish) { if (isTurkish) Locale("tr", "TR") else Locale.US }
    val numberFormat = remember(numberLocale) { NumberFormat.getIntegerInstance(numberLocale) }

    val filteredMetas = remember(searchQuery, selectedRegion, allMetas) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        allMetas.filter { meta ->
            val regionOk = selectedRegion == LanguageRegion.ALL || meta.region == selectedRegion
            val queryOk = q.isEmpty() ||
                meta.languageName.lowercase(Locale.ROOT).contains(q) ||
                meta.nativeName.lowercase(Locale.ROOT).contains(q) ||
                meta.languageCode.lowercase(Locale.ROOT).contains(q) ||
                meta.badgeLabel.lowercase(Locale.ROOT).contains(q)
            regionOk && queryOk
        }
    }

    val goldAccent = lingoColors.amberGold
    val cyanAccent = Color(0xFF38BDF8)
    val sheetShape = RoundedCornerShape(30.dp)
    val scrimColor = if (isDark) Color(0xA8050918) else Color(0x7A0F1A36)
    val sheetTextPrimary = Color.White
    val sheetTextSecondary = Color.White.copy(alpha = 0.72f)

    BackHandler(enabled = loadingCourseCode == null) { onDismiss() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        scrimColor.copy(alpha = (scrimColor.alpha * 0.92f).coerceIn(0f, 1f)),
                        scrimColor,
                        Color(0xB8040712)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (loadingCourseCode == null) onDismiss() }
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle ambient prismatic glow behind the floating liquid crystal sheet
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .shadow(
                    elevation = 36.dp,
                    shape = sheetShape,
                    ambientColor = cyanAccent.copy(alpha = 0.25f),
                    spotColor = goldAccent.copy(alpha = 0.22f)
                )
                .clip(sheetShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF192852).copy(alpha = 0.76f),
                            Color(0xFF0C142B).copy(alpha = 0.84f),
                            Color(0xFF102A3F).copy(alpha = 0.78f)
                        )
                    )
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.52f),
                            cyanAccent.copy(alpha = 0.36f),
                            goldAccent.copy(alpha = 0.32f),
                            Color.White.copy(alpha = 0.16f)
                        )
                    ),
                    shape = sheetShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            // Top diagonal liquid specular sheen overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.03f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(46.dp)
                                .liquidGlassCard(
                                    isDark = true,
                                    accent = cyanAccent,
                                    shape = RoundedCornerShape(15.dp),
                                    borderWidth = 1.2.dp
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = cyanAccent,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = appStrings.switchCourseTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = sheetTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isTurkish) {
                                    "${allMetas.size} Dil • 1.200+ Seviye"
                                } else {
                                    "${allMetas.size} Languages • 1,200+ Levels"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = goldAccent
                            )
                        }
                    }
                    IconButton(
                        onClick = { if (loadingCourseCode == null) onDismiss() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_language_picker_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (isTurkish) "Kapat" else "Close",
                                tint = sheetTextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // App UI language segmented frosted pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTurkish) "Arayüz" else "App UI",
                        style = MaterialTheme.typography.labelMedium,
                        color = sheetTextSecondary,
                        modifier = Modifier.padding(end = 2.dp)
                    )
                    AppUiLanguage.entries.forEach { uiLang ->
                        val active = uiLang.code == selectedUiCode
                        Surface(
                            onClick = { onSelectAppUiLanguage(uiLang) },
                            shape = RoundedCornerShape(50),
                            color = if (active) goldAccent.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(
                                1.2.dp,
                                if (active) goldAccent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.20f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ui_lang_${uiLang.code}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(text = uiLang.flag, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiLang.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) Color(0xFFFFE599) else sheetTextPrimary
                                )
                            }
                        }
                    }
                }

                // Frosted Liquid Glass Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .liquidGlassCard(
                            isDark = true,
                            accent = if (searchQuery.isNotBlank()) cyanAccent else Color.White,
                            shape = RoundedCornerShape(18.dp),
                            borderWidth = if (searchQuery.isNotBlank()) 1.4.dp else 1.dp
                        )
                        .padding(start = 14.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = if (searchQuery.isNotBlank()) cyanAccent else sheetTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = if (isTurkish) "Dil ara (ör. İtalyanca, Korece, fr)..." else "Search 47 languages (e.g. Italian, Korean)...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = sheetTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = sheetTextPrimary,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(goldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("language_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (isTurkish) "Temizle" else "Clear",
                                tint = sheetTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Region filter pills
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(LanguageRegion.entries, key = { it.name }) { region ->
                        val active = region == selectedRegion
                        Surface(
                            onClick = { selectedRegion = region },
                            shape = RoundedCornerShape(50),
                            color = if (active) cyanAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(
                                1.15.dp,
                                if (active) cyanAccent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.18f)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("region_filter_${region.name.lowercase(Locale.ROOT)}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = if (isTurkish) region.labelTr else region.labelEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = if (active) Color(0xFFBAE6FD) else sheetTextPrimary.copy(alpha = 0.86f)
                                )
                            }
                        }
                    }
                }

                // Subtle divider + live result count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = appStrings.switchCourseSubtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = sheetTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.10f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.20f))
                    ) {
                        Text(
                            text = "${filteredMetas.size} / ${allMetas.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = cyanAccent,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                // Language cards list
                if (filteredMetas.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = sheetTextSecondary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (isTurkish) "Aramana uygun dil bulunamadı" else "No matching language found",
                                style = MaterialTheme.typography.bodyLarge,
                                color = sheetTextPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        contentPadding = PaddingValues(bottom = 6.dp)
                    ) {
                        items(filteredMetas, key = { it.languageCode }) { meta ->
                            val isSelected = meta.languageCode == selectedCourseCode
                            val isLoadingThis = meta.languageCode == loadingCourseCode
                            LiquidGlassLanguageCard(
                                meta = meta,
                                isSelected = isSelected,
                                isLoading = isLoadingThis,
                                isTurkish = isTurkish,
                                formattedStageCount = numberFormat.format(meta.estimatedStages),
                                goldAccent = goldAccent,
                                cyanAccent = cyanAccent,
                                onClick = {
                                    if (loadingCourseCode != null) return@LiquidGlassLanguageCard
                                    loadingCourseCode = meta.languageCode
                                    scope.launch {
                                        val hydrated = withContext(Dispatchers.Default) {
                                            CourseRegistry.getCourse(meta.languageCode)
                                        }
                                        loadingCourseCode = null
                                        onSelectCourseLanguage(hydrated)
                                        onDismiss()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassLanguageCard(
    meta: CourseMeta,
    isSelected: Boolean,
    isLoading: Boolean,
    isTurkish: Boolean,
    formattedStageCount: String,
    goldAccent: Color,
    cyanAccent: Color,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(20.dp)
    val borderAccent = if (isSelected) goldAccent else Color.White.copy(alpha = 0.65f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .clip(cardShape)
            .background(
                brush = if (isSelected) {
                    Brush.linearGradient(
                        colors = listOf(
                            goldAccent.copy(alpha = 0.24f),
                            Color(0xFF1A284C).copy(alpha = 0.72f),
                            cyanAccent.copy(alpha = 0.14f)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.11f),
                            Color(0xFF15203E).copy(alpha = 0.56f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    )
                }
            )
            .border(
                width = if (isSelected) 1.6.dp else 1.dp,
                brush = Brush.verticalGradient(
                    colors = if (isSelected) {
                        listOf(
                            Color(0xFFFFEEAD),
                            goldAccent.copy(alpha = 0.78f),
                            cyanAccent.copy(alpha = 0.45f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.30f),
                            borderAccent.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    }
                ),
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp)
            .testTag("select_course_${meta.languageCode}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) goldAccent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSelected) goldAccent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.22f),
                        shape = CircleShape
                    )
            ) {
                Text(text = meta.flagEmoji, fontSize = 22.sp)
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = meta.languageName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = meta.badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color(0xFFFFE599) else Color.White.copy(alpha = 0.80f),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = if (isTurkish) {
                        "${meta.nativeName} • $formattedStageCount Seviye"
                    } else {
                        "${meta.nativeName} • $formattedStageCount Levels"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.4.dp,
                        color = goldAccent
                    )
                }
                isSelected -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(goldAccent)
                            .border(1.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = if (isTurkish) "Seçili" else "Selected",
                            tint = Color(0xFF14182B),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .border(1.2.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    )
                }
            }
        }
    }
}

