package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.lingoProgressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lingohop_progress",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

data class HeartResolution(
    val hearts: Int,
    val missProgress: Int,
    val resetEpochDay: Long
)

object HeartSystemLogic {
    const val MAX_HEARTS = 5
    const val MISSES_PER_HEART = 2
    const val MILLIS_PER_DAY = 86_400_000L

    fun resolveForToday(
        storedHearts: Int,
        storedMissProgress: Int,
        storedResetEpochDay: Long,
        todayEpochDay: Long
    ): HeartResolution {
        if (storedResetEpochDay != todayEpochDay) {
            return HeartResolution(
                hearts = MAX_HEARTS,
                missProgress = 0,
                resetEpochDay = todayEpochDay
            )
        }
        return HeartResolution(
            hearts = storedHearts.coerceIn(0, MAX_HEARTS),
            missProgress = storedMissProgress.coerceIn(0, MISSES_PER_HEART - 1),
            resetEpochDay = todayEpochDay
        )
    }

    /**
     * Returns (nextHearts, nextMissProgress, lostAHeart).
     * 1st mistake -> missProgress becomes 1, hearts stay the same.
     * 2nd mistake -> missProgress resets to 0, 1 heart is deducted.
     */
    fun applyWrongAttempt(
        currentHearts: Int,
        currentMissProgress: Int
    ): Triple<Int, Int, Boolean> {
        if (currentHearts <= 0) return Triple(0, 0, false)
        val nextMiss = currentMissProgress.coerceIn(0, MISSES_PER_HEART - 1) + 1
        return if (nextMiss >= MISSES_PER_HEART) {
            val nextHearts = (currentHearts - 1).coerceAtLeast(0)
            Triple(nextHearts, 0, true)
        } else {
            Triple(currentHearts, nextMiss, false)
        }
    }
}

data class UserProgress(
    val totalXp: Int = 0,
    val goldCoins: Int = 0,
    val dailyStreak: Int = 1,
    val lastPracticeEpochDay: Long = 0L,
    val hearts: Int = MAX_HEARTS,
    val heartMissProgress: Int = 0,
    val heartsResetEpochDay: Long = 0L,
    val completedLessonIds: Set<String> = emptySet(),
    val lessonStars: Map<String, Int> = emptyMap(),
    val soundEnabled: Boolean = true,
    val selectedLanguageCode: String = "en",
    val appUiLanguage: String = "tr",
    val legalConsentAccepted: Boolean = false,
    val englishPlacementChosen: Boolean = false,
    val englishPlacementLevel: String = EnglishPlacementLevel.STARTER.code,
    val guestModeActive: Boolean = false,
    val guestDisplayName: String = "Misafir Öğrenci",
    val dailyXpToday: Int = 0,
    val dailyLessonsToday: Int = 0,
    val dailyGamesToday: Int = 0,
    val claimedQuestIdsToday: Set<String> = emptySet(),
    val claimedMilestoneIds: Set<String> = emptySet(),
    val activePlanTier: String = PlanTier.FREE.name,
    val privateLessonsUnlocked: Boolean = false,
    val streakFreezes: Int = 0,
    val xpBoostCharges: Int = 0,
    val clubBoostCharges: Int = 0,
    val bonusHintPacks: Int = 0,
    val unlockedMascotAccessories: Set<String> = emptySet(),
    val equippedMascotAccessory: String = "",
    val mascotFriendshipXp: Int = 0,
    val avatarPresetId: String = ProfileAvatarPreset.HOPPY_CLASSIC.id,
    val customAvatarPath: String = "",
    val bio: String = "",
    val youtubeUrl: String = "",
    val instagramHandle: String = "",
    val websiteUrl: String = "",
    val redeemedSecretCodes: Set<String> = emptySet()
) {
    val planTierEnum: PlanTier
        get() = PlanTier.fromRaw(activePlanTier)

    val hasPrivateLessonsAccess: Boolean
        get() = privateLessonsUnlocked || planTierEnum == PlanTier.PRO

    val effectiveMaxHearts: Int
        get() = when (planTierEnum) {
            PlanTier.FREE -> MAX_HEARTS
            PlanTier.PLUS -> PLUS_MAX_HEARTS
            PlanTier.PRO -> MAX_HEARTS
        }

    companion object {
        const val MAX_HEARTS = HeartSystemLogic.MAX_HEARTS
        const val PLUS_MAX_HEARTS = 10
        const val MISSES_PER_HEART = HeartSystemLogic.MISSES_PER_HEART
    }
}

sealed interface StoreCoinPurchaseResult {
    data class Success(val messageTr: String, val messageEn: String) : StoreCoinPurchaseResult
    data class Failure(val messageTr: String, val messageEn: String) : StoreCoinPurchaseResult
}

sealed interface SecretCodeRedeemResult {
    data class Success(val entry: SecretCodeEntry) : SecretCodeRedeemResult
    data class AlreadyRedeemed(val entry: SecretCodeEntry) : SecretCodeRedeemResult
    data object Invalid : SecretCodeRedeemResult
}

class ProgressRepository(private val context: Context) {

