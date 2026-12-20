package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PlanTier {
    FREE,
    PLUS,
    PRO;

    companion object {
        fun fromRaw(raw: String?): PlanTier {
            return entries.firstOrNull { it.name == raw } ?: FREE
        }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val firstName: String = "",
    val surname: String = "",
    val nickname: String = "",
    val phoneNumber: String = "",
    val passcodeHash: String = "",
    val planTier: String = PlanTier.FREE.name,
    val privateLessonsActive: Boolean = false,
    val totalXp: Long = 0L,
    val goldCoins: Long = 0L,
    val dailyStreak: Long = 1L,
    val energy: Long = 5L,
    val completedLessonIds: List<String> = emptyList(),
    val teamId: String = "",
    val onboardingDone: Boolean = false,
    val tutorialDone: Boolean = false,
    val subscriptionPriceTry: Long = 0L,
    val subscriptionRenewalEpochMs: Long = 0L,
    val playPurchaseToken: String = "",
    val playOrderId: String = "",
    val bio: String = "",
    val avatarPresetId: String = ProfileAvatarPreset.HOPPY_CLASSIC.id,
    val youtubeUrl: String = "",
    val instagramHandle: String = "",
    val websiteUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val effectivePlanTier: PlanTier
        get() = PlanTier.fromRaw(planTier)

    val hasPrivateLessonsAccess: Boolean
        get() = privateLessonsActive || effectivePlanTier == PlanTier.PRO
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nickname: String = "",
    val planTier: String = PlanTier.FREE.name,
    val totalXp: Long = 0L,
    val dailyStreak: Long = 1L,
    val teamId: String = "",
    val avatarPresetId: String = ProfileAvatarPreset.HOPPY_CLASSIC.id,
    val youtubeUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyTeamDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val inviteCode: String = "",
    val ownerId: String = "",
    val planTier: String = PlanTier.FREE.name,
    val memberCount: Long = 1L,
    val totalTeamXp: Long = 0L,
    val clubGamesPlayed: Long = 0L,
    val publicVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val tier: PlanTier
        get() = PlanTier.fromRaw(planTier)

    val isProTeam: Boolean
        get() = tier == PlanTier.PRO

    val isPlusOrBetter: Boolean
        get() = tier == PlanTier.PLUS || tier == PlanTier.PRO

    val isFullForTier: Boolean
        get() = when (tier) {
            PlanTier.FREE -> memberCount >= FREE_MEMBER_LIMIT
            PlanTier.PLUS -> memberCount >= PLUS_MEMBER_LIMIT
            PlanTier.PRO -> false
        }

    val isFullForFree: Boolean
        get() = isFullForTier

    companion object {
        const val FREE_MEMBER_LIMIT = 3L
        const val PLUS_MEMBER_LIMIT = 10L
    }
}

@Keep
@IgnoreExtraProperties
data class TeamMemberDoc(
    @DocumentId val id: String = "",
    val teamId: String = "",
    val userId: String = "",
    val nickname: String = "",
    val planTier: String = PlanTier.FREE.name,
    val totalXp: Long = 0L,
    val clubPointsContributed: Long = 0L,
    val role: String = "MEMBER",
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class ProfileAvatarPreset(
    val id: String,
    val emoji: String,
    val labelTr: String,
    val labelEn: String,
    val bgHex: Long,
    val ringHex: Long
) {
    HOPPY_CLASSIC("hoppy_classic", "\uD83D\uDC26", "Klasik Hoppy", "Classic Hoppy", 0xFF15C8FF, 0xFF0B8AC2),
    HOPPY_CROWN("hoppy_crown", "\uD83D\uDC51", "Kral Hoppy", "Royal Hoppy", 0xFFFFB800, 0xFFE68A00),
    HOPPY_COOL("hoppy_cool", "\uD83D\uDE0E", "Havalı Mod", "Cool Vibe", 0xFF1D2B4A, 0xFF3BF0FF),
    HOPPY_GENIUS("hoppy_genius", "\uD83E\uDD89", "Bilge Baykuş", "Wise Owl", 0xFF635BFF, 0xFF9F96FF),
    HOPPY_FIRE("hoppy_fire", "\uD83D\uDD25", "Seri Ateşi", "Streak Fire", 0xFFFF5A5F, 0xFFFF9F1C),
    HOPPY_CREATOR("hoppy_creator", "\uD83C\uDFAC", "Yayıncı", "Creator", 0xFFE52D27, 0xFFFF6B6B),
    HOPPY_SAKURA("hoppy_sakura", "\uD83C\uDF38", "Bahar Esintisi", "Sakura Bloom", 0xFFEC4899, 0xFFF9A8D4),
    HOPPY_EMERALD("hoppy_emerald", "\uD83D\uDC8E", "Zümrüt Usta", "Emerald Pro", 0xFF10B981, 0xFF6EE7B7);

    companion object {
        fun fromId(raw: String?): ProfileAvatarPreset {
            return entries.firstOrNull { it.id == raw } ?: HOPPY_CLASSIC
        }
    }
}

object SocialLinkHelper {
    fun normalizeYoutubeUrl(raw: String): String {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return ""
        return when {
            cleaned.startsWith("https://", ignoreCase = true) -> cleaned
            cleaned.startsWith("http://", ignoreCase = true) -> "https://" + cleaned.removePrefix("http://").removePrefix("HTTP://")
            cleaned.startsWith("@") -> "https://www.youtube.com/$cleaned"
            cleaned.contains("youtube.com", ignoreCase = true) || cleaned.contains("youtu.be", ignoreCase = true) ->
                "https://$cleaned"
            else -> "https://www.youtube.com/@${cleaned.removePrefix("@")}"
        }.take(160)
    }

    fun normalizeInstagramUrl(raw: String): String {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return ""
        return when {
            cleaned.startsWith("https://", ignoreCase = true) -> cleaned
            cleaned.startsWith("http://", ignoreCase = true) -> "https://" + cleaned.removePrefix("http://").removePrefix("HTTP://")
            cleaned.contains("instagram.com", ignoreCase = true) -> "https://$cleaned"
            else -> "https://www.instagram.com/${cleaned.removePrefix("@")}"
        }.take(120)
    }

    fun normalizeWebsiteUrl(raw: String): String {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return ""
        return when {
            cleaned.startsWith("https://", ignoreCase = true) -> cleaned
            cleaned.startsWith("http://", ignoreCase = true) -> "https://" + cleaned.removePrefix("http://").removePrefix("HTTP://")
            else -> "https://$cleaned"
        }.take(160)
    }
}

enum class ForumCategory(val titleTr: String, val titleEn: String, val badgeEmoji: String) {
    SUGGESTION("Öneri", "Suggestion", "\uD83D\uDCA1"),
    BUG("Hata Bildirimi", "Bug Report", "\uD83D\uDC1E"),
    GENERAL("Genel", "General", "\uD83D\uDCAC");

    companion object {
        fun fromRaw(raw: String?): ForumCategory {
            return entries.firstOrNull { it.name == raw } ?: SUGGESTION
        }
    }
}

enum class ForumPostStatus(val labelTr: String, val labelEn: String) {
    OPEN("Açık", "Open"),
    REVIEWING("İnceleniyor", "Reviewing"),
    PLANNED("Planlandı", "Planned"),
    FIXED("Çözüldü", "Fixed");

    companion object {
        fun fromRaw(raw: String?): ForumPostStatus {
            return entries.firstOrNull { it.name == raw } ?: OPEN
        }
    }
}

@Keep
@IgnoreExtraProperties
data class ForumPostDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorNickname: String = "",
    val authorAvatarId: String = ProfileAvatarPreset.HOPPY_CLASSIC.id,
    val authorYoutubeUrl: String = "",
    val category: String = ForumCategory.SUGGESTION.name,
    val title: String = "",
    val body: String = "",
    val deviceInfo: String = "",
    val status: String = ForumPostStatus.OPEN.name,
    val upvoteCount: Long = 0L,
    val upvotedBy: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: ForumCategory
        get() = ForumCategory.fromRaw(category)

    val statusEnum: ForumPostStatus
        get() = ForumPostStatus.fromRaw(status)

    fun hasUserUpvoted(uid: String): Boolean {
        return uid.isNotBlank() && uid in upvotedBy
    }
}

