package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.components.TactileButton
import com.example.ui.theme.LocalLingoColors

private data class PolicyItemData(
    val id: String,
    val icon: ImageVector,
    val tint: Color,
    val badgeBg: Color,
    val title: String,
    val summary: String,
    val bullets: List<String>
)

@Composable
fun LegalConsentScreen(
    onAcceptAndContinue: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    var termsChecked by remember { mutableStateOf(true) }
    var cookiesChecked by remember { mutableStateOf(true) }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var expandAll by remember { mutableStateOf(false) }

    val policyItems = remember(lingoColors) {
        listOf(
            PolicyItemData(
                id = "terms",
                icon = Icons.Rounded.Gavel,
                tint = lingoColors.coral,
                badgeBg = lingoColors.coral.copy(alpha = 0.13f),
                title = "Kullanım Şartları & Abonelikler",
                summary = "7 dil kursu, kulüpler ve Play Store güvenceli abonelikler",
                bullets = listOf(
                    "LingoHop; dil öğrenimi dersleri, kulüp sistemi ve mini oyunlar sunar.",
                    "Kulüp adları ve takma adlarda saygılı topluluk kurallarına uyulmalıdır.",
                    "Ücretsiz planda kulüp kapasitesi 3 üye ile sınırlıdır. Özel Ders Pass (aylık ₺15), LingoHop Plus (aylık ₺59) ve Premium Pro Gamepass (aylık ₺119) Google Play Store üzerinden faturalandırılır ve Play Store Abonelikler menüsünden istendiğinde iptal edilebilir.",
                    "LingoHop Agent eklentisi dil öğrenimi ve uygulama içi rehberlik amaçlıdır."
                )
            ),
            PolicyItemData(
                id = "cookies",
                icon = Icons.Rounded.Cookie,
                tint = lingoColors.amberGoldDark,
                badgeBg = lingoColors.amberGold.copy(alpha = 0.16f),
                title = "Zorunlu Çerezler & Yerel Kayıt",
                summary = "Yalnızca oturum güvenliği ve XP/kalp kaydı; reklam takibi yok",
                bullets = listOf(
                    "Zorunlu Oturum Belirteçleri: Google ile Giriş ve Firebase kimlik doğrulama güvenliği için kullanılır.",
                    "Tercih ve İlerleme Depolama: XP, Altın, Kalp hakkı, seri durumu ve seçilen kurs cihaz içi DataStore ile korunur.",
                    "Üçüncü taraf reklam veya takip çerezi kullanılmaz. Play Store belirteçleri yalnızca üyelik doğrulaması içindir."
                )
            ),
            PolicyItemData(
                id = "privacy",
                icon = Icons.Rounded.PrivacyTip,
                tint = lingoColors.emeraldDark,
                badgeBg = lingoColors.emerald.copy(alpha = 0.14f),
                title = "KVKK ve Gizlilik Güvencesi",
                summary = "Profil bilgilerin şifreli Firebase altyapısında korunur",
                bullets = listOf(
                    "Profil bilgilerin (ad, soyad, e-posta ve takma ad) yalnızca hesabını oluşturmak, kulüp daveti ve liderlik tablosu senkronizasyonu sağlamak için güvenli Firebase sunucularında saklanır.",
                    "Verilerin üçüncü parti reklam ağlarıyla asla paylaşılmaz."
                )
            )
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    HorizontalDivider(thickness = 1.dp, color = lingoColors.border)
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .align(Alignment.CenterHorizontally)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TactileButton(
                            onClick = onAcceptAndContinue,
                            enabled = termsChecked && cookiesChecked,
                            fillWidth = true,
                            containerColor = lingoColors.coral,
                            shadowColor = lingoColors.coralDark,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("accept_legal_consent_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "KABUL ET VE BAŞLA",
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (!termsChecked || !cookiesChecked) {
                            Text(
                                text = "Devam etmek için her iki onayı da aktif etmelisin.",
                                style = MaterialTheme.typography.labelMedium,
                                color = lingoColors.coralDark,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val coralGlow = lingoColors.coral.copy(alpha = if (lingoColors.isDark) 0.14f else 0.11f)
        val emeraldGlow = lingoColors.emerald.copy(alpha = if (lingoColors.isDark) 0.14f else 0.10f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(coralGlow, Color.Transparent),
                            center = Offset(size.width * 0.90f, size.height * 0.06f),
                            radius = size.width * 0.62f
                        ),
                        radius = size.width * 0.62f,
                        center = Offset(size.width * 0.90f, size.height * 0.06f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(emeraldGlow, Color.Transparent),
                            center = Offset(size.width * 0.12f, size.height * 0.22f),
                            radius = size.width * 0.50f
                        ),
                        radius = size.width * 0.50f,
                        center = Offset(size.width * 0.12f, size.height * 0.22f)
                    )
                }
                .padding(innerPadding)
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Clean Editorial Hero Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(68.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            lingoColors.coral.copy(alpha = 0.20f),
                                            lingoColors.emerald.copy(alpha = 0.20f)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = lingoColors.emerald.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(22.dp)
                                )
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_logo_lingohop_clean),
                                contentDescription = "LingoHop Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = lingoColors.emerald,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.background),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 3.dp, y = 3.dp)
                                .size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = lingoColors.emerald.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "GİZLİLİK & GÜVENLİK",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp,
                                color = lingoColors.emeraldDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "Gizliliğin Bizimle Güvende",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Text(
                    text = "Üçüncü parti reklam takibi olmadan, sadece ilerlemeni ve hesabını güvende tutmak için gerekli koşulları aşağıda özetledik.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Summary-First Accordion Policy Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Politika Özeti",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = {
                            expandAll = !expandAll
                            expandedId = null
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            text = if (expandAll) "Tümünü Daralt" else "Tüm Detayları Aç",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = lingoColors.coral
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    policyItems.forEach { item ->
                        val isExpanded = expandAll || expandedId == item.id
                        PolicyAccordionCard(
                            item = item,
                            expanded = isExpanded,
                            onToggle = {
                                if (expandAll) {
                                    expandAll = false
                                    expandedId = item.id
                                } else {
                                    expandedId = if (expandedId == item.id) null else item.id
                                }
                            }
                        )
                    }
                }

                // Consent Confirmation Card Group
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Onay Tercihlerin",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    ConsentToggleRow(
                        checked = termsChecked,
                        onCheckedChange = { termsChecked = it },
                        title = "Kullanım Şartları & Abonelikler",
                        subtitle = "Uygulama kuralları ve Play Store abonelik koşullarını onaylıyorum.",
                        testTag = "checkbox_terms"
                    )

                    ConsentToggleRow(
                        checked = cookiesChecked,
                        onCheckedChange = { cookiesChecked = it },
                        title = "Zorunlu Çerezler & KVKK",
                        subtitle = "Oturum güvenliği, ilerleme kaydı ve gizlilik politikasını onaylıyorum.",
                        testTag = "checkbox_cookies"
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
fun LegalPoliciesDialog(
    onDismiss: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    var expandedId by remember { mutableStateOf<String?>("terms") }

    val items = remember(lingoColors) {
        listOf(
            PolicyItemData(
                id = "terms",
                icon = Icons.Rounded.Gavel,
                tint = lingoColors.coral,
                badgeBg = lingoColors.coral.copy(alpha = 0.14f),
                title = "Kullanım Şartları",
                summary = "Dersler, kulüpler ve Play Store abonelik koşulları",
                bullets = listOf(
                    "LingoHop dil dersleri, kulüpler, maskot Hoppy, görevler ve mini oyunlar içerir.",
                    "Özel Ders (₺15/ay), Plus (₺59/ay) ve Premium Pro Gamepass (₺119/ay) Google Play üzerinden faturalandırılır."
                )
            ),
            PolicyItemData(
                id = "cookies",
                icon = Icons.Rounded.Cookie,
                tint = lingoColors.amberGoldDark,
                badgeBg = lingoColors.amberGold.copy(alpha = 0.16f),
                title = "Çerez ve Veri Politikası",
                summary = "Reklamsız, yalnızca temel oturum ve senkronizasyon belirteçleri",
                bullets = listOf(
                    "Yalnızca kimlik doğrulama (Firebase Auth), ilerleme kaydı (DataStore/Firestore), App Check güvenliği ve Play Store abonelik doğrulama belirteçleri kullanılır.",
                    "Üçüncü taraf reklam izleme çerezi yoktur."
                )
            )
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, lingoColors.border),
            shadowElevation = 16.dp,
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .heightIn(max = 620.dp)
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(lingoColors.emerald.copy(alpha = 0.14f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = lingoColors.emeraldDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Çerezler & Şartlar",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Şeffaf veri ve abonelik politikası",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                    }
                }

                items.forEach { item ->
                    PolicyAccordionCard(
                        item = item,
                        expanded = expandedId == item.id,
                        onToggle = {
                            expandedId = if (expandedId == item.id) null else item.id
                        }
                    )
                }

                TactileButton(
                    onClick = onDismiss,
                    fillWidth = true,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("ANLADIM", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun PolicyAccordionCard(
    item: PolicyItemData,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "policy_chevron"
    )
    val borderColor by animateColorAsState(
        targetValue = if (expanded) item.tint.copy(alpha = 0.55f) else lingoColors.border,
        animationSpec = tween(200),
        label = "policy_border"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onToggle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(item.badgeBg)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = item.tint,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = item.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Daralt" else "Detayları Gör",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = chevronRotation }
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(240, easing = FastOutSlowInEasing)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) + fadeOut(tween(150))
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(thickness = 1.dp, color = lingoColors.border.copy(alpha = 0.7f))
                    item.bullets.forEach { bullet ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(item.tint)
                            )
                            Text(
                                text = bullet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsentToggleRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    subtitle: String,
    testTag: String
) {
    val lingoColors = LocalLingoColors.current
    val bgColor by animateColorAsState(
        targetValue = if (checked) lingoColors.selectedBg else MaterialTheme.colorScheme.surface,
        animationSpec = tween(200),
        label = "consent_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) lingoColors.coral else lingoColors.border,
        animationSpec = tween(200),
        label = "consent_border"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.86f,
        animationSpec = spring(stiffness = 650f, dampingRatio = 0.72f),
        label = "consent_check_scale"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Checkbox) { onCheckedChange(!checked) }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .graphicsLayer {
                        scaleX = checkScale
                        scaleY = checkScale
                    }
                    .clip(CircleShape)
                    .background(if (checked) lingoColors.coral else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (checked) lingoColors.coral else lingoColors.border,
                        shape = CircleShape
                    )
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