    private object Keys {
        val TOTAL_XP = intPreferencesKey("total_xp")
        val GOLD_COINS = intPreferencesKey("gold_coins")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_PRACTICE_EPOCH_DAY = longPreferencesKey("last_practice_epoch_day")
        val HEARTS = intPreferencesKey("hearts")
        val HEART_MISS_PROGRESS = intPreferencesKey("heart_miss_progress")
        val HEARTS_RESET_EPOCH_DAY = longPreferencesKey("hearts_reset_epoch_day")
        val COMPLETED_LESSON_IDS = stringSetPreferencesKey("completed_lesson_ids")
        val LESSON_STARS = stringSetPreferencesKey("lesson_stars")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val APP_UI_LANGUAGE = stringPreferencesKey("app_ui_language")
        val UI_LANG_EXPLICIT = booleanPreferencesKey("ui_lang_explicit")
        val LEGAL_CONSENT_ACCEPTED = booleanPreferencesKey("legal_consent_accepted")
        val ENGLISH_PLACEMENT_CHOSEN = booleanPreferencesKey("english_placement_chosen")
        val ENGLISH_PLACEMENT_LEVEL = stringPreferencesKey("english_placement_level")
        val LAST_SYNCED_UID = stringPreferencesKey("last_synced_uid")
        val GUEST_MODE_ACTIVE = booleanPreferencesKey("guest_mode_active")
        val GUEST_DISPLAY_NAME = stringPreferencesKey("guest_display_name")
        val DAILY_ACTIVITY_EPOCH_DAY = longPreferencesKey("daily_activity_epoch_day")
        val DAILY_XP_TODAY = intPreferencesKey("daily_xp_today")
        val DAILY_LESSONS_TODAY = intPreferencesKey("daily_lessons_today")
        val DAILY_GAMES_TODAY = intPreferencesKey("daily_games_today")
        val CLAIMED_QUEST_IDS_TODAY = stringSetPreferencesKey("claimed_quest_ids_today")
        val CLAIMED_MILESTONE_IDS = stringSetPreferencesKey("claimed_milestone_ids")
        val ACTIVE_PLAN_TIER = stringPreferencesKey("active_plan_tier")
        val PRIVATE_LESSONS_UNLOCKED = booleanPreferencesKey("private_lessons_unlocked")
        val STREAK_FREEZES = intPreferencesKey("streak_freezes")
        val XP_BOOST_CHARGES = intPreferencesKey("xp_boost_charges")
        val CLUB_BOOST_CHARGES = intPreferencesKey("club_boost_charges")
        val BONUS_HINT_PACKS = intPreferencesKey("bonus_hint_packs")
        val UNLOCKED_MASCOT_ACCESSORIES = stringSetPreferencesKey("unlocked_mascot_accessories")
        val EQUIPPED_MASCOT_ACCESSORY = stringPreferencesKey("equipped_mascot_accessory")
        val MASCOT_FRIENDSHIP_XP = intPreferencesKey("mascot_friendship_xp")
        val AVATAR_PRESET_ID = stringPreferencesKey("avatar_preset_id")
        val CUSTOM_AVATAR_PATH = stringPreferencesKey("custom_avatar_path")
        val BIO = stringPreferencesKey("profile_bio")
        val YOUTUBE_URL = stringPreferencesKey("youtube_url")
        val INSTAGRAM_HANDLE = stringPreferencesKey("instagram_handle")
        val WEBSITE_URL = stringPreferencesKey("website_url")
        val REDEEMED_SECRET_CODES = stringSetPreferencesKey("redeemed_secret_codes")
        val SCHEMA_VERSION = intPreferencesKey("schema_version")
    }

    private val safeDataFlow: Flow<Preferences> = context.lingoProgressDataStore.data
        .catch { err ->
            if (err is IOException) {
                emit(emptyPreferences())
            } else {
                throw err
            }
        }

    private fun <T> Preferences.safeGet(key: Preferences.Key<T>, fallback: T): T {
        return try {
            this[key] ?: fallback
        } catch (_: ClassCastException) {
            fallback
        }
    }

    suspend fun ensureSchemaMigrated() {
        runCatching {
            context.lingoProgressDataStore.edit { prefs ->
                val saved = prefs.safeGet(Keys.SCHEMA_VERSION, 0)
                if (saved < CURRENT_SCHEMA_VERSION) {
                    prefs.clear()
                    prefs[Keys.SCHEMA_VERSION] = CURRENT_SCHEMA_VERSION
                }
            }
        }
    }

