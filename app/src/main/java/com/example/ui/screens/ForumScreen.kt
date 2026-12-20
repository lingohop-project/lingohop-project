package com.example.ui.screens

import android.os.Build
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppUiLanguage
import com.example.data.ForumCategory
import com.example.data.ForumPostDoc
import com.example.data.ForumPostStatus
import com.example.ui.CloudUiState
import com.example.ui.components.LuxuryAccentHairline
import com.example.ui.components.TactileButton
import com.example.ui.components.UserAvatarBadge
import com.example.ui.components.luxuryAtmosphere
import com.example.ui.components.luxuryHeaderBackground
import com.example.ui.components.openExternalUrlSafely
import com.example.ui.theme.LocalLingoColors
import java.text.SimpleDateFormat
import java.util.Locale

private enum class ForumFilterTab(val labelTr: String, val labelEn: String, val category: ForumCategory?) {
    ALL("Tümü", "All", null),
    SUGGESTION("Öneriler", "Suggestions", ForumCategory.SUGGESTION),
    BUG("Hatalar", "Bug Reports", ForumCategory.BUG),
    GENERAL("Genel", "General", ForumCategory.GENERAL)
}

@Composable
fun ForumScreen(
    currentUserId: String,
    uiLangCode: String,
    forumState: CloudUiState<List<ForumPostDoc>>,
    isGuestMode: Boolean,
    isBusy: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    onCreatePost: (category: ForumCategory, title: String, body: String, deviceInfo: String) -> Unit,
    onToggleUpvote: (postId: String) -> Unit,
    onDeletePost: (postId: String) -> Unit,
    onClearBanner: () -> Unit,
    onSignInToUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lingoColors = LocalLingoColors.current
    val context = LocalContext.current
    val isTr = AppUiLanguage.fromCode(uiLangCode) == AppUiLanguage.TR

    var activeFilter by remember { mutableStateOf(ForumFilterTab.ALL) }
    var showComposeDialog by remember { mutableStateOf(false) }
    var hiddenPostIds by remember { mutableStateOf(setOf<String>()) }
    var reportTargetPost by remember { mutableStateOf<ForumPostDoc?>(null) }
    var localModerationNotice by remember { mutableStateOf<String?>(null) }

    if (showComposeDialog) {
        ForumComposeDialog(
            isTr = isTr,
            onDismiss = { showComposeDialog = false },
            onSubmit = { category, title, body, deviceInfo ->
                onCreatePost(category, title, body, deviceInfo)
                showComposeDialog = false
            }
        )
    }

    reportTargetPost?.let { target ->
        ForumReportDialog(
            isTr = isTr,
            postTitle = target.title,
            onDismiss = { reportTargetPost = null },
            onConfirmReport = { reason ->
                hiddenPostIds = hiddenPostIds + target.id
                reportTargetPost = null
                localModerationNotice = if (isTr) {
                    "Bildiriminiz alındı ($reason) ve gönderi ekranınızdan gizlendi."
                } else {
                    "Report submitted ($reason) and post hidden from your feed."
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .luxuryAtmosphere(
                baseColor = MaterialTheme.colorScheme.background,
                topTint = lingoColors.skyCyan,
                bottomTint = lingoColors.indigo,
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
                                .background(lingoColors.skyCyan.copy(alpha = 0.22f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = "Forum",
                                tint = Color(0xFF3BF0FF)
                            )
                        }
                        Column {
                            Text(
                                text = if (isTr) "Topluluk Forumu" else "Community Forum",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = if (isTr) {
                                    "Önerilerini paylaş & hataları doğrudan bildir"
                                } else {
                                    "Share feature ideas & report bugs directly"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    if (!isGuestMode && currentUserId.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = lingoColors.coral,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !isBusy) { showComposeDialog = true }
                                .testTag("forum_new_post_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isTr) "Yeni Gönderi" else "New Post",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Category filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForumFilterTab.entries.forEach { tab ->
                        val selected = activeFilter == tab
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) lingoColors.skyCyan else Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { activeFilter = tab }
                                .testTag("forum_filter_${tab.name.lowercase()}")
                        ) {
                            Text(
                                text = if (isTr) tab.labelTr else tab.labelEn,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) Color(0xFF061326) else Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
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
            if (isGuestMode || currentUserId.isBlank()) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "forum_guest_card") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, lingoColors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isTr) {
                                        "Öneri & Hata Bildirim Forumuna Katıl"
                                    } else {
                                        "Join the Suggestions & Bug Forum"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isTr) {
                                        "LingoHop geliştiricilerine yeni özellik önermek, bulduğun hataları bildirmek ve diğer kullanıcıların fikirlerini oylamak için hesabına giriş yap!"
                                    } else {
                                        "Sign in to propose new features, report bugs directly, and upvote ideas from other LingoHop learners!"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TactileButton(
                                    onClick = onSignInToUnlock,
                                    fillWidth = true,
                                    containerColor = lingoColors.coral,
                                    shadowColor = lingoColors.coralDark,
                                    modifier = Modifier.testTag("forum_guest_signin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RocketLaunch,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (isTr) "FORUMA GİRİŞ YAP" else "SIGN IN FOR FORUM")
                                }
                            }
                        }
                    }
                }
            } else {
                when (forumState) {
                    CloudUiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }

                    is CloudUiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = forumState.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = lingoColors.wrongText
                            )
                        }
                    }

                    is CloudUiState.Success -> {
                        val allPosts = forumState.data
                        val filtered = if (activeFilter.category == null) {
                            allPosts
                        } else {
                            allPosts.filter { it.categoryEnum == activeFilter.category }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (statusMessage != null || errorMessage != null) {
                                item(key = "forum_banner") {
                                    val isErr = errorMessage != null
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isErr) lingoColors.wrongBg else lingoColors.correctBg,
                                        border = BorderStroke(
                                            1.5.dp,
                                            if (isErr) lingoColors.wrongBorder else lingoColors.correctBorder
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onClearBanner() }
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

                            item(key = "forum_quick_prompt") {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = lingoColors.navyDeep,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = if (isTr) {
                                                    "Toplam ${allPosts.size} gönderi • ${allPosts.count { it.categoryEnum == ForumCategory.BUG }} hata bildirimi"
                                                } else {
                                                    "${allPosts.size} posts • ${allPosts.count { it.categoryEnum == ForumCategory.BUG }} bug reports"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFF3BF0FF)
                                            )
                                            Text(
                                                text = if (isTr) {
                                                    "Bir fikrin veya gördüğün bir hata varsa yaz!"
                                                } else {
                                                    "Have a feature idea or found a bug? Post it here!"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.85f)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        TactileButton(
                                            onClick = { showComposeDialog = true },
                                            containerColor = lingoColors.emerald,
                                            shadowColor = lingoColors.emeraldDark,
                                            modifier = Modifier.testTag("forum_quick_post_button")
                                        ) {
                                            Text(if (isTr) "YAZ" else "POST")
                                        }
                                    }
                                }
                            }

                            if (filtered.isEmpty()) {
                                item(key = "forum_empty") {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.5.dp, lingoColors.border),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isTr) {
                                                "Bu kategoride henüz gönderi yok. İlk öneri veya hata bildirimini sen paylaş!"
                                            } else {
                                                "No posts in this category yet. Be the first to post!"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(18.dp)
                                        )
                                    }
                                }
                            } else {
                                val distinctPosts = filtered
                                    .filterNot { it.id in hiddenPostIds }
                                    .distinctBy { it.id.ifBlank { "${it.userId}_${it.title}" } }
                                if (localModerationNotice != null) {
                                    item(key = "forum_moderation_notice") {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = lingoColors.correctBg,
                                            border = BorderStroke(1.2.dp, lingoColors.correctBorder),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = localModerationNotice.orEmpty(),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = lingoColors.correctText,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                                items(
                                    items = distinctPosts,
                                    key = { it.id.ifBlank { "${it.userId}_${it.title}" } }
                                ) { post ->
                                    ForumPostCard(
                                        post = post,
                                        currentUserId = currentUserId,
                                        isTr = isTr,
                                        onToggleUpvote = { onToggleUpvote(post.id) },
                                        onDelete = { onDeletePost(post.id) },
                                        onReport = { reportTargetPost = post },
                                        onHide = {
                                            hiddenPostIds = hiddenPostIds + post.id
                                            localModerationNotice = if (isTr) {
                                                "Gönderi ekranınızdan gizlendi."
                                            } else {
                                                "Post hidden from your feed."
                                            }
                                        },
                                        onOpenYoutube = { url -> openExternalUrlSafely(context, url) }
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

@Composable
private fun ForumPostCard(
    post: ForumPostDoc,
    currentUserId: String,
    isTr: Boolean,
    onToggleUpvote: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onHide: () -> Unit,
    onOpenYoutube: (String) -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val cat = post.categoryEnum
    val status = post.statusEnum
    val isMine = post.userId == currentUserId
    val upvoted = post.hasUserUpvoted(currentUserId)

    val catBg = when (cat) {
        ForumCategory.SUGGESTION -> lingoColors.amberGoldSoft
        ForumCategory.BUG -> lingoColors.wrongBg
        ForumCategory.GENERAL -> lingoColors.violetSoft
    }
    val catFg = when (cat) {
        ForumCategory.SUGGESTION -> lingoColors.amberGoldDark
        ForumCategory.BUG -> lingoColors.wrongText
        ForumCategory.GENERAL -> lingoColors.indigo
    }

    val statusBg = when (status) {
        ForumPostStatus.OPEN -> lingoColors.selectedBg
        ForumPostStatus.REVIEWING -> lingoColors.amberGoldSoft
        ForumPostStatus.PLANNED -> lingoColors.violetSoft
        ForumPostStatus.FIXED -> lingoColors.correctBg
    }
    val statusFg = when (status) {
        ForumPostStatus.OPEN -> lingoColors.royalBlue
        ForumPostStatus.REVIEWING -> lingoColors.amberGoldDark
        ForumPostStatus.PLANNED -> lingoColors.indigo
        ForumPostStatus.FIXED -> lingoColors.correctText
    }

    val dateStr = remember(post.createdAt) {
        post.createdAt?.toDate()?.let {
            SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(it)
        }.orEmpty()
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (upvoted) 1.8.dp else 1.4.dp,
            color = if (upvoted) lingoColors.emerald else lingoColors.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("forum_post_card_${post.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    UserAvatarBadge(
                        avatarPresetId = post.authorAvatarId,
                        size = 38.dp
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "@${post.authorNickname}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (post.authorYoutubeUrl.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFFF0000).copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onOpenYoutube(post.authorYoutubeUrl) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "YouTube",
                                            tint = Color(0xFFD90429),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "YouTube",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFD90429)
                                        )
                                    }
                                }
                            }
                        }
                        if (dateStr.isNotBlank()) {
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = catBg
                    ) {
                        Text(
                            text = "${cat.badgeEmoji} ${if (isTr) cat.titleTr else cat.titleEn}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = catFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (isMine) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("forum_delete_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = if (isTr) "Gönderiyi Sil" else "Delete post",
                                tint = lingoColors.wrongText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onHide,
                            modifier = Modifier.testTag("forum_hide_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = if (isTr) "Gönderiyi Gizle" else "Hide post",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onReport,
                            modifier = Modifier.testTag("forum_report_button_${post.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = if (isTr) "Şikayet Et" else "Report post",
                                tint = lingoColors.wrongText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = post.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (post.deviceInfo.isNotBlank()) {
                Text(
                    text = "📱 ${post.deviceInfo}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusBg
                ) {
                    Text(
                        text = if (isTr) status.labelTr else status.labelEn,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (upvoted) lingoColors.emerald else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleUpvote)
                        .testTag("forum_upvote_button_${post.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = if (isTr) "Destekle" else "Upvote",
                            tint = if (upvoted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${post.upvoteCount}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (upvoted) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ForumComposeDialog(
    isTr: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (category: ForumCategory, title: String, body: String, deviceInfo: String) -> Unit
) {
    val lingoColors = LocalLingoColors.current
    var category by remember { mutableStateOf(ForumCategory.SUGGESTION) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var deviceInfo by remember {
        mutableStateOf("Android ${Build.VERSION.RELEASE} • ${Build.MODEL}")
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isTr) "Forumda Paylaş" else "Share on Forum",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ForumCategory.entries.forEach { cat ->
                        val selected = category == cat
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) lingoColors.indigo else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { category = cat }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = when (cat) {
                                        ForumCategory.SUGGESTION -> Icons.Rounded.Lightbulb
                                        ForumCategory.BUG -> Icons.Rounded.BugReport
                                        ForumCategory.GENERAL -> Icons.Rounded.Forum
                                    },
                                    contentDescription = null,
                                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isTr) cat.titleTr else cat.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 90) title = it },
                    label = { Text(if (isTr) "Başlık (3-90 karakter)" else "Title (3-90 chars)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forum_compose_title_input")
                )

                OutlinedTextField(
                    value = body,
                    onValueChange = { if (it.length <= 600) body = it },
                    label = { Text(if (isTr) "Detaylı Açıklama" else "Description") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forum_compose_body_input")
                )

                if (category == ForumCategory.BUG) {
                    OutlinedTextField(
                        value = deviceInfo,
                        onValueChange = { if (it.length <= 80) deviceInfo = it },
                        label = { Text(if (isTr) "Cihaz / Ekran Bilgisi" else "Device / Screen Info") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = if (isTr) {
                        "Topluluk Kuralları: Hakaret, spam, nefret söylemi ve kişisel veri paylaşımı yasaktır."
                    } else {
                        "Community Guidelines: Harassment, spam, hate speech, and personal data are prohibited."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = lingoColors.wrongText
                    )
                }
            }
        },
        confirmButton = {
            TactileButton(
                onClick = {
                    val cleanT = title.trim()
                    val cleanB = body.trim()
                    when {
                        cleanT.length < 3 -> validationError = if (isTr) "Başlık en az 3 karakter olmalı." else "Title needs 3+ chars."
                        cleanB.length < 5 -> validationError = if (isTr) "Açıklama en az 5 karakter olmalı." else "Description needs 5+ chars."
                        else -> {
                            validationError = null
                            onSubmit(
                                category,
                                cleanT,
                                cleanB,
                                if (category == ForumCategory.BUG) deviceInfo.trim() else ""
                            )
                        }
                    }
                },
                containerColor = lingoColors.emerald,
                shadowColor = lingoColors.emeraldDark,
                modifier = Modifier.testTag("forum_compose_submit_button")
            ) {
                Text(if (isTr) "YAYINLA" else "PUBLISH")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isTr) "Vazgeç" else "Cancel")
            }
        }
    )
}

@Composable
private fun ForumReportDialog(
    isTr: Boolean,
    postTitle: String,
    onDismiss: () -> Unit,
    onConfirmReport: (reason: String) -> Unit
) {
    val lingoColors = LocalLingoColors.current
    val reasons = remember(isTr) {
        if (isTr) {
            listOf("Spam veya reklam", "Uygunsuz içerik", "Hakaret veya taciz", "Kişisel bilgi paylaşımı")
        } else {
            listOf("Spam or advertising", "Inappropriate content", "Harassment or abuse", "Personal information")
        }
    }
    var selectedReason by remember(reasons) { mutableStateOf(reasons.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isTr) "Gönderiyi Bildir" else "Report Post",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = postTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                reasons.forEach { reason ->
                    val selected = selectedReason == reason
                    Surface(
                        onClick = { selectedReason = reason },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) lingoColors.wrongBg else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.2.dp, if (selected) lingoColors.wrongBorder else lingoColors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) lingoColors.wrongText else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TactileButton(
                onClick = { onConfirmReport(selectedReason) },
                containerColor = lingoColors.coral,
                shadowColor = lingoColors.coralDark,
                modifier = Modifier.testTag("forum_report_confirm_button")
            ) {
                Text(if (isTr) "BİLDİR VE GİZLE" else "REPORT & HIDE")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isTr) "Vazgeç" else "Cancel")
            }
        }
    )
}

