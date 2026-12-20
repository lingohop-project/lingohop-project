package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppUiStrings
import com.example.data.PlanTier
import com.example.data.StudyTeamDoc
import com.example.data.TeamMemberDoc
import com.example.data.UserProfileDoc
import com.example.ui.CloudUiState
import com.example.ui.components.LuxuryAccentHairline
import com.example.ui.components.TactileButton
import com.example.ui.components.luxuryAtmosphere
import com.example.ui.components.luxuryHeaderBackground
import com.example.ui.theme.LocalLingoColors

@Composable
fun TeamsScreen(
    profile: UserProfileDoc?,
    appStrings: AppUiStrings,
    publicTeamsState: CloudUiState<List<StudyTeamDoc>>,
    teamMembersState: CloudUiState<List<TeamMemberDoc>>,
    isGuestMode: Boolean = false,
    isBusy: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    onCreateTeam: (String) -> Unit,
    onJoinTeam: (StudyTeamDoc) -> Unit,
    onJoinByCode: (String) -> Unit,
    onLeaveTeam: (StudyTeamDoc) -> Unit,
    onOpenGamepass: () -> Unit,
    onPlayClubGames: () -> Unit,
    onClearBanner: () -> Unit,
    onSignInToUnlock: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val effectivePlan = if (profile != null) PlanTier.fromRaw(profile.planTier) else PlanTier.FREE
    val isUserPro = effectivePlan == PlanTier.PRO
    val isUserPlus = effectivePlan == PlanTier.PLUS

    var newTeamName by remember { mutableStateOf("") }
    var inviteCodeInput by remember { mutableStateOf("") }

    val allTeams = (publicTeamsState as? CloudUiState.Success)?.data.orEmpty()
    val currentTeam = remember(profile?.teamId, allTeams) {
        val teamId = profile?.teamId.orEmpty()
        if (teamId.isBlank()) null else allTeams.firstOrNull { it.id == teamId }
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
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(lingoColors.emerald.copy(alpha = 0.22f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = appStrings.teamsTitle,
                                tint = lingoColors.emerald
                            )
                        }
                        Column {
                            Text(
                                text = appStrings.teamsTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isGuestMode || profile == null) {
                                    "Misafir Modu • Solo Oyun Salonu Açık"
                                } else if (isUserPro) {
                                    appStrings.teamsProSubtitle
                                } else {
                                    appStrings.teamsFreeSubtitle
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = if (isUserPro || isGuestMode) ({}) else onOpenGamepass,
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isUserPro -> lingoColors.amberGold
                            isUserPlus -> lingoColors.indigo
                            else -> Color.White.copy(alpha = 0.14f)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isUserPro) Icons.Rounded.AllInclusive else Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = if (isUserPro) Color.Black else lingoColors.amberGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when {
                                    isGuestMode -> "MİSAFİR"
                                    isUserPro -> "PRO ∞"
                                    isUserPlus -> "PLUS 10"
                                    else -> "ÜCRETSİZ 3"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isUserPro) Color.Black else Color.White
                            )
                        }
                    }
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (statusMessage != null || errorMessage != null) {
                    item(key = "team_feedback_banner") {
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
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = errorMessage ?: statusMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isErr) lingoColors.wrongText else lingoColors.correctText,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onClearBanner,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Mesajı kapat",
                                        tint = if (isErr) lingoColors.wrongText else lingoColors.correctText
                                    )
                                }
                            }
                        }
                    }
                }

                if (isGuestMode || profile == null) {
                    item(key = "guest_teams_unlock_card") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = lingoColors.navyDeep,
                            border = BorderStroke(1.5.dp, lingoColors.indigo.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = lingoColors.indigo.copy(alpha = 0.25f)
                                ) {
                                    Text(
                                        text = "BULUT KULÜPLERİ",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFD6CEFF),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Text(
                                    text = "Kulüp Kur, Arkadaşlarını Davet Et",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Çevrimiçi kulüp kurmak veya 6 haneli davet koduyla katılmak için giriş yapabilirsin. İstersen hemen şimdi 6 eğlenceli mini oyunu tek başına da oynayabilirsin!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                TactileButton(
                                    onClick = onSignInToUnlock,
                                    fillWidth = true,
                                    containerColor = lingoColors.coral,
                                    shadowColor = lingoColors.coralDark,
                                    modifier = Modifier.testTag("teams_guest_signin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RocketLaunch,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("GİRİŞ YAP / HESAP OLUŞTUR")
                                }
                                TactileButton(
                                    onClick = onPlayClubGames,
                                    fillWidth = true,
                                    containerColor = lingoColors.emerald,
                                    shadowColor = lingoColors.emeraldDark,
                                    modifier = Modifier.testTag("teams_guest_solo_games_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SportsEsports,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("SOLO OYUN SALONUNA GİT")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                if (!isUserPro) {
                    item(key = "pro_upsell_card") {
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
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = lingoColors.amberGoldDark,
                                    modifier = Modifier.size(30.dp)
                                )
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "${appStrings.gamepassTitle} • ${appStrings.gamepassPriceBadge}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = lingoColors.amberGoldDark
                                    )
                                    Text(
                                        text = appStrings.gamepassNotFreeNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                TextButton(
                                    onClick = onOpenGamepass,
                                    enabled = !isBusy,
                                    modifier = Modifier.testTag("teams_upgrade_pro_button")
                                ) {
                                    Text(
                                        text = "₺119/AY",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = lingoColors.coral
                                    )
                                }
                            }
                        }
                    }
                }

                if (profile.teamId.isNotBlank()) {
                    item(key = "active_team_card") {
                        if (currentTeam != null) {
                            CurrentTeamCard(
                                team = currentTeam,
                                appStrings = appStrings,
                                currentUserId = profile.userId,
                                isBusy = isBusy,
                                onPlayClubGames = onPlayClubGames,
                                onLeaveTeam = { onLeaveTeam(currentTeam) }
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, lingoColors.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp))
                                    Text("Kulüp bilgileri yükleniyor...")
                                }
                            }
                        }
                    }

                    item(key = "roster_header") {
                        Text(
                            text = "Kulüp Kadrosu",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    when (teamMembersState) {
                        CloudUiState.Loading -> {
                            item(key = "roster_loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        is CloudUiState.Error -> {
                            item(key = "roster_error") {
                                Text(
                                    text = teamMembersState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = lingoColors.coralDark
                                )
                            }
                        }

                        is CloudUiState.Success -> {
                            items(
                                items = teamMembersState.data.distinctBy { it.userId },
                                key = { it.userId }
                            ) { member ->
                                TeamMemberRow(
                                    member = member,
                                    isCurrentUser = member.userId == profile.userId
                                )
                            }
                        }
                    }
                } else {
                    item(key = "create_team_card") {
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
                                    text = appStrings.createTeamTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isUserPro) {
                                        "Premium Pro Gamepass üyesi olarak kulübün sınırsız üye ve 2x Kulüp Puanı destekler."
                                    } else {
                                        "Ücretsiz plan kulüpleri en fazla 3 üye alır. Bir kulüp kur veya katıl, Kulüp Oyunları oynayıp Liderlik Tablosunda yarış!"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = newTeamName,
                                    onValueChange = { newTeamName = it },
                                    label = { Text(appStrings.createTeamHint) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = lingoColors.royalBlue,
                                        unfocusedBorderColor = lingoColors.border
                                    ),
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("create_team_name_input")
                                )

                                TactileButton(
                                    onClick = {
                                        onCreateTeam(newTeamName)
                                        newTeamName = ""
                                    },
                                    enabled = newTeamName.trim().length >= 2 && !isBusy,
                                    fillWidth = true,
                                    modifier = Modifier.testTag("create_team_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isUserPro) "PRO KULÜP KUR (∞)" else "KULÜP KUR (MAKS 3)")
                                }
                            }
                        }
                    }

                    item(key = "join_by_code_card") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, lingoColors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = appStrings.joinCodeTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = inviteCodeInput,
                                        onValueChange = { inviteCodeInput = it.uppercase() },
                                        label = { Text("6 Haneli Kod") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Key,
                                                contentDescription = null,
                                                tint = lingoColors.royalBlue
                                            )
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = lingoColors.royalBlue,
                                            unfocusedBorderColor = lingoColors.border
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("join_code_input")
                                    )

                                    TactileButton(
                                        onClick = {
                                            onJoinByCode(inviteCodeInput)
                                            inviteCodeInput = ""
                                        },
                                        enabled = inviteCodeInput.trim().length >= 4 && !isBusy,
                                        containerColor = lingoColors.emerald,
                                        shadowColor = lingoColors.emeraldDark,
                                        modifier = Modifier.testTag("join_code_button")
                                    ) {
                                        Text("KATIL")
                                    }
                                }
                            }
                        }
                    }

                    item(key = "discover_teams_header") {
                        Text(
                            text = appStrings.discoverTeamsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }

                    when (publicTeamsState) {
                        CloudUiState.Loading -> {
                            item(key = "teams_loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        is CloudUiState.Error -> {
                            item(key = "teams_error") {
                                Text(
                                    text = publicTeamsState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = lingoColors.coralDark
                                )
                            }
                        }

                        is CloudUiState.Success -> {
                            if (publicTeamsState.data.isEmpty()) {
                                item(key = "teams_empty") {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.5.dp, lingoColors.border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Henüz kulüp yok — yukarıdan bir Kulüp kur, Kulüp Oyunları oyna ve Liderlik Tablosunda 1. sırayı al!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            } else {
                                items(
                                    items = publicTeamsState.data.distinctBy { it.id },
                                    key = { it.id }
                                ) { team ->
                                    PublicTeamCard(
                                        team = team,
                                        isBusy = isBusy,
                                        onJoin = { onJoinTeam(team) }
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun CurrentTeamCard(
    team: StudyTeamDoc,
    appStrings: AppUiStrings,
    currentUserId: String,
    isBusy: Boolean,
    onPlayClubGames: () -> Unit,
    onLeaveTeam: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val teamTier = PlanTier.fromRaw(team.planTier)
    val capacityLabel = when (teamTier) {
        PlanTier.PRO -> "${team.memberCount} / ∞ Üye • PRO"
        PlanTier.PLUS -> "${team.memberCount} / ${StudyTeamDoc.PLUS_MEMBER_LIMIT} Üye • PLUS"
        PlanTier.FREE -> "${team.memberCount} / ${StudyTeamDoc.FREE_MEMBER_LIMIT} Üye • ÜCRETSİZ"
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = lingoColors.navyDeep,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (team.ownerId == currentUserId) "KULÜBÜN (KURUCU)" else "KULÜBÜN",
                        style = MaterialTheme.typography.labelMedium,
                        color = lingoColors.amberGoldSoft
                    )
                    Text(
                        text = team.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "KOD: ${team.inviteCode}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = capacityLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = lingoColors.amberGoldSoft,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${team.totalTeamXp} ${appStrings.clubPointsLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }

            TactileButton(
                onClick = onPlayClubGames,
                fillWidth = true,
                containerColor = lingoColors.amberGold,
                shadowColor = lingoColors.amberGoldDark,
                contentColor = Color.Black,
                modifier = Modifier.testTag("play_club_games_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(appStrings.playClubGamesButton)
            }

            TactileButton(
                onClick = onLeaveTeam,
                enabled = !isBusy,
                fillWidth = true,
                containerColor = lingoColors.coral,
                shadowColor = lingoColors.coralDark,
                modifier = Modifier.testTag("leave_team_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("KULÜPTEN AYRIL")
            }
        }
    }
}

@Composable
private fun TeamMemberRow(
    member: TeamMemberDoc,
    isCurrentUser: Boolean
) {
    val lingoColors = LocalLingoColors.current
    val isPro = PlanTier.fromRaw(member.planTier) == PlanTier.PRO

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isCurrentUser) lingoColors.selectedBg else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, if (isCurrentUser) lingoColors.royalBlue else lingoColors.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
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
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(lingoColors.royalBlue.copy(alpha = 0.14f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = lingoColors.royalBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isCurrentUser) "${member.nickname} (Sen)" else member.nickname,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isPro) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = lingoColors.amberGoldSoft
                            ) {
                                Text(
                                    text = "PRO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = lingoColors.amberGoldDark,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = (if (member.role == "OWNER") "Kulüp Kurucusu" else "Üye") +
                            " • +${member.clubPointsContributed} Kulüp Puanı",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "${member.totalXp} XP",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = lingoColors.royalBlue
            )
        }
    }
}

@Composable
private fun PublicTeamCard(
    team: StudyTeamDoc,
    isBusy: Boolean,
    onJoin: () -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val teamTier = PlanTier.fromRaw(team.planTier)
    val capacityText = when (teamTier) {
        PlanTier.PRO -> "${team.memberCount} / ∞ Üye (PRO)"
        PlanTier.PLUS -> "${team.memberCount} / ${StudyTeamDoc.PLUS_MEMBER_LIMIT} Üye (PLUS)"
        PlanTier.FREE -> "${team.memberCount} / ${StudyTeamDoc.FREE_MEMBER_LIMIT} Üye (Ücretsiz)"
    }
    val isFull = team.isFullForTier

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, lingoColors.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("public_team_${team.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = team.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (teamTier != PlanTier.FREE) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = lingoColors.amberGoldSoft
                        ) {
                            Text(
                                text = if (teamTier == PlanTier.PRO) "PRO ∞" else "PLUS 10",
                                style = MaterialTheme.typography.labelSmall,
                                color = lingoColors.amberGoldDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "$capacityText • ${team.totalTeamXp} Puan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TactileButton(
                onClick = onJoin,
                enabled = !isFull && !isBusy,
                containerColor = if (isFull) lingoColors.disabledBg else lingoColors.royalBlue,
                shadowColor = if (isFull) lingoColors.disabledShadow else lingoColors.royalBlueDark,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier.testTag("join_team_${team.id}")
            ) {
                if (isFull) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("DOLU")
                } else {
                    Text("KATIL")
                }
            }
        }
    }
}
