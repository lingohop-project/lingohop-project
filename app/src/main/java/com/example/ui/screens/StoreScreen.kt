package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.billing.PlayBillingState
import com.example.data.AppUiLanguage
import com.example.data.AppUiStrings
import com.example.data.PlanTier
import com.example.data.StoreCoinItemId
import com.example.data.StoreSubscriptionSku
import com.example.data.UserProfileDoc
import com.example.data.UserProgress
import com.example.ui.components.LuxuryAccentHairline
import com.example.ui.components.TactileButton
import com.example.ui.components.luxuryAtmosphere
import com.example.ui.components.luxuryHeaderBackground
import com.example.ui.components.luxuryMetallicBorder
import com.example.ui.theme.LocalLingoColors

private fun Context.findHostActivity(): Activity? =
    generateSequence(this) { (it as? ContextWrapper)?.baseContext }
        .filterIsInstance<Activity>()
        .firstOrNull()

@Composable
fun StoreScreen(
    progress: UserProgress,
    profile: UserProfileDoc?,
    appStrings: AppUiStrings,
    uiLangCode: String,
    isGuestMode: Boolean,
    billingState: PlayBillingState,
    isSocialBusy: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    onBuyCoinItem: (StoreCoinItemId) -> Unit,
    onPurchaseSubscription: (Activity, StoreSubscriptionSku) -> Unit,
    onEquipAccessory: (String) -> Unit,
    onOpenMascot: () -> Unit,
    onCancelPro: () -> Unit,
    onClearBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val context = LocalContext.current
    val isTr = AppUiLanguage.fromCode(uiLangCode) == AppUiLanguage.TR
    val effectivePlan = if (profile != null) PlanTier.fromRaw(profile.planTier) else progress.planTierEnum
    val hasPrivateLessons = progress.hasPrivateLessonsAccess || (profile?.hasPrivateLessonsAccess == true)

    Column(
        modifier = modifier
            .fillMaxSize()
            .luxuryAtmosphere(
                baseColor = MaterialTheme.colorScheme.background,
                topTint = lingoColors.amberGold,
                bottomTint = lingoColors.indigo,
                isDark = lingoColors.isDark
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .luxuryHeaderBackground(accent = lingoColors.amberGold)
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
                                .background(lingoColors.amberGold.copy(alpha = 0.22f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = if (isTr) "LingoHop Mağazası" else "LingoHop Store",
                                tint = lingoColors.amberGold
                            )
                        }
                        Column {
                            Text(
                                text = if (isTr) "LingoHop Mağaza" else "LingoHop Store",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = if (isTr) {
                                    "Avantaj paketleri, Özel Ders kostümleri & Gamepass"
                                } else {
                                    "Boosts, Tutor outfits & Play subscriptions"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = lingoColors.amberGoldSoft,
                        modifier = Modifier.testTag("store_coins_balance_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = lingoColors.amberGoldDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${progress.goldCoins}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }
                    }
                }
                LuxuryAccentHairline(accent = lingoColors.coral, goldHint = lingoColors.amberGold, height = 2.dp)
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
                if (statusMessage != null || errorMessage != null || billingState.errorNote != null || billingState.statusNote != null) {
                    item(key = "store_feedback_banner") {
                        val isErr = errorMessage != null || billingState.errorNote != null
                        val message = errorMessage ?: billingState.errorNote ?: statusMessage ?: billingState.statusNote.orEmpty()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isErr) lingoColors.wrongBg else lingoColors.correctBg,
                            border = BorderStroke(
                                1.5.dp,
                                if (isErr) lingoColors.wrongBorder else lingoColors.correctBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isErr) lingoColors.wrongText else lingoColors.correctText,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = onClearBanner, modifier = Modifier.size(48.dp)) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = if (isTr) "Kapat" else "Close",
                                        tint = if (isErr) lingoColors.wrongText else lingoColors.correctText
                                    )
                                }
                            }
                        }
                    }
                }

                // Active Inventory & Powerups Overview
                item(key = "store_inventory_card") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = lingoColors.navyDeep,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .luxuryMetallicBorder(
                                accent = lingoColors.amberGold,
                                width = 1.25.dp,
                                shape = RoundedCornerShape(22.dp),
                                topHighlightAlpha = 0.45f
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isTr) "Çantan & Aktif Avantajların" else "Your Inventory & Perks",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = when (effectivePlan) {
                                        PlanTier.PRO -> lingoColors.amberGold
                                        PlanTier.PLUS -> lingoColors.indigo
                                        PlanTier.FREE -> Color.White.copy(alpha = 0.16f)
                                    }
                                ) {
                                    Text(
                                        text = when (effectivePlan) {
                                            PlanTier.PRO -> "PRO ∞"
                                            PlanTier.PLUS -> "PLUS"
                                            PlanTier.FREE -> if (isGuestMode) "MİSAFİR" else "ÜCRETSİZ"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (effectivePlan == PlanTier.PRO) Color.Black else Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                InventoryChip(
                                    icon = Icons.Rounded.Favorite,
                                    tint = lingoColors.coral,
                                    label = if (isTr) "Kalp" else "Hearts",
                                    value = "${progress.hearts}/${UserProgress.MAX_HEARTS}",
                                    modifier = Modifier.weight(1f)
                                )
                                InventoryChip(
                                    icon = Icons.Rounded.AcUnit,
                                    tint = lingoColors.skyCyan,
                                    label = if (isTr) "Koruma" else "Freezes",
                                    value = "${progress.streakFreezes}",
                                    modifier = Modifier.weight(1f)
                                )
                                InventoryChip(
                                    icon = Icons.Rounded.Bolt,
                                    tint = lingoColors.amberGold,
                                    label = "2x XP",
                                    value = "${progress.xpBoostCharges}",
                                    modifier = Modifier.weight(1f)
                                )
                                InventoryChip(
                                    icon = Icons.Rounded.Lightbulb,
                                    tint = lingoColors.emerald,
                                    label = if (isTr) "İpucu" else "Hints",
                                    value = "${progress.bonusHintPacks}",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (hasPrivateLessons) {
                                        if (isTr) "Özel Ders Pass: AÇIK (Hoppy)" else "Private Lessons: UNLOCKED"
                                    } else {
                                        if (isTr) "Özel Ders Pass: Kilitli (₺15/ay)" else "Private Lessons: Locked (₺15/mo)"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (hasPrivateLessons) lingoColors.emerald else Color(0xFFD6F5F1)
                                )
                                TextButton(onClick = onOpenMascot) {
                                    Text(
                                        text = if (isTr) "Özel Ders'e Git →" else "Go to Private →",
                                        color = lingoColors.amberGold,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Inflation Pricing Notice Banner
                item(key = "inflation_notice_card") {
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
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(lingoColors.amberGold)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = Color.Black
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isTr) {
                                        "Enflasyon Güncellemesi & Öğrenci Özel Ders Sabit Fiyatı"
                                    } else {
                                        "2026 Inflation Pricing & Fixed ₺15 Private Lessons"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.Black
                                )
                                Text(
                                    text = if (isTr) {
                                        "Güncel maliyetler nedeniyle Plus (₺59/ay) ve Premium Pro (₺119/ay) olarak güncellendi. Maskot Hoppy ile 1'e 1 Özel Ders Pass ise öğrenciler için ₺15/ay sabit!"
                                    } else {
                                        "Adjusted for inflation: Plus is ₺59/mo and Premium Pro is ₺119/mo (from ₺20). Private Lessons with Mascot Hoppy stays ₺15/mo!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF3E2D00)
                                )
                            }
                        }
                    }
                }

                // Google Play Paid Subscriptions Section
                item(key = "subscriptions_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isTr) "Google Play Üyelik & Özel Ders Pass" else "Google Play Subscriptions & Passes",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (isTr) {
                                "APK ve Play Store kullanıcılarının tamamı paketleri ve avantajları görebilir; satın alma Play Store üzerinden güvence altına alınır."
                            } else {
                                "Visible for all APK and Play Store users; checkout runs through Google Play Billing."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(StoreSubscriptionSku.entries, key = { it.skuId }) { sku ->
                    val isOwned = when (sku) {
                        StoreSubscriptionSku.PRIVATE_LESSONS -> hasPrivateLessons
                        StoreSubscriptionSku.PLUS_GAMEPASS -> effectivePlan == PlanTier.PLUS || effectivePlan == PlanTier.PRO
                        StoreSubscriptionSku.PRO_GAMEPASS -> effectivePlan == PlanTier.PRO
                    }
                    val livePrice = billingState.formattedPrices[sku.skuId] ?: "₺${sku.monthlyPriceTry},00 / ay"
                    val isLaunchingThis = billingState.isLaunchingFlow && billingState.activeLaunchingSku == sku.skuId

                    SubscriptionPassCard(
                        sku = sku,
                        livePrice = livePrice,
                        isTr = isTr,
                        isOwned = isOwned,
                        isProBundleCoversPrivate = sku == StoreSubscriptionSku.PRIVATE_LESSONS && effectivePlan == PlanTier.PRO,
                        isBusy = isSocialBusy || isLaunchingThis,
                        onBuyClick = {
                            context.findHostActivity()?.let { act ->
                                onPurchaseSubscription(act, sku)
                            }
                        },
                        onManagePro = if (sku == StoreSubscriptionSku.PRO_GAMEPASS && effectivePlan == PlanTier.PRO && !isGuestMode) {
                            onCancelPro
                        } else null
                    )
                }

                // Google Play Subscription Policy Disclosure (Mandatory Compliance)
                item(key = "play_subscription_policy_disclosure") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, lingoColors.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("store_play_policy_disclosure")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isTr) "Google Play Abonelik Koşulları" else "Google Play Subscription Terms",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isTr) {
                                    "Abonelikler Google Play hesabınız üzerinden ücretlendirilir ve mevcut dönem bitmeden en az 24 saat önce iptal edilmedikçe her ay otomatik yenilenir. İstediğiniz zaman Google Play Store > Ödemeler ve abonelikler > Abonelikler bölümünden yönetebilir veya iptal edebilirsiniz."
                                } else {
                                    "Subscriptions are billed through your Google Play account and renew automatically each month unless canceled at least 24 hours before the current period ends. You can manage or cancel anytime in Google Play Store > Payments & subscriptions > Subscriptions."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Gold Coin Store Advantages Section
                item(key = "coin_items_header") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Text(
                            text = if (isTr) "Altın ile Hemen Açılan Avantajlar" else "Gold Coin Power-Ups & Cosmetics",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (isTr) {
                                "Dersler, Günlük Görevler ve Oyun Salonundan topladığın Altınlarla anında güçlen!"
                            } else {
                                "Spend Gold Coins earned from lessons, quests, and arcade games!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(StoreCoinItemId.entries, key = { it.id }) { item ->
                    val isAccessoryUnlocked = item.accessoryKey != null &&
                        item.accessoryKey in progress.unlockedMascotAccessories
                    val isAccessoryEquipped = item.accessoryKey != null &&
                        item.accessoryKey == progress.equippedMascotAccessory

                    CoinAdvantageCard(
                        item = item,
                        isTr = isTr,
                        canAfford = progress.goldCoins >= item.coinCost,
                        isAccessoryUnlocked = isAccessoryUnlocked,
                        isAccessoryEquipped = isAccessoryEquipped,
                        onBuy = { onBuyCoinItem(item) },
                        onEquip = {
                            item.accessoryKey?.let { key ->
                                onEquipAccessory(if (isAccessoryEquipped) "" else key)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun InventoryChip(
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.1f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SubscriptionPassCard(
    sku: StoreSubscriptionSku,
    livePrice: String,
    isTr: Boolean,
    isOwned: Boolean,
    isProBundleCoversPrivate: Boolean,
    isBusy: Boolean,
    onBuyClick: () -> Unit,
    onManagePro: (() -> Unit)?
) {
    val lingoColors = LocalLingoColors.current
    val (accent, accentDark, softBg, icon) = when (sku) {
        StoreSubscriptionSku.PRIVATE_LESSONS -> listOf(lingoColors.emerald, lingoColors.emeraldDark, lingoColors.correctBg, Icons.Rounded.School)
        StoreSubscriptionSku.PLUS_GAMEPASS -> listOf(lingoColors.indigo, lingoColors.indigoDark, lingoColors.violetSoft, Icons.Rounded.AutoAwesome)
        StoreSubscriptionSku.PRO_GAMEPASS -> listOf(lingoColors.amberGold, lingoColors.amberGoldDark, lingoColors.amberGoldSoft, Icons.Rounded.WorkspacePremium)
    }
    val accentColor = accent as Color
    val accentDarkColor = accentDark as Color
    val softColor = softBg as Color
    val iconVec = icon as ImageVector

    val perks = when (sku) {
        StoreSubscriptionSku.PRIVATE_LESSONS -> if (isTr) {
            listOf(
                "Hoppy ile canlı görüntülü 1'e 1 yapay zeka Özel Ders açılır",
                "Gramer, Konuşma Rol Yapma, Telaffuz & Çeviri Koçu",
                "+100 Hoş Geldin Altını hediye • Sabit öğrenci fiyatı ₺15/ay"
            )
        } else {
            listOf(
                "Unlocks live video 1-on-1 AI Private Lessons with Hoppy",
                "Grammar, Speaking Roleplay, Pronunciation & Translation Coach",
                "+100 Bonus Gold Coins • Fixed student price ₺15/mo"
            )
        }
        StoreSubscriptionSku.PLUS_GAMEPASS -> if (isTr) {
            listOf(
                "Kulüpte 10 üyeye kadar genişletilmiş kapasite",
                "Günlük +200 Altın hoş geldin bonusu & 1.5x XP hızı",
                "Zor sorularda ek ipucu desteği & PLUS rozeti"
            )
        } else {
            listOf(
                "Up to 10 club members (vs 3 Free)",
                "+200 Bonus Gold Coins & 1.5x XP boost",
                "Extra hint support & PLUS badge"
            )
        }
        StoreSubscriptionSku.PRO_GAMEPASS -> if (isTr) {
            listOf(
                "Sınırsız (∞) Kulüp Üyesi + 2x Kulüp Sıralama Puanı",
                "Hoppy Canlı Özel Ders (₺15/ay) pakete DAHİL!",
                "+500 Hoş Geldin Altını + Altın PRO rozeti + 2x XP"
            )
        } else {
            listOf(
                "Infinite (∞) Club Members + 2x Club Leaderboard Points",
                "Includes Hoppy Live Private Lessons Pass (₺15/mo value)",
                "+500 Bonus Gold Coins + Gold PRO badge + 2x XP"
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (isOwned) softColor else MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, if (isOwned || sku == StoreSubscriptionSku.PRO_GAMEPASS) accentColor else lingoColors.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("store_sub_${sku.skuId}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accentColor.copy(alpha = 0.18f))
                    ) {
                        Icon(
                            imageVector = iconVec,
                            contentDescription = null,
                            tint = accentDarkColor,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accentColor.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = sku.inflationBadgeTr,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentDarkColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isTr) sku.titleTr else sku.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    if (sku.oldPriceTry != null) {
                        Text(
                            text = "₺${sku.oldPriceTry}/ay",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                    Text(
                        text = livePrice,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentDarkColor
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                perks.forEach { line ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = accentDarkColor,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp)
                        )
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (isOwned) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor.copy(alpha = 0.22f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when {
                            isProBundleCoversPrivate -> "AKTİF ✓ (PRO Gamepass ile Açık)"
                            isTr -> "AKTİF ABONELİK ✓"
                            else -> "ACTIVE SUBSCRIPTION ✓"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentDarkColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
                if (onManagePro != null) {
                    TextButton(
                        onClick = onManagePro,
                        enabled = !isBusy,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            text = if (isTr) "ABONELİĞİ YÖNET / İPTAL ET" else "MANAGE / CANCEL SUBSCRIPTION",
                            color = lingoColors.wrongText
                        )
                    }
                }
            } else {
                TactileButton(
                    onClick = onBuyClick,
                    enabled = !isBusy,
                    fillWidth = true,
                    containerColor = accentColor,
                    shadowColor = accentDarkColor,
                    contentColor = if (sku == StoreSubscriptionSku.PRO_GAMEPASS) Color.Black else Color.White,
                    modifier = Modifier.testTag("store_buy_sub_${sku.skuId}")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = if (sku == StoreSubscriptionSku.PRO_GAMEPASS) Color.Black else Color.White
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
                            "GOOGLE PLAY İLE AL • ₺${sku.monthlyPriceTry}/AY"
                        } else {
                            "GET ON GOOGLE PLAY • ₺${sku.monthlyPriceTry}/MO"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CoinAdvantageCard(
    item: StoreCoinItemId,
    isTr: Boolean,
    canAfford: Boolean,
    isAccessoryUnlocked: Boolean,
    isAccessoryEquipped: Boolean,
    onBuy: () -> Unit,
    onEquip: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val (icon, tint, softBg) = when (item) {
        StoreCoinItemId.REFILL_HEARTS -> Triple(Icons.Rounded.Favorite, lingoColors.coral, lingoColors.selectedBg)
        StoreCoinItemId.STREAK_FREEZE -> Triple(Icons.Rounded.AcUnit, lingoColors.skyCyanDark, lingoColors.skyCyanSoft)
        StoreCoinItemId.XP_BOOST_PACK -> Triple(Icons.Rounded.Bolt, lingoColors.amberGoldDark, lingoColors.amberGoldSoft)
        StoreCoinItemId.BONUS_HINT_PACK -> Triple(Icons.Rounded.Lightbulb, lingoColors.emeraldDark, lingoColors.correctBg)
        StoreCoinItemId.CLUB_BOOST_PACK -> Triple(Icons.Rounded.SportsEsports, lingoColors.indigoDark, lingoColors.violetSoft)
        StoreCoinItemId.MASCOT_CROWN,
        StoreCoinItemId.MASCOT_SUNGLASSES,
        StoreCoinItemId.MASCOT_BOWTIE -> Triple(Icons.Rounded.Pets, lingoColors.berryRoseDark, lingoColors.selectedBg)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.5.dp,
            if (isAccessoryEquipped) lingoColors.emerald else lingoColors.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("store_coin_${item.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(softBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (isTr) item.titleTr else item.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isTr) item.subtitleTr else item.subtitleEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isAccessoryUnlocked) {
                TactileButton(
                    onClick = onEquip,
                    containerColor = if (isAccessoryEquipped) lingoColors.emerald else lingoColors.indigo,
                    shadowColor = if (isAccessoryEquipped) lingoColors.emeraldDark else lingoColors.indigoDark,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("store_equip_${item.id}")
                ) {
                    Text(if (isAccessoryEquipped) "TAKILI ✓" else "GİY")
                }
            } else {
                TactileButton(
                    onClick = onBuy,
                    containerColor = if (canAfford) lingoColors.amberGold else lingoColors.disabledBg,
                    shadowColor = if (canAfford) lingoColors.amberGoldDark else lingoColors.disabledShadow,
                    contentColor = if (canAfford) Color.Black else lingoColors.disabledText,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("store_buy_${item.id}")
                ) {
                    Text("${item.coinCost} \uD83E\uDE99")
                }
            }
        }
    }
}