    val progressFlow: Flow<UserProgress> = safeDataFlow.map { prefs ->
        val parsedStars = prefs.safeGet(Keys.LESSON_STARS, emptySet())
            .mapNotNull { entry ->
                val parts = entry.split(":")
                val stars = parts.getOrNull(1)?.toIntOrNull()
                if (parts.size == 2 && stars != null) parts[0] to stars.coerceIn(1, 3) else null
            }
            .toMap()

        val todayEpochDay = System.currentTimeMillis() / HeartSystemLogic.MILLIS_PER_DAY
        val savedActivityDay = prefs.safeGet(Keys.DAILY_ACTIVITY_EPOCH_DAY, 0L)
        val isSameDay = savedActivityDay == todayEpochDay

        val resolvedHearts = HeartSystemLogic.resolveForToday(
            storedHearts = prefs.safeGet(Keys.HEARTS, UserProgress.MAX_HEARTS),
            storedMissProgress = prefs.safeGet(Keys.HEART_MISS_PROGRESS, 0),
            storedResetEpochDay = prefs.safeGet(Keys.HEARTS_RESET_EPOCH_DAY, 0L),
            todayEpochDay = todayEpochDay
        )

        UserProgress(
            totalXp = prefs.safeGet(Keys.TOTAL_XP, 0),
            goldCoins = prefs.safeGet(Keys.GOLD_COINS, 0),
            dailyStreak = prefs.safeGet(Keys.DAILY_STREAK, 1),
            lastPracticeEpochDay = prefs.safeGet(Keys.LAST_PRACTICE_EPOCH_DAY, 0L),
            hearts = resolvedHearts.hearts,
            heartMissProgress = resolvedHearts.missProgress,
            heartsResetEpochDay = resolvedHearts.resetEpochDay,
            completedLessonIds = prefs.safeGet(Keys.COMPLETED_LESSON_IDS, emptySet()),
            lessonStars = parsedStars,
            soundEnabled = prefs.safeGet(Keys.SOUND_ENABLED, true),
            selectedLanguageCode = prefs.safeGet(Keys.SELECTED_LANGUAGE, "en"),
            appUiLanguage = if (prefs.safeGet(Keys.UI_LANG_EXPLICIT, false)) {
                prefs.safeGet(Keys.APP_UI_LANGUAGE, "tr")
            } else {
                "tr"
            },
            legalConsentAccepted = prefs.safeGet(Keys.LEGAL_CONSENT_ACCEPTED, false),
            englishPlacementChosen = prefs.safeGet(Keys.ENGLISH_PLACEMENT_CHOSEN, false),
            englishPlacementLevel = prefs.safeGet(Keys.ENGLISH_PLACEMENT_LEVEL, EnglishPlacementLevel.STARTER.code),
            guestModeActive = prefs.safeGet(Keys.GUEST_MODE_ACTIVE, false),
            guestDisplayName = prefs.safeGet(Keys.GUEST_DISPLAY_NAME, "").takeIf { it.isNotBlank() } ?: "Misafir Öğrenci",
            dailyXpToday = if (isSameDay) prefs.safeGet(Keys.DAILY_XP_TODAY, 0) else 0,
            dailyLessonsToday = if (isSameDay) prefs.safeGet(Keys.DAILY_LESSONS_TODAY, 0) else 0,
            dailyGamesToday = if (isSameDay) prefs.safeGet(Keys.DAILY_GAMES_TODAY, 0) else 0,
            claimedQuestIdsToday = if (isSameDay) prefs.safeGet(Keys.CLAIMED_QUEST_IDS_TODAY, emptySet()) else emptySet(),
            claimedMilestoneIds = prefs.safeGet(Keys.CLAIMED_MILESTONE_IDS, emptySet()),
            activePlanTier = prefs.safeGet(Keys.ACTIVE_PLAN_TIER, PlanTier.FREE.name),
            privateLessonsUnlocked = prefs.safeGet(Keys.PRIVATE_LESSONS_UNLOCKED, false),
            streakFreezes = prefs.safeGet(Keys.STREAK_FREEZES, 0),
            xpBoostCharges = prefs.safeGet(Keys.XP_BOOST_CHARGES, 0),
            clubBoostCharges = prefs.safeGet(Keys.CLUB_BOOST_CHARGES, 0),
            bonusHintPacks = prefs.safeGet(Keys.BONUS_HINT_PACKS, 0),
            unlockedMascotAccessories = prefs.safeGet(Keys.UNLOCKED_MASCOT_ACCESSORIES, emptySet()),
            equippedMascotAccessory = prefs.safeGet(Keys.EQUIPPED_MASCOT_ACCESSORY, ""),
            mascotFriendshipXp = prefs.safeGet(Keys.MASCOT_FRIENDSHIP_XP, 0),
            avatarPresetId = prefs.safeGet(Keys.AVATAR_PRESET_ID, ProfileAvatarPreset.HOPPY_CLASSIC.id),
            customAvatarPath = prefs.safeGet(Keys.CUSTOM_AVATAR_PATH, ""),
            bio = prefs.safeGet(Keys.BIO, ""),
            youtubeUrl = prefs.safeGet(Keys.YOUTUBE_URL, ""),
            instagramHandle = prefs.safeGet(Keys.INSTAGRAM_HANDLE, ""),
            websiteUrl = prefs.safeGet(Keys.WEBSITE_URL, ""),
            redeemedSecretCodes = prefs.safeGet(Keys.REDEEMED_SECRET_CODES, emptySet())
        )
    }

    val guestModeFlow: Flow<Boolean> = safeDataFlow.map { prefs ->
        prefs.safeGet(Keys.GUEST_MODE_ACTIVE, false)
    }

    suspend fun setGuestMode(active: Boolean, displayName: String? = null) {
        context.lingoProgressDataStore.edit { prefs ->
            prefs[Keys.GUEST_MODE_ACTIVE] = active
            if (!displayName.isNullOrBlank()) {
                prefs[Keys.GUEST_DISPLAY_NAME] = displayName.trim()
            }
        }
    }

    suspend fun syncFromCloudProfile(uid: String, profile: UserProfileDoc?) {
        val todayEpochDay = System.currentTimeMillis() / HeartSystemLogic.MILLIS_PER_DAY
        context.lingoProgressDataStore.edit { prefs ->
            val prevUid = prefs[Keys.LAST_SYNCED_UID]
            prefs[Keys.GUEST_MODE_ACTIVE] = false
            if (profile == null) {
                if (prevUid != null && prevUid != uid) {
                    prefs[Keys.TOTAL_XP] = 0
                    prefs[Keys.GOLD_COINS] = 0
                    prefs[Keys.DAILY_STREAK] = 1
                    prefs[Keys.LAST_PRACTICE_EPOCH_DAY] = 0L
                    prefs[Keys.HEARTS] = UserProgress.MAX_HEARTS
                    prefs[Keys.HEART_MISS_PROGRESS] = 0
                    prefs[Keys.HEARTS_RESET_EPOCH_DAY] = todayEpochDay
                    prefs[Keys.COMPLETED_LESSON_IDS] = emptySet()
                    prefs[Keys.LESSON_STARS] = emptySet()
                }
                prefs[Keys.LAST_SYNCED_UID] = uid
                return@edit
            }

            if (prevUid != uid) {
                val localPlacedIds = if (prevUid == null && (prefs[Keys.ENGLISH_PLACEMENT_CHOSEN] == true)) {
                    prefs[Keys.COMPLETED_LESSON_IDS] ?: emptySet()
                } else {
                    emptySet()
                }
                val mergedCompleted = profile.completedLessonIds.toSet() + localPlacedIds
                prefs[Keys.TOTAL_XP] = profile.totalXp.toInt().coerceAtLeast(0)
                prefs[Keys.GOLD_COINS] = profile.goldCoins.toInt().coerceAtLeast(0)
                prefs[Keys.DAILY_STREAK] = profile.dailyStreak.toInt().coerceAtLeast(1)
                prefs[Keys.HEARTS] = profile.energy.toInt().coerceIn(0, UserProgress.MAX_HEARTS)
                prefs[Keys.HEART_MISS_PROGRESS] = 0
                prefs[Keys.HEARTS_RESET_EPOCH_DAY] = todayEpochDay
                prefs[Keys.COMPLETED_LESSON_IDS] = mergedCompleted
                val starsMap = mergedCompleted.associateWith { 3 }
                prefs[Keys.LESSON_STARS] = starsMap.entries.map { "${it.key}:${it.value}" }.toSet()
                prefs[Keys.ACTIVE_PLAN_TIER] = profile.planTier
                prefs[Keys.PRIVATE_LESSONS_UNLOCKED] = profile.hasPrivateLessonsAccess
                if (profile.avatarPresetId.isNotBlank()) prefs[Keys.AVATAR_PRESET_ID] = profile.avatarPresetId
                if (profile.bio.isNotBlank()) prefs[Keys.BIO] = profile.bio
                if (profile.youtubeUrl.isNotBlank()) prefs[Keys.YOUTUBE_URL] = profile.youtubeUrl
                if (profile.instagramHandle.isNotBlank()) prefs[Keys.INSTAGRAM_HANDLE] = profile.instagramHandle
                if (profile.websiteUrl.isNotBlank()) prefs[Keys.WEBSITE_URL] = profile.websiteUrl
                prefs[Keys.LAST_SYNCED_UID] = uid
            } else {
                val localXp = prefs[Keys.TOTAL_XP] ?: 0
                val localCoins = prefs[Keys.GOLD_COINS] ?: 0
                val localCompleted = prefs[Keys.COMPLETED_LESSON_IDS] ?: emptySet()
                prefs[Keys.TOTAL_XP] = maxOf(localXp, profile.totalXp.toInt().coerceAtLeast(0))
                prefs[Keys.GOLD_COINS] = maxOf(localCoins, profile.goldCoins.toInt().coerceAtLeast(0))
                prefs[Keys.DAILY_STREAK] = maxOf(
                    prefs[Keys.DAILY_STREAK] ?: 1,
                    profile.dailyStreak.toInt().coerceAtLeast(1)
                )
                prefs[Keys.COMPLETED_LESSON_IDS] = localCompleted + profile.completedLessonIds
                prefs[Keys.ACTIVE_PLAN_TIER] = profile.planTier
                prefs[Keys.PRIVATE_LESSONS_UNLOCKED] =
                    (prefs[Keys.PRIVATE_LESSONS_UNLOCKED] ?: false) || profile.hasPrivateLessonsAccess
                if (profile.avatarPresetId.isNotBlank()) prefs[Keys.AVATAR_PRESET_ID] = profile.avatarPresetId
                if (profile.bio.isNotBlank()) prefs[Keys.BIO] = profile.bio
                if (profile.youtubeUrl.isNotBlank()) prefs[Keys.YOUTUBE_URL] = profile.youtubeUrl
                if (profile.instagramHandle.isNotBlank()) prefs[Keys.INSTAGRAM_HANDLE] = profile.instagramHandle
                if (profile.websiteUrl.isNotBlank()) prefs[Keys.WEBSITE_URL] = profile.websiteUrl
            }
        }
    }

    suspend fun saveProfilePersonality(
        avatarPresetId: String,
        customAvatarPath: String,
        bio: String,
        youtubeUrl: String,
        instagramHandle: String,
        websiteUrl: String
    ) {
        context.lingoProgressDataStore.edit { prefs ->
            prefs[Keys.AVATAR_PRESET_ID] = avatarPresetId.ifBlank { ProfileAvatarPreset.HOPPY_CLASSIC.id }.take(40)
            prefs[Keys.CUSTOM_AVATAR_PATH] = customAvatarPath
            prefs[Keys.BIO] = bio.trim().take(160)
            prefs[Keys.YOUTUBE_URL] = youtubeUrl.trim().take(160)
            prefs[Keys.INSTAGRAM_HANDLE] = instagramHandle.trim().take(80)
            prefs[Keys.WEBSITE_URL] = websiteUrl.trim().take(160)
        }
    }

    suspend fun spendCoins(amount: Int) {
        if (amount <= 0) return
        context.lingoProgressDataStore.edit { prefs ->
            val current = prefs[Keys.GOLD_COINS] ?: 0
            prefs[Keys.GOLD_COINS] = (current - amount).coerceAtLeast(0)
        }
    }

    suspend fun recordLessonCompletion(
        lessonId: String,
        earnedXp: Int,
        earnedCoins: Int,
        stars: Int,
        remainingHearts: Int,
        heartMissProgress: Int = 0
    ) {
        val todayEpochDay = System.currentTimeMillis() / HeartSystemLogic.MILLIS_PER_DAY
        context.lingoProgressDataStore.edit { prefs ->
            val prevXp = prefs[Keys.TOTAL_XP] ?: 0
            val prevCoins = prefs[Keys.GOLD_COINS] ?: 0
            val prevStreak = prefs[Keys.DAILY_STREAK] ?: 1
            val lastDay = prefs[Keys.LAST_PRACTICE_EPOCH_DAY] ?: 0L
            val prevCompleted = prefs[Keys.COMPLETED_LESSON_IDS] ?: emptySet()
            val prevStarsMap = parseStarsSet(prefs[Keys.LESSON_STARS] ?: emptySet()).toMutableMap()

            val prevFreezes = prefs[Keys.STREAK_FREEZES] ?: 0
            val usedFreeze = lastDay > 0L && (todayEpochDay - lastDay > 1L) && prevFreezes > 0
            val newStreak = when {
                lastDay == 0L -> prevStreak.coerceAtLeast(1)
                lastDay == todayEpochDay -> prevStreak.coerceAtLeast(1)
                todayEpochDay - lastDay == 1L -> prevStreak + 1
                usedFreeze -> prevStreak + 1
                else -> 1
            }
            if (usedFreeze) {
                prefs[Keys.STREAK_FREEZES] = (prevFreezes - 1).coerceAtLeast(0)
            }

            val bestStars = maxOf(prevStarsMap[lessonId] ?: 0, stars.coerceIn(1, 3))
            prevStarsMap[lessonId] = bestStars

            val savedActivityDay = prefs[Keys.DAILY_ACTIVITY_EPOCH_DAY] ?: 0L
            val prevDailyXp = if (savedActivityDay == todayEpochDay) (prefs[Keys.DAILY_XP_TODAY] ?: 0) else 0
            val prevDailyLessons = if (savedActivityDay == todayEpochDay) (prefs[Keys.DAILY_LESSONS_TODAY] ?: 0) else 0
            val prevDailyGames = if (savedActivityDay == todayEpochDay) (prefs[Keys.DAILY_GAMES_TODAY] ?: 0) else 0
            val prevClaimed = if (savedActivityDay == todayEpochDay) (prefs[Keys.CLAIMED_QUEST_IDS_TODAY] ?: emptySet()) else emptySet()

            prefs[Keys.TOTAL_XP] = prevXp + earnedXp
            prefs[Keys.GOLD_COINS] = prevCoins + earnedCoins
            prefs[Keys.DAILY_STREAK] = newStreak
            prefs[Keys.LAST_PRACTICE_EPOCH_DAY] = todayEpochDay
            prefs[Keys.HEARTS] = remainingHearts.coerceIn(0, UserProgress.MAX_HEARTS)
            prefs[Keys.HEART_MISS_PROGRESS] = heartMissProgress.coerceIn(0, UserProgress.MISSES_PER_HEART - 1)
            prefs[Keys.HEARTS_RESET_EPOCH_DAY] = todayEpochDay
            prefs[Keys.COMPLETED_LESSON_IDS] = prevCompleted + lessonId
            prefs[Keys.LESSON_STARS] = prevStarsMap.entries.map { "${it.key}:${it.value}" }.toSet()

            prefs[Keys.DAILY_ACTIVITY_EPOCH_DAY] = todayEpochDay
            prefs[Keys.DAILY_XP_TODAY] = prevDailyXp + earnedXp
            prefs[Keys.DAILY_LESSONS_TODAY] = prevDailyLessons + 1
            prefs[Keys.DAILY_GAMES_TODAY] = prevDailyGames
            prefs[Keys.CLAIMED_QUEST_IDS_TODAY] = prevClaimed
        }
    }

    suspend fun recordPracticeReward(
        earnedXp: Int,
        earnedCoins: Int,
        remainingHearts: Int? = null,
        heartMissProgress: Int? = null,
        countedAsGame: Boolean = false
    ) {
        val todayEpochDay = System.currentTimeMillis() / HeartSystemLogic.MILLIS_PER_DAY
        context.lingoProgressDataStore.edit { prefs ->
            val prevXp = prefs[Keys.TOTAL_XP] ?: 0
            val prevCoins = prefs[Keys.GOLD_COINS] ?: 0
            val prevStreak = prefs[Keys.DAILY_STREAK] ?: 1
            val lastDay = prefs[Keys.LAST_PRACTICE_EPOCH_DAY] ?: 0L

            val prevFreezes = prefs[Keys.STREAK_FREEZES] ?: 0
            val usedFreeze = lastDay > 0L && (todayEpochDay - lastDay > 1L) && prevFreezes > 0
            val newStreak = when {
                lastDay == 0L -> prevStreak.coerceAtLeast(1)
                lastDay == todayEpochDay -> prevStreak.coerceAtLeast(1)
                todayEpochDay - lastDay == 1L -> prevStreak + 1
                usedFreeze -> prevStreak + 1
                else -> 1
            }
            if (usedFreeze) {
                prefs[Keys.STREAK_FREEZES] = (prevFreezes - 1).coerceAtLeast(0)
            }

            val savedActivityDay = prefs[Keys.DAILY_ACTIVITY_EPOCH_DAY] ?: 0L
            val prevDailyXp = if (savedActivityDay == todayEpochDay) (prefs[Keys.DAILY_XP_TODAY] ?: 0) else 0
            val prevDailyLessons = if (savedActivityDay == todayEpochDay) (prefs[Keys.DAILY_LESSONS_TODAY] ?: 0) else 0
            val prevDailyGames = if (savedActivityDay == todayEpochDay) (prefs[Keys.DAILY_GAMES_TODAY] ?: 0) else 0
            val prevClaimed = if (savedActivityDay == todayEpochDay) (prefs[Keys.CLAIMED_QUEST_IDS_TODAY] ?: emptySet()) else emptySet()

            prefs[Keys.TOTAL_XP] = prevXp + earnedXp
            prefs[Keys.GOLD_COINS] = prevCoins + earnedCoins
            prefs[Keys.DAILY_STREAK] = newStreak
            prefs[Keys.LAST_PRACTICE_EPOCH_DAY] = todayEpochDay
            if (remainingHearts != null) {
                prefs[Keys.HEARTS] = remainingHearts.coerceIn(0, UserProgress.MAX_HEARTS)
                prefs[Keys.HEARTS_RESET_EPOCH_DAY] = todayEpochDay
            }
            if (heartMissProgress != null) {
                prefs[Keys.HEART_MISS_PROGRESS] = heartMissProgress.coerceIn(0, UserProgress.MISSES_PER_HEART - 1)
            }

            prefs[Keys.DAILY_ACTIVITY_EPOCH_DAY] = todayEpochDay
            prefs[Keys.DAILY_XP_TODAY] = prevDailyXp + earnedXp
            prefs[Keys.DAILY_LESSONS_TODAY] = prevDailyLessons
            prefs[Keys.DAILY_GAMES_TODAY] = prevDailyGames + (if (countedAsGame) 1 else 0)
            prefs[Keys.CLAIMED_QUEST_IDS_TODAY] = prevClaimed
        }
    }

    suspend fun claimDailyQuestReward(
        questId: String,
        bonusXp: Int,
        bonusCoins: Int
    ): Boolean {
        val todayEpochDay = System.currentTimeMillis() / HeartSystemLogic.MILLIS_PER_DAY
        var claimedNow = false
        context.lingoProgressDataStore.edit { prefs ->
            val savedActivityDay = prefs[Keys.DAILY_ACTIVITY_EPOCH_DAY] ?: 0L
            val prevClaimed = if (savedActivityDay == todayEpochDay) {
                prefs[Keys.CLAIMED_QUEST_IDS_TODAY] ?: emptySet()
            } else {
                emptySet()
            }
            if (questId in prevClaimed) return@edit
            claimedNow = true

            val prevXp = prefs[Keys.TOTAL_XP] ?: 0
            val prevCoins = prefs[Keys.GOLD_COINS] ?: 0
            val prevDailyXp = if (savedActivityDay == todayEpochDay) (prefs[Keys.DAILY_XP_TODAY] ?: 0) else 0
            val prevDailyLessons = if (savedActivityDay == todayEpochDay) (prefs[Keys.DAILY_LESSONS_TODAY] ?: 0) else 0
            val prevDailyGames = if (savedActivityDay == todayEpochDay) (prefs[Keys.DAILY_GAMES_TODAY] ?: 0) else 0

            prefs[Keys.TOTAL_XP] = prevXp + bonusXp
            prefs[Keys.GOLD_COINS] = prevCoins + bonusCoins
            prefs[Keys.DAILY_ACTIVITY_EPOCH_DAY] = todayEpochDay
            prefs[Keys.DAILY_XP_TODAY] = prevDailyXp + bonusXp
            prefs[Keys.DAILY_LESSONS_TODAY] = prevDailyLessons
            prefs[Keys.DAILY_GAMES_TODAY] = prevDailyGames
            prefs[Keys.CLAIMED_QUEST_IDS_TODAY] = prevClaimed + questId
        }
        return claimedNow
    }

    suspend fun claimMilestoneReward(
        milestoneId: String,
        bonusXp: Int,
        bonusCoins: Int
    ): Boolean {
        var claimedNow = false
        context.lingoProgressDataStore.edit { prefs ->
            val prevClaimed = prefs[Keys.CLAIMED_MILESTONE_IDS] ?: emptySet()
            if (milestoneId in prevClaimed) return@edit
            claimedNow = true
            prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 0) + bonusXp
            prefs[Keys.GOLD_COINS] = (prefs[Keys.GOLD_COINS] ?: 0) + bonusCoins
            prefs[Keys.CLAIMED_MILESTONE_IDS] = prevClaimed + milestoneId
        }
        return claimedNow
    }

    suspend fun buyStoreCoinItem(item: StoreCoinItemId): StoreCoinPurchaseResult {
        var outcome: StoreCoinPurchaseResult = StoreCoinPurchaseResult.Failure(
            messageTr = "Satın alma tamamlanamadı.",
            messageEn = "Purchase could not be completed."
        )
        val todayEpochDay = System.currentTimeMillis() / HeartSystemLogic.MILLIS_PER_DAY
        context.lingoProgressDataStore.edit { prefs ->
            val currentCoins = prefs[Keys.GOLD_COINS] ?: 0
            val accessoryKey = item.accessoryKey
            if (accessoryKey != null) {
                val unlocked = prefs[Keys.UNLOCKED_MASCOT_ACCESSORIES] ?: emptySet()
                if (accessoryKey in unlocked) {
                    prefs[Keys.EQUIPPED_MASCOT_ACCESSORY] = accessoryKey
                    outcome = StoreCoinPurchaseResult.Success(
                        messageTr = "${item.titleTr} zaten açıktı, Hoppy'ye giydirildi!",
                        messageEn = "${item.titleEn} was already unlocked and is now equipped!"
                    )
                    return@edit
                }
            }

            if (item == StoreCoinItemId.REFILL_HEARTS) {
                val curHearts = prefs[Keys.HEARTS] ?: UserProgress.MAX_HEARTS
                val curMiss = prefs[Keys.HEART_MISS_PROGRESS] ?: 0
                if (curHearts >= UserProgress.MAX_HEARTS && curMiss == 0) {
                    outcome = StoreCoinPurchaseResult.Failure(
                        messageTr = "Kalplerin zaten 5/5 tam dolu!",
                        messageEn = "Your hearts are already full (5/5)!"
                    )
                    return@edit
                }
            }

            if (currentCoins < item.coinCost) {
                val needed = item.coinCost - currentCoins
                outcome = StoreCoinPurchaseResult.Failure(
                    messageTr = "Yetersiz Altın! Bu avantaj için $needed Altın daha gerekiyor. Dersler, Görevler veya Oyun Salonundan Altın kazanabilirsin.",
                    messageEn = "Not enough Gold Coins! Need $needed more coins from lessons, quests, or arcade games."
                )
                return@edit
            }

            prefs[Keys.GOLD_COINS] = currentCoins - item.coinCost
            when (item) {
                StoreCoinItemId.REFILL_HEARTS -> {
                    prefs[Keys.HEARTS] = UserProgress.MAX_HEARTS
                    prefs[Keys.HEART_MISS_PROGRESS] = 0
                    prefs[Keys.HEARTS_RESET_EPOCH_DAY] = todayEpochDay
                    outcome = StoreCoinPurchaseResult.Success(
                        messageTr = "Kalplerin anında 5/5 yenilendi!",
                        messageEn = "Hearts refilled to 5/5!"
                    )
                }
                StoreCoinItemId.STREAK_FREEZE -> {
                    val nextCount = (prefs[Keys.STREAK_FREEZES] ?: 0) + 1
                    prefs[Keys.STREAK_FREEZES] = nextCount
                    outcome = StoreCoinPurchaseResult.Success(
                        messageTr = "Seri Koruma Kalkanı alındı! Toplam kalkan: $nextCount",
                        messageEn = "Streak Freeze added! Total shields: $nextCount"
                    )
                }
                StoreCoinItemId.XP_BOOST_PACK -> {
                    val nextBoost = (prefs[Keys.XP_BOOST_CHARGES] ?: 0) + 3
                    prefs[Keys.XP_BOOST_CHARGES] = nextBoost
                    outcome = StoreCoinPurchaseResult.Success(
                        messageTr = "2x XP İksiri aktif! Kalan 2x XP hakkı: $nextBoost",
                        messageEn = "2x XP Potion active! Charges: $nextBoost"
                    )
                }
                StoreCoinItemId.BONUS_HINT_PACK -> {
                    val nextHints = (prefs[Keys.BONUS_HINT_PACKS] ?: 0) + 5
                    prefs[Keys.BONUS_HINT_PACKS] = nextHints
                    outcome = StoreCoinPurchaseResult.Success(
                        messageTr = "+5 Süper İpucu eklendi! Toplam stok: $nextHints",
                        messageEn = "+5 Super Hints added! Stock: $nextHints"
                    )
                }
                StoreCoinItemId.CLUB_BOOST_PACK -> {
                    val nextClub = (prefs[Keys.CLUB_BOOST_CHARGES] ?: 0) + 3
                    prefs[Keys.CLUB_BOOST_CHARGES] = nextClub
                    outcome = StoreCoinPurchaseResult.Success(
                        messageTr = "2x Kulüp Puan Ateşi aktif! Kalan oyun hakkı: $nextClub",
                        messageEn = "2x Club Boost active! Games remaining: $nextClub"
                    )
                }
                StoreCoinItemId.MASCOT_CROWN,
                StoreCoinItemId.MASCOT_SUNGLASSES,
                StoreCoinItemId.MASCOT_BOWTIE -> {
                    val key = item.accessoryKey.orEmpty()
                    if (key.isNotEmpty()) {
                        prefs[Keys.UNLOCKED_MASCOT_ACCESSORIES] =
                            (prefs[Keys.UNLOCKED_MASCOT_ACCESSORIES] ?: emptySet()) + key
                        prefs[Keys.EQUIPPED_MASCOT_ACCESSORY] = key
                    }
                    outcome = StoreCoinPurchaseResult.Success(
                        messageTr = "${item.titleTr} açıldı ve Maskot Hoppy'ye giydirildi!",
                        messageEn = "${item.titleEn} unlocked and equipped on Hoppy!"
                    )
                }
            }
        }
        return outcome
    }

    suspend fun redeemSecretCode(rawInput: String): SecretCodeRedeemResult {
        val entry = SecretCodeEntry.findByRawInput(rawInput) ?: return SecretCodeRedeemResult.Invalid
        val todayEpochDay = System.currentTimeMillis() / HeartSystemLogic.MILLIS_PER_DAY
        var result: SecretCodeRedeemResult = SecretCodeRedeemResult.Success(entry)

        context.lingoProgressDataStore.edit { prefs ->
            val redeemed = prefs[Keys.REDEEMED_SECRET_CODES] ?: emptySet()
            if (entry.normalizedCode in redeemed) {
                result = SecretCodeRedeemResult.AlreadyRedeemed(entry)
                return@edit
            }

            if (entry.coinsReward > 0) {
                prefs[Keys.GOLD_COINS] = (prefs[Keys.GOLD_COINS] ?: 0) + entry.coinsReward
            }
            if (entry.xpReward > 0) {
                prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 0) + entry.xpReward
                val savedDay = prefs[Keys.DAILY_ACTIVITY_EPOCH_DAY] ?: 0L
                val prevDailyXp = if (savedDay == todayEpochDay) (prefs[Keys.DAILY_XP_TODAY] ?: 0) else 0
                prefs[Keys.DAILY_ACTIVITY_EPOCH_DAY] = todayEpochDay
                prefs[Keys.DAILY_XP_TODAY] = prevDailyXp + entry.xpReward
            }
            if (entry.refillHearts) {
                prefs[Keys.HEARTS] = UserProgress.MAX_HEARTS
                prefs[Keys.HEART_MISS_PROGRESS] = 0
                prefs[Keys.HEARTS_RESET_EPOCH_DAY] = todayEpochDay
            }
            if (entry.streakFreezesReward > 0) {
                prefs[Keys.STREAK_FREEZES] = (prefs[Keys.STREAK_FREEZES] ?: 0) + entry.streakFreezesReward
            }
            if (entry.xpBoostChargesReward > 0) {
                prefs[Keys.XP_BOOST_CHARGES] = (prefs[Keys.XP_BOOST_CHARGES] ?: 0) + entry.xpBoostChargesReward
            }
            if (entry.clubBoostChargesReward > 0) {
                prefs[Keys.CLUB_BOOST_CHARGES] = (prefs[Keys.CLUB_BOOST_CHARGES] ?: 0) + entry.clubBoostChargesReward
            }
            if (entry.bonusHintPacksReward > 0) {
                prefs[Keys.BONUS_HINT_PACKS] = (prefs[Keys.BONUS_HINT_PACKS] ?: 0) + entry.bonusHintPacksReward
            }
            entry.unlockAccessoryKey?.let { key ->
                prefs[Keys.UNLOCKED_MASCOT_ACCESSORIES] =
                    (prefs[Keys.UNLOCKED_MASCOT_ACCESSORIES] ?: emptySet()) + key
                prefs[Keys.EQUIPPED_MASCOT_ACCESSORY] = key
            }
            if (entry.unlockAllGamepasses && BuildConfig.DEBUG) {
                prefs[Keys.ACTIVE_PLAN_TIER] = PlanTier.PRO.name
                prefs[Keys.PRIVATE_LESSONS_UNLOCKED] = true
            }

            prefs[Keys.REDEEMED_SECRET_CODES] = redeemed + entry.normalizedCode
        }
        return result
    }

    suspend fun equipMascotAccessory(accessoryKey: String) {
        context.lingoProgressDataStore.edit { prefs ->
            val unlocked = prefs[Keys.UNLOCKED_MASCOT_ACCESSORIES] ?: emptySet()
            if (accessoryKey.isEmpty() || accessoryKey in unlocked) {
                prefs[Keys.EQUIPPED_MASCOT_ACCESSORY] = accessoryKey
            }
        }
    }

    suspend fun addMascotFriendshipXp(amount: Int) {
        if (amount <= 0) return
        context.lingoProgressDataStore.edit { prefs ->
            prefs[Keys.MASCOT_FRIENDSHIP_XP] = (prefs[Keys.MASCOT_FRIENDSHIP_XP] ?: 0) + amount
        }
    }

    suspend fun consumeXpBoostIfActive(): Boolean {
        var used = false
        context.lingoProgressDataStore.edit { prefs ->
            val cur = prefs[Keys.XP_BOOST_CHARGES] ?: 0
            if (cur > 0) {
                prefs[Keys.XP_BOOST_CHARGES] = cur - 1
                used = true
            }
        }
        return used
    }

    suspend fun consumeClubBoostIfActive(): Boolean {
        var used = false
        context.lingoProgressDataStore.edit { prefs ->
            val cur = prefs[Keys.CLUB_BOOST_CHARGES] ?: 0
            if (cur > 0) {
                prefs[Keys.CLUB_BOOST_CHARGES] = cur - 1
                used = true
            }
        }
        return used
    }

    suspend fun consumeBonusHintIfAvailable(): Boolean {
        var used = false
        context.lingoProgressDataStore.edit { prefs ->
            val cur = prefs[Keys.BONUS_HINT_PACKS] ?: 0
            if (cur > 0) {
                prefs[Keys.BONUS_HINT_PACKS] = cur - 1
                used = true
            }
        }
        return used
    }

    suspend fun applySubscriptionEntitlementLocally(sku: StoreSubscriptionSku) {
        context.lingoProgressDataStore.edit { prefs ->
            sku.targetPlanTier?.let { tier ->
                prefs[Keys.ACTIVE_PLAN_TIER] = tier.name
            }
            if (sku.unlocksPrivateLessons) {
                prefs[Keys.PRIVATE_LESSONS_UNLOCKED] = true
            }
            if (sku.welcomeCoinsBonus > 0) {
                prefs[Keys.GOLD_COINS] = (prefs[Keys.GOLD_COINS] ?: 0) + sku.welcomeCoinsBonus
            }
            if (sku.targetPlanTier == PlanTier.PRO) {
                prefs[Keys.HEARTS] = UserProgress.MAX_HEARTS
                prefs[Keys.HEART_MISS_PROGRESS] = 0
            }
        }
    }

    suspend fun clearSubscriptionEntitlementsLocally() {
        context.lingoProgressDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PLAN_TIER] = PlanTier.FREE.name
            prefs[Keys.PRIVATE_LESSONS_UNLOCKED] = false
        }
    }

    suspend fun updateHearts(hearts: Int, missProgress: Int) {
        val todayEpochDay = System.currentTimeMillis() / HeartSystemLogic.MILLIS_PER_DAY
        context.lingoProgressDataStore.edit { prefs ->
            prefs[Keys.HEARTS] = hearts.coerceIn(0, UserProgress.MAX_HEARTS)
            prefs[Keys.HEART_MISS_PROGRESS] = missProgress.coerceIn(0, UserProgress.MISSES_PER_HEART - 1)
            prefs[Keys.HEARTS_RESET_EPOCH_DAY] = todayEpochDay
        }
    }

    suspend fun refillHearts() {
        updateHearts(hearts = UserProgress.MAX_HEARTS, missProgress = 0)
    }

    suspend fun toggleSound(enabled: Boolean) {
        context.lingoProgressDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setSelectedCourseLanguage(languageCode: String) {
        context.lingoProgressDataStore.edit { prefs ->
            prefs[Keys.SELECTED_LANGUAGE] = languageCode
        }
    }

    val legalConsentFlow: Flow<Boolean> = safeDataFlow.map { prefs ->
        prefs.safeGet(Keys.LEGAL_CONSENT_ACCEPTED, false)
    }

    suspend fun acceptLegalConsent() {
        context.lingoProgressDataStore.edit { prefs ->
            prefs[Keys.LEGAL_CONSENT_ACCEPTED] = true
        }
    }

    val placementChosenFlow: Flow<Boolean> = safeDataFlow.map { prefs ->
        prefs.safeGet(Keys.ENGLISH_PLACEMENT_CHOSEN, false)
    }

    suspend fun saveEnglishPlacement(
        level: EnglishPlacementLevel,
        preCompletedLessonIds: Set<String>
    ) {
        context.lingoProgressDataStore.edit { prefs ->
            prefs[Keys.ENGLISH_PLACEMENT_CHOSEN] = true
            prefs[Keys.ENGLISH_PLACEMENT_LEVEL] = level.code
            if (preCompletedLessonIds.isNotEmpty()) {
                val prevCompleted = prefs[Keys.COMPLETED_LESSON_IDS] ?: emptySet()
                val merged = prevCompleted + preCompletedLessonIds
                prefs[Keys.COMPLETED_LESSON_IDS] = merged
                val prevStars = parseStarsSet(prefs[Keys.LESSON_STARS] ?: emptySet()).toMutableMap()
                preCompletedLessonIds.forEach { lessonId ->
                    if (lessonId !in prevStars) prevStars[lessonId] = 3
                }
                prefs[Keys.LESSON_STARS] = prevStars.entries.map { "${it.key}:${it.value}" }.toSet()
            }
            prefs[Keys.SELECTED_LANGUAGE] = "en"
        }
    }

    suspend fun setAppUiLanguage(languageCode: String) {
        context.lingoProgressDataStore.edit { prefs ->
            prefs[Keys.APP_UI_LANGUAGE] = languageCode
            prefs[Keys.UI_LANG_EXPLICIT] = true
        }
    }

    private fun parseStarsSet(raw: Set<String>): Map<String, Int> {
        return raw.mapNotNull { entry ->
            val parts = entry.split(":")
            val stars = parts.getOrNull(1)?.toIntOrNull()
            if (parts.size == 2 && stars != null) parts[0] to stars else null
        }.toMap()
    }

    suspend fun clearAllLocalData() {
        runCatching {
            context.lingoProgressDataStore.edit { prefs ->
                prefs.clear()
                prefs[Keys.SCHEMA_VERSION] = CURRENT_SCHEMA_VERSION
            }
        }
    }

    companion object {
        const val CURRENT_SCHEMA_VERSION = 3
    }
}
