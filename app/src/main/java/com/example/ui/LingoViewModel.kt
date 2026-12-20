package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.GeminiChatMessage
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.auth
import kotlinx.coroutines.tasks.await
import com.example.ai.GeminiHelpAssistant
import com.example.ai.GeminiHelpState
import com.example.ai.HoppyVoicePersona
import com.example.ai.MascotMode
import com.example.ai.MascotTutorAssistant
import com.example.ai.PrivateTutorTrack
import com.example.audio.SoundEffectsEngine
import com.example.audio.SpeechController
import com.example.data.AppStringsProvider
import com.example.data.AppUiLanguage
import com.example.data.AppUiStrings
import com.example.data.CloudSocialRepository
import com.example.data.CourseData
import com.example.data.CourseRegistry
import com.example.data.CourseUiStrings
import com.example.data.EnglishPlacementLevel
import com.example.data.Exercise
import com.example.data.FillInBlankExercise
import com.example.data.FlashcardItem
import com.example.data.ForumCategory
import com.example.data.ForumPostDoc
import com.example.data.HeartSystemLogic
import com.example.data.LeaderboardEntryDoc
import com.example.data.LessonData
import com.example.data.LessonIcon
import com.example.data.ListeningExercise
import com.example.data.ListeningMode
import com.example.data.MultipleChoiceExercise
import com.example.data.PlanTier
import com.example.data.ProfileAvatarPreset
import com.example.data.ProgressRepository
import com.example.data.SecretCodeRedeemResult
import com.example.data.StoreCoinItemId
import com.example.data.StoreCoinPurchaseResult
import com.example.data.StoreSubscriptionSku
import com.example.data.StudyTeamDoc
import com.example.data.TapMatchExercise
import com.example.data.TapMatchPair
import com.example.data.TeamMemberDoc
import com.example.data.UnitData
import com.example.data.UserProfileDoc
import com.example.data.UserProgress
import com.example.data.WordBankExercise
import com.example.data.WorldCoursesData
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer
import java.util.Locale
import kotlin.math.roundToInt

enum class LessonNodeStatus {
    LOCKED,
    ACTIVE,
    COMPLETED
}

enum class MainTab {
    LEARN,
    QUESTS,
    MASCOT,
    STORE,
    HUB
}

enum class HubSubTab {
    TEAMS,
    LEADERBOARD,
    FORUM,
    HELP,
    PROFILE
}

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

data class WordChipItem(
    val bankIndex: Int,
    val text: String
)

data class AnswerFeedback(
    val isCorrect: Boolean,
    val correctAnswerText: String,
    val explanation: String,
    val heartWarningText: String? = null
)

data class LessonSummary(
    val lessonId: String,
    val unitId: String,
    val lessonTitle: String,
    val passed: Boolean,
    val starsEarned: Int,
    val xpEarned: Int,
    val coinsEarned: Int,
    val accuracyPercent: Int,
    val totalQuestions: Int,
    val correctQuestions: Int,
    val bestCombo: Int = 0
)

sealed interface AppDestination {
    data object MainTabs : AppDestination
    data class Flashcards(val unitId: String) : AppDestination
    data class LevelLoading(
        val lesson: LessonData,
        val unitTitle: String,
        val hearts: Int,
        val heartMissProgress: Int,
        val isQuickMatch: Boolean
    ) : AppDestination
    data object LessonPlayer : AppDestination
    data object LessonComplete : AppDestination
    data object TeamGames : AppDestination
}

data class TapMatchSessionState(
    val shuffledLeft: List<TapMatchPair> = emptyList(),
    val shuffledRight: List<TapMatchPair> = emptyList(),
    val selectedLeftId: String? = null,
    val selectedRightId: String? = null,
    val matchedIds: Set<String> = emptySet(),
    val hadMistake: Boolean = false,
    val mismatchLeftId: String? = null,
    val mismatchRightId: String? = null
)

data class FlashcardSessionState(
    val unit: UnitData,
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val reviewedIds: Set<String> = emptySet(),
    val completedDeck: Boolean = false
) {
    val currentCard: FlashcardItem
        get() = unit.flashcards[currentIndex.coerceIn(0, (unit.flashcards.size - 1).coerceAtLeast(0))]
}

data class LessonSessionState(
    val lesson: LessonData,
    val isQuickMatchPractice: Boolean = false,
    val currentIndex: Int = 0,
    val heartsRemaining: Int = UserProgress.MAX_HEARTS,
    val heartMissProgress: Int = 0,
    val lastWrongLostHeart: Boolean = false,
    val lastTapMatchWarning: String? = null,
    val selectedChoiceIndex: Int? = null,
    val selectedWordChips: List<WordChipItem> = emptyList(),
    val typedAnswer: String = "",
    val tapMatchState: TapMatchSessionState? = null,
    val feedback: AnswerFeedback? = null,
    val correctCount: Int = 0,
    val currentCombo: Int = 0,
    val bestCombo: Int = 0,
    val outOfHearts: Boolean = false,
    val hintRevealedForCurrent: Boolean = false,
    val hintMessage: String? = null,
    val eliminatedChoiceIndices: Set<Int> = emptySet()
) {
    val currentExercise: Exercise
        get() = lesson.exercises[currentIndex.coerceIn(0, (lesson.exercises.size - 1).coerceAtLeast(0))]

    val totalExercises: Int
        get() = lesson.exercises.size

    val isLastExercise: Boolean
        get() = currentIndex >= lesson.exercises.lastIndex

    val progressFraction: Float
        get() {
            val completedSteps = if (feedback != null) currentIndex + 1 else currentIndex
            return (completedSteps.toFloat() / totalExercises.coerceAtLeast(1)).coerceIn(0f, 1f)
        }

    val canSubmitCheck: Boolean
        get() {
            if (feedback != null || outOfHearts) return false
            return when (val ex = currentExercise) {
                is MultipleChoiceExercise -> selectedChoiceIndex != null
                is WordBankExercise -> selectedWordChips.isNotEmpty()
                is FillInBlankExercise -> typedAnswer.isNotBlank()
                is ListeningExercise -> when (ex.mode) {
                    ListeningMode.CHOICE -> selectedChoiceIndex != null
                    ListeningMode.TYPE_WHAT_YOU_HEAR -> typedAnswer.isNotBlank()
                }
                is TapMatchExercise -> false
            }
        }
}

data class LingoUiState(
    val destination: AppDestination = AppDestination.MainTabs,
    val activeTab: MainTab = MainTab.LEARN,
    val activeHubSubTab: HubSubTab = HubSubTab.TEAMS,
    val returnTabFromGames: MainTab = MainTab.LEARN,
    val leaderboardClubsMode: Boolean = false,
    val course: CourseData = CourseRegistry.getCourse("en"),
    val courseUiStrings: CourseUiStrings = WorldCoursesData.buildCourseUiStrings(isTurkishUi = true),
    val appStrings: AppUiStrings = AppStringsProvider.get("tr"),
    val progress: UserProgress = UserProgress(),
    val activeSession: LessonSessionState? = null,
    val flashcardSession: FlashcardSessionState? = null,
    val lastSummary: LessonSummary? = null,
    val isSpeaking: Boolean = false,
    val speechAmplitude: Float = 0f,
    val isHumanVoiceActive: Boolean = false,
    val selectedVoicePersona: HoppyVoicePersona = HoppyVoicePersona.AOEDE,
    val isSavingProfile: Boolean = false,
    val onboardingError: String? = null,
    val onboardingCelebrationActive: Boolean = false,
    val replayTutorialActive: Boolean = false,
    val showLanguagePicker: Boolean = false,
    val showPlacementDialog: Boolean = false,
    val showGamepassCheckout: Boolean = false,
    val showLegalSheet: Boolean = false,
    val isSocialBusy: Boolean = false,
    val socialStatusMessage: String? = null,
    val socialErrorMessage: String? = null,
    val geminiMessages: List<GeminiChatMessage> = listOf(
        GeminiChatMessage(
            id = "welcome_agent",
            isUser = false,
            text = "Merhaba! Ben LingoHop Agent. Dil bilgisi soruları, kelime anlamları, Mağaza paketleri veya uygulama kullanımı hakkında bana her şeyi sorabilirsin!"
        )
    ),
    val geminiHelpState: GeminiHelpState = GeminiHelpState.Idle,
    val mascotMood: String = "happy",
    val mascotReactionNote: String = "Merhaba! Ben Hoppy! Bana dokunabilir, sevgi verebilir ve benimle sohbet edebilirsin!",
    val selectedTutorTrack: PrivateTutorTrack = PrivateTutorTrack.GRAMMAR,
    val mascotChatMessages: List<GeminiChatMessage> = listOf(
        GeminiChatMessage(
            id = "hoppy_welcome",
            isUser = false,
            text = "Selam dostum! Ben maskot Hoppy 🐦 Bugün hangi kelimeyi veya ifadeyi birlikte öğrenelim?"
        )
    ),
    val mascotChatState: GeminiHelpState = GeminiHelpState.Idle,
    val privateLessonMessages: List<GeminiChatMessage> = listOf(
        GeminiChatMessage(
            id = "hoppy_tutor_welcome",
            isUser = false,
            text = "1'e 1 Özel Ders sınıfına hoş geldin! Yukarıdan bir modül seç veya aklındaki soruyu yaz — birlikte adım adım çalışalım."
        )
    ),
    val privateLessonState: GeminiHelpState = GeminiHelpState.Idle
)

@OptIn(ExperimentalCoroutinesApi::class)
class LingoViewModel(
    private val progressRepository: ProgressRepository,
    private val cloudRepo: CloudSocialRepository?,
    private val soundEngine: SoundEffectsEngine,
    private val speechController: SpeechController,
    private val currentUserId: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(LingoUiState())
    val uiState: StateFlow<LingoUiState> = _uiState.asStateFlow()

    val isGuestMode: Boolean
        get() = currentUserId.isNullOrBlank() || cloudRepo == null

    val profileState: StateFlow<CloudUiState<UserProfileDoc?>> =
        if (cloudRepo == null || currentUserId.isNullOrBlank()) {
            MutableStateFlow<CloudUiState<UserProfileDoc?>>(CloudUiState.Success(null))
        } else {
            cloudRepo.observeUserProfile(currentUserId)
                .onEach { profile ->
                    progressRepository.syncFromCloudProfile(currentUserId, profile)
                }
                .map<UserProfileDoc?, CloudUiState<UserProfileDoc?>> { CloudUiState.Success(it) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(CloudUiState.Error(fsErr?.localizedMessage ?: error.localizedMessage ?: "Failed to load profile"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = CloudUiState.Loading
                )
        }

    val leaderboardState: StateFlow<CloudUiState<List<LeaderboardEntryDoc>>> =
        if (cloudRepo == null || currentUserId.isNullOrBlank()) {
            MutableStateFlow<CloudUiState<List<LeaderboardEntryDoc>>>(CloudUiState.Success(emptyList()))
        } else {
            cloudRepo.observeLeaderboard(limitCount = 50L)
                .map<List<LeaderboardEntryDoc>, CloudUiState<List<LeaderboardEntryDoc>>> { CloudUiState.Success(it) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(CloudUiState.Error(fsErr?.localizedMessage ?: error.localizedMessage ?: "Failed to load leaderboard"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = CloudUiState.Loading
                )
        }

    val publicTeamsState: StateFlow<CloudUiState<List<StudyTeamDoc>>> =
        if (cloudRepo == null || currentUserId.isNullOrBlank()) {
            MutableStateFlow<CloudUiState<List<StudyTeamDoc>>>(CloudUiState.Success(emptyList()))
        } else {
            cloudRepo.observePublicTeams()
                .map<List<StudyTeamDoc>, CloudUiState<List<StudyTeamDoc>>> { CloudUiState.Success(it) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(CloudUiState.Error(fsErr?.localizedMessage ?: error.localizedMessage ?: "Failed to load teams"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = CloudUiState.Loading
                )
        }

    val teamMembersState: StateFlow<CloudUiState<List<TeamMemberDoc>>> =
        if (cloudRepo == null || currentUserId.isNullOrBlank()) {
            MutableStateFlow<CloudUiState<List<TeamMemberDoc>>>(CloudUiState.Success(emptyList()))
        } else {
            profileState
                .map { state -> (state as? CloudUiState.Success)?.data?.teamId.orEmpty() }
                .distinctUntilChanged()
                .flatMapLatest { teamId ->
                    if (teamId.isBlank()) {
                        flowOf<CloudUiState<List<TeamMemberDoc>>>(CloudUiState.Success(emptyList()))
                    } else {
                        cloudRepo.observeTeamMembers(teamId)
                            .map<List<TeamMemberDoc>, CloudUiState<List<TeamMemberDoc>>> { CloudUiState.Success(it) }
                            .catch { error ->
                                val fsErr = generateSequence(error) { it.cause }
                                    .filterIsInstance<FirebaseFirestoreException>()
                                    .firstOrNull()
                                if (fsErr == null && error is CancellationException) throw error
                                emit(
                                    CloudUiState.Error(
                                        fsErr?.localizedMessage ?: error.localizedMessage ?: "Failed to load team members"
                                    )
                                )
                            }
                    }
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = CloudUiState.Success(emptyList())
                )
        }

    val forumPostsState: StateFlow<CloudUiState<List<ForumPostDoc>>> =
        if (cloudRepo == null || currentUserId.isNullOrBlank()) {
            MutableStateFlow<CloudUiState<List<ForumPostDoc>>>(CloudUiState.Success(emptyList()))
        } else {
            cloudRepo.observeForumPosts()
                .map<List<ForumPostDoc>, CloudUiState<List<ForumPostDoc>>> { CloudUiState.Success(it) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(CloudUiState.Error(fsErr?.localizedMessage ?: error.localizedMessage ?: "Forum gönderileri yüklenemedi"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = CloudUiState.Loading
                )
        }

    private val geminiAssistant = GeminiHelpAssistant()
    private val mascotAssistant = MascotTutorAssistant()

    init {
        viewModelScope.launch {
            progressRepository.progressFlow.collect { progress ->
                soundEngine.isEnabled = progress.soundEnabled
                speechController.isSoundEnabled = progress.soundEnabled
                val course = CourseRegistry.getCourse(progress.selectedLanguageCode)
                val appStrings = AppStringsProvider.get(progress.appUiLanguage)
                val courseUi = WorldCoursesData.buildCourseUiStrings(
                    isTurkishUi = AppUiLanguage.fromCode(progress.appUiLanguage) == AppUiLanguage.TR
                )
                _uiState.update { state ->
                    state.copy(
                        course = course,
                        courseUiStrings = courseUi,
                        appStrings = appStrings,
                        progress = progress
                    )
                }
            }
        }

        viewModelScope.launch {
            speechController.isSpeaking.collect { speaking ->
                _uiState.update { it.copy(isSpeaking = speaking) }
            }
        }

        viewModelScope.launch {
            speechController.speechAmplitude.collect { amp ->
                _uiState.update { it.copy(speechAmplitude = amp) }
            }
        }

        viewModelScope.launch {
            speechController.isHumanVoiceActive.collect { active ->
                _uiState.update { it.copy(isHumanVoiceActive = active) }
            }
        }
    }

    private fun currentProfileOrNull(): UserProfileDoc? {
        return (profileState.value as? CloudUiState.Success)?.data
    }

    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                destination = AppDestination.MainTabs
            )
        }
    }

    fun selectHubSubTab(subTab: HubSubTab) {
        _uiState.update {
            it.copy(
                activeTab = MainTab.HUB,
                activeHubSubTab = subTab,
                destination = AppDestination.MainTabs
            )
        }
    }

    fun openStoreTab() {
        _uiState.update {
            it.copy(
                activeTab = MainTab.STORE,
                destination = AppDestination.MainTabs
            )
        }
    }

    fun openQuestsTab() {
        _uiState.update {
            it.copy(
                activeTab = MainTab.QUESTS,
                destination = AppDestination.MainTabs
            )
        }
    }

    fun openMascotTab() {
        _uiState.update {
            it.copy(
                activeTab = MainTab.MASCOT,
                destination = AppDestination.MainTabs
            )
        }
    }

    fun setLeaderboardClubsMode(clubsMode: Boolean) {
        _uiState.update { it.copy(leaderboardClubsMode = clubsMode) }
    }

    fun openClubsLeaderboard() {
        _uiState.update {
            it.copy(
                destination = AppDestination.MainTabs,
                activeTab = MainTab.HUB,
                activeHubSubTab = HubSubTab.LEADERBOARD,
                leaderboardClubsMode = true
            )
        }
    }

    fun openLanguagePicker() {
        _uiState.update { it.copy(showLanguagePicker = true) }
    }

    fun closeLanguagePicker() {
        _uiState.update { it.copy(showLanguagePicker = false) }
    }

    fun selectCourseLanguage(course: CourseData) {
        viewModelScope.launch {
            progressRepository.setSelectedCourseLanguage(course.languageCode)
        }
    }

    fun selectAppUiLanguage(language: AppUiLanguage) {
        viewModelScope.launch {
            progressRepository.setAppUiLanguage(language.code)
        }
    }

    fun openGamepassCheckout() {
        _uiState.update { it.copy(showGamepassCheckout = true) }
    }

    fun closeGamepassCheckout() {
        _uiState.update { it.copy(showGamepassCheckout = false) }
    }

    fun openLegalSheet() {
        _uiState.update { it.copy(showLegalSheet = true) }
    }

    fun closeLegalSheet() {
        _uiState.update { it.copy(showLegalSheet = false) }
    }

    fun openPlacementDialog() {
        _uiState.update { it.copy(showPlacementDialog = true) }
    }

    fun closePlacementDialog() {
        _uiState.update { it.copy(showPlacementDialog = false) }
    }

    fun updateEnglishPlacement(level: EnglishPlacementLevel) {
        viewModelScope.launch {
            val englishCourse = CourseRegistry.getCourse("en")
            val preCompleted = EnglishPlacementLevel.preCompletedLessonIds(englishCourse, level)
            progressRepository.saveEnglishPlacement(level, preCompleted)
            val updated = progressRepository.progressFlow.first()
            if (cloudRepo != null && currentUserId != null) {
                cloudRepo.syncProgressToCloud(updated, currentProfileOrNull(), xpDelta = 0L)
            }
            soundEngine.playCorrectChime()
            _uiState.update {
                it.copy(
                    showPlacementDialog = false,
                    socialStatusMessage = if (level == EnglishPlacementLevel.STARTER) {
                        "İngilizce seviyesi 'Sıfırdan Başla' olarak ayarlandı."
                    } else {
                        "İngilizce seviyesi ${level.badge} olarak ayarlandı — ilgili ünite açıldı!"
                    }
                )
            }
        }
    }

    fun onPlayPurchaseVerified(skuId: String, purchaseToken: String, orderId: String) {
        val sku = StoreSubscriptionSku.fromSku(skuId) ?: StoreSubscriptionSku.PRO_GAMEPASS
        val profile = currentProfileOrNull()
        if (profile != null &&
            profile.playPurchaseToken == purchaseToken &&
            ((sku.targetPlanTier != null && profile.planTier == sku.targetPlanTier.name) ||
                (sku.unlocksPrivateLessons && profile.privateLessonsActive))
        ) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSocialBusy = true, socialErrorMessage = null, socialStatusMessage = null)
            }
            progressRepository.applySubscriptionEntitlementLocally(sku)
            val repo = cloudRepo
            if (repo != null && profile != null) {
                repo.subscribeStorePass(
                    profile = profile,
                    sku = sku,
                    purchaseToken = purchaseToken,
                    orderId = orderId
                ).fold(
                    onSuccess = {
                        soundEngine.playLessonComplete()
                        _uiState.update {
                            it.copy(
                                isSocialBusy = false,
                                showGamepassCheckout = false,
                                socialStatusMessage = "${sku.titleTr} (₺${sku.monthlyPriceTry}/ay) Google Play üzerinden aktif edildi! +${sku.welcomeCoinsBonus} Altın hesabına eklendi."
                            )
                        }
                    },
                    onFailure = { err ->
                        _uiState.update {
                            it.copy(
                                isSocialBusy = false,
                                showGamepassCheckout = false,
                                socialErrorMessage = err.localizedMessage ?: "Abonelik Firestore profiline kaydedilemedi."
                            )
                        }
                    }
                )
            } else {
                soundEngine.playLessonComplete()
                _uiState.update {
                    it.copy(
                        isSocialBusy = false,
                        showGamepassCheckout = false,
                        socialStatusMessage = "${sku.titleTr} (₺${sku.monthlyPriceTry}/ay) bu cihazda aktif edildi! +${sku.welcomeCoinsBonus} Altın eklendi."
                    )
                }
            }
        }
    }

    fun cancelProSubscription() {
        val repo = cloudRepo
        val profile = currentProfileOrNull()
        if (_uiState.value.isSocialBusy) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSocialBusy = true, socialErrorMessage = null, socialStatusMessage = null)
            }
            progressRepository.clearSubscriptionEntitlementsLocally()
            if (repo != null && profile != null) {
                repo.cancelProGamepass(profile).fold(
                    onSuccess = {
                        _uiState.update {
                            it.copy(
                                isSocialBusy = false,
                                socialStatusMessage = "Uygulama içi plan durumu Ücretsiz Plana döndürüldü. Play Store aboneliğini Google Play -> Abonelikler bölümünden yönetebilirsin."
                            )
                        }
                    },
                    onFailure = { err ->
                        _uiState.update {
                            it.copy(
                                isSocialBusy = false,
                                socialErrorMessage = err.localizedMessage ?: "Abonelik iptal edilemedi."
                            )
                        }
                    }
                )
            } else {
                _uiState.update {
                    it.copy(
                        isSocialBusy = false,
                        socialStatusMessage = "Yerel plan Ücretsiz Plana döndürüldü."
                    )
                }
            }
        }
    }

    fun buyStoreCoinItem(item: StoreCoinItemId) {
        viewModelScope.launch {
            _uiState.update { it.copy(socialErrorMessage = null, socialStatusMessage = null) }
            when (val result = progressRepository.buyStoreCoinItem(item)) {
                is StoreCoinPurchaseResult.Success -> {
                    soundEngine.playLessonComplete()
                    val isTr = AppUiLanguage.fromCode(_uiState.value.progress.appUiLanguage) == AppUiLanguage.TR
                    if (cloudRepo != null && currentUserId != null) {
                        val updated = progressRepository.progressFlow.first()
                        cloudRepo.syncProgressToCloud(updated, currentProfileOrNull(), xpDelta = 0L)
                    }
                    _uiState.update {
                        it.copy(
                            socialStatusMessage = if (isTr) result.messageTr else result.messageEn
                        )
                    }
                }
                is StoreCoinPurchaseResult.Failure -> {
                    soundEngine.playErrorBuzz()
                    val isTr = AppUiLanguage.fromCode(_uiState.value.progress.appUiLanguage) == AppUiLanguage.TR
                    _uiState.update {
                        it.copy(
                            socialErrorMessage = if (isTr) result.messageTr else result.messageEn
                        )
                    }
                }
            }
        }
    }

    fun redeemSecretCode(rawCode: String) {
        val trimmed = rawCode.trim()
        val isTr = AppUiLanguage.fromCode(_uiState.value.progress.appUiLanguage) == AppUiLanguage.TR
        if (trimmed.isEmpty()) {
            soundEngine.playErrorBuzz()
            _uiState.update {
                it.copy(
                    socialErrorMessage = if (isTr) "Lütfen geçerli bir gizli kod gir." else "Please enter a secret code.",
                    socialStatusMessage = null
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(socialErrorMessage = null, socialStatusMessage = null) }
            when (val res = progressRepository.redeemSecretCode(trimmed)) {
                is SecretCodeRedeemResult.Success -> {
                    soundEngine.playLessonComplete()
                    if (cloudRepo != null && currentUserId != null) {
                        val profile = currentProfileOrNull()
                        val updated = progressRepository.progressFlow.first()
                        cloudRepo.syncProgressToCloud(
                            updated,
                            profile,
                            xpDelta = res.entry.xpReward.toLong()
                        )
                        if (res.entry.unlockAllGamepasses && BuildConfig.DEBUG && profile != null) {
                            cloudRepo.subscribeStorePass(
                                profile = profile,
                                sku = StoreSubscriptionSku.PRO_GAMEPASS,
                                purchaseToken = "SECRET_${res.entry.normalizedCode}",
                                orderId = "SECRET_${res.entry.normalizedCode}"
                            )
                        }
                    }
                    val title = if (isTr) res.entry.titleTr else res.entry.titleEn
                    _uiState.update {
                        it.copy(
                            socialStatusMessage = if (isTr) {
                                "Gizli Kod (${res.entry.normalizedCode}) aktif edildi: $title!"
                            } else {
                                "Secret Code (${res.entry.normalizedCode}) redeemed: $title!"
                            }
                        )
                    }
                }
                is SecretCodeRedeemResult.AlreadyRedeemed -> {
                    soundEngine.playErrorBuzz()
                    _uiState.update {
                        it.copy(
                            socialErrorMessage = if (isTr) {
                                "${res.entry.normalizedCode} kodu bu hesapta daha önce kullanıldı."
                            } else {
                                "Code ${res.entry.normalizedCode} was already redeemed."
                            }
                        )
                    }
                }
                SecretCodeRedeemResult.Invalid -> {
                    soundEngine.playErrorBuzz()
                    _uiState.update {
                        it.copy(
                            socialErrorMessage = if (isTr) {
                                "Geçersiz veya süresi dolmuş gizli kod."
                            } else {
                                "Invalid or expired secret code."
                            }
                        )
                    }
                }
            }
        }
    }

    fun deleteCurrentAccount(onFinished: () -> Unit) {
        val isTr = AppUiLanguage.fromCode(_uiState.value.progress.appUiLanguage) == AppUiLanguage.TR
        viewModelScope.launch {
            _uiState.update { it.copy(isSocialBusy = true, socialErrorMessage = null, socialStatusMessage = null) }
            try {
                val user = Firebase.auth.currentUser
                if (user != null) {
                    val profile = currentProfileOrNull()
                    cloudRepo?.deleteUserAccountData(teamId = profile?.teamId.orEmpty())
                    try {
                        user.delete().await()
                    } catch (_: FirebaseAuthRecentLoginRequiredException) {
                        _uiState.update {
                            it.copy(
                                isSocialBusy = false,
                                socialErrorMessage = if (isTr) {
                                    "Güvenlik nedeniyle hesabını silmeden önce çıkış yapıp yeniden giriş yapmalısın."
                                } else {
                                    "For security, please sign out and sign back in before deleting your account."
                                }
                            )
                        }
                        return@launch
                    } catch (e: Exception) {
                        Log.w("LingoViewModel", "Auth account deletion failed", e)
                        _uiState.update {
                            it.copy(
                                isSocialBusy = false,
                                socialErrorMessage = if (isTr) {
                                    "Hesap silme tamamlanamadı. Lütfen internet bağlantını kontrol edip tekrar dene."
                                } else {
                                    "Account deletion failed. Please check your connection and try again."
                                }
                            )
                        }
                        return@launch
                    }
                }
                progressRepository.clearAllLocalData()
                _uiState.update {
                    it.copy(
                        isSocialBusy = false,
                        socialStatusMessage = null,
                        socialErrorMessage = null
                    )
                }
                onFinished()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("LingoViewModel", "deleteCurrentAccount failed", e)
                _uiState.update {
                    it.copy(
                        isSocialBusy = false,
                        socialErrorMessage = if (isTr) {
                            "Hesap silinirken bir hata oluştu."
                        } else {
                            "An error occurred while deleting the account."
                        }
                    )
                }
            }
        }
    }

    fun equipMascotAccessory(accessoryKey: String) {
        soundEngine.playTapPop()
        viewModelScope.launch {
            progressRepository.equipMascotAccessory(accessoryKey)
        }
    }

    fun interactWithMascot(action: String) {
        val xpGain = when (action) {
            "treat" -> 8
            "cheer" -> 5
            else -> 5
        }
        val (mood, note) = when (action) {
            "treat" -> "love" to "Mis gibi kahve için çok teşekkürler! Enerjim tavan yaptı, +$xpGain Dostluk XP! ☕✨"
            "cheer" -> "excited" to "Harikasın! Bugün hedeflerimizi birlikte fethedeceğiz! +$xpGain Dostluk XP! 🎉"
            else -> "love" to "Cik cik! Beni sevdiğin için çok mutluyum, birlikte öğrenmek harika! +$xpGain Dostluk XP! 💚"
        }
        soundEngine.playCorrectChime()
        _uiState.update {
            it.copy(
                mascotMood = mood,
                mascotReactionNote = note
            )
        }
        viewModelScope.launch {
            progressRepository.addMascotFriendshipXp(xpGain)
        }
    }

    fun selectTutorTrack(track: PrivateTutorTrack) {
        soundEngine.playTapPop()
        _uiState.update { it.copy(selectedTutorTrack = track) }
    }

    fun selectVoicePersona(persona: HoppyVoicePersona) {
        soundEngine.playTapPop()
        speechController.selectedVoiceName = persona.voiceName
        _uiState.update { it.copy(selectedVoicePersona = persona) }
    }

    fun sendMascotChatMessage(rawPrompt: String) {
        val trimmed = rawPrompt.trim()
        if (trimmed.isEmpty()) return
        val curState = _uiState.value
        if (curState.mascotChatState is GeminiHelpState.Loading ||
            curState.mascotChatState is GeminiHelpState.Streaming
        ) return

        val historySnapshot = curState.mascotChatMessages.filter { it.id != "hoppy_welcome" }
        val userMsg = GeminiChatMessage(
            id = "mc_u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed
        )
        _uiState.update {
            it.copy(
                mascotChatMessages = it.mascotChatMessages + userMsg,
                mascotChatState = GeminiHelpState.Loading,
                mascotMood = "excited"
            )
        }

        val courseName = curState.course.languageName
        val placement = EnglishPlacementLevel.fromCode(curState.progress.englishPlacementLevel).badge
        val track = curState.selectedTutorTrack

        viewModelScope.launch {
            try {
                val reply = mascotAssistant.streamReply(
                    mode = MascotMode.CHAT,
                    history = historySnapshot,
                    userPrompt = trimmed,
                    courseName = courseName,
                    placementBadge = placement,
                    track = track,
                    onChunk = { accumulated ->
                        _uiState.update {
                            it.copy(mascotChatState = GeminiHelpState.Streaming(accumulated))
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    progressRepository.addMascotFriendshipXp(3)
                    val modelMsg = GeminiChatMessage(
                        id = "mc_m_${System.currentTimeMillis()}",
                        isUser = false,
                        text = reply.trim()
                    )
                    val inferredMood = mascotAssistant.inferMoodFromReply(reply)
                    _uiState.update {
                        it.copy(
                            mascotChatMessages = it.mascotChatMessages + modelMsg,
                            mascotChatState = GeminiHelpState.Idle,
                            mascotMood = inferredMood,
                            mascotReactionNote = "Sohbetimiz harika gidiyor! (+3 Dostluk XP)"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(mascotChatState = GeminiHelpState.Error("Hoppy yanıt üretemedi. Tekrar dene."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("LingoViewModel", "Mascot chat timed out", e)
                _uiState.update {
                    it.copy(mascotChatState = GeminiHelpState.Error("Hoppy bağlantısı zaman aşımına uğradı. Tekrar dene."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("LingoViewModel", "Mascot chat failed", e)
                _uiState.update {
                    it.copy(
                        mascotChatState = GeminiHelpState.Error(
                            e.localizedMessage ?: "Hoppy yanıtı alınamadı."
                        )
                    )
                }
            }
        }
    }

    fun clearMascotChat() {
        _uiState.update {
            it.copy(
                mascotChatMessages = listOf(
                    GeminiChatMessage(
                        id = "hoppy_welcome",
                        isUser = false,
                        text = "Sohbet sıfırlandı! Ben Hoppy, yeni sorularını veya kelime oyunlarını bekliyorum!"
                    )
                ),
                mascotChatState = GeminiHelpState.Idle
            )
        }
    }

    fun sendPrivateLessonMessage(rawPrompt: String) {
        val curState = _uiState.value
        val hasAccess = curState.progress.hasPrivateLessonsAccess || (currentProfileOrNull()?.hasPrivateLessonsAccess == true)
        if (!hasAccess) {
            _uiState.update {
                it.copy(
                    privateLessonState = GeminiHelpState.Error("Özel Ders modu kilitli! Başlamak için ₺15/ay Özel Ders Pass veya Premium Pro satın almalısın.")
                )
            }
            return
        }
        val trimmed = rawPrompt.trim()
        if (trimmed.isEmpty()) return
        if (curState.privateLessonState is GeminiHelpState.Loading ||
            curState.privateLessonState is GeminiHelpState.Streaming
        ) return

        val historySnapshot = curState.privateLessonMessages.filter { it.id != "hoppy_tutor_welcome" }
        val userMsg = GeminiChatMessage(
            id = "pl_u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed
        )
        _uiState.update {
            it.copy(
                privateLessonMessages = it.privateLessonMessages + userMsg,
                privateLessonState = GeminiHelpState.Loading,
                mascotMood = "smart"
            )
        }

        val courseName = curState.course.languageName
        val placement = EnglishPlacementLevel.fromCode(curState.progress.englishPlacementLevel).badge
        val track = curState.selectedTutorTrack

        viewModelScope.launch {
            try {
                val reply = mascotAssistant.streamReply(
                    mode = MascotMode.PRIVATE_LESSON,
                    history = historySnapshot,
                    userPrompt = trimmed,
                    courseName = courseName,
                    placementBadge = placement,
                    track = track,
                    onChunk = { accumulated ->
                        _uiState.update {
                            it.copy(privateLessonState = GeminiHelpState.Streaming(accumulated))
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    progressRepository.addMascotFriendshipXp(5)
                    val modelMsg = GeminiChatMessage(
                        id = "pl_m_${System.currentTimeMillis()}",
                        isUser = false,
                        text = reply.trim()
                    )
                    val inferredMood = mascotAssistant.inferMoodFromReply(reply)
                    _uiState.update {
                        it.copy(
                            privateLessonMessages = it.privateLessonMessages + modelMsg,
                            privateLessonState = GeminiHelpState.Idle,
                            mascotMood = inferredMood,
                            mascotReactionNote = "Özel ders alıştırması tamam! (+5 Dostluk XP)"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(privateLessonState = GeminiHelpState.Error("Özel ders yanıtı boş döndü. Tekrar dene."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("LingoViewModel", "Private lesson timed out", e)
                _uiState.update {
                    it.copy(privateLessonState = GeminiHelpState.Error("Özel ders bağlantısı zaman aşımına uğradı. Tekrar dene."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("LingoViewModel", "Private lesson failed", e)
                _uiState.update {
                    it.copy(
                        privateLessonState = GeminiHelpState.Error(
                            e.localizedMessage ?: "Özel ders yanıtı alınamadı."
                        )
                    )
                }
            }
        }
    }

    fun clearPrivateLessonChat() {
        _uiState.update {
            it.copy(
                privateLessonMessages = listOf(
                    GeminiChatMessage(
                        id = "hoppy_tutor_welcome",
                        isUser = false,
                        text = "Özel ders tahtası temizlendi! Yeni modül veya konunu yazabilirsin."
                    )
                ),
                privateLessonState = GeminiHelpState.Idle
            )
        }
    }

    fun playCallRing() {
        soundEngine.playCallRing()
    }

    fun sendGeminiHelpMessage(rawQuestion: String) {
        val trimmed = rawQuestion.trim()
        if (trimmed.isEmpty()) return
        if (_uiState.value.geminiHelpState is GeminiHelpState.Loading ||
            _uiState.value.geminiHelpState is GeminiHelpState.Streaming
        ) return

        val historySnapshot = _uiState.value.geminiMessages
            .filter { it.id != "welcome_agent" }
        val userMsg = GeminiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed
        )

        _uiState.update {
            it.copy(
                geminiMessages = it.geminiMessages + userMsg,
                geminiHelpState = GeminiHelpState.Loading
            )
        }

        viewModelScope.launch {
            try {
                val reply = geminiAssistant.streamReply(
                    history = historySnapshot,
                    userPrompt = trimmed,
                    onChunk = { accumulated ->
                        _uiState.update {
                            it.copy(geminiHelpState = GeminiHelpState.Streaming(accumulated))
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    val modelMsg = GeminiChatMessage(
                        id = "m_${System.currentTimeMillis()}",
                        isUser = false,
                        text = reply.trim()
                    )
                    _uiState.update {
                        it.copy(
                            geminiMessages = it.geminiMessages + modelMsg,
                            geminiHelpState = GeminiHelpState.Idle
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(geminiHelpState = GeminiHelpState.Error("LingoHop Agent boş yanıt döndürdü. Lütfen tekrar dene."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("LingoViewModel", "LingoHop Agent help request timed out", e)
                _uiState.update {
                    it.copy(geminiHelpState = GeminiHelpState.Error("Yanıt zaman aşımına uğradı. Lütfen tekrar dene."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("LingoViewModel", "LingoHop Agent help failed", e)
                _uiState.update {
                    it.copy(
                        geminiHelpState = GeminiHelpState.Error(
                            e.localizedMessage ?: "LingoHop Agent yanıtı alınamadı."
                        )
                    )
                }
            }
        }
    }

    fun clearGeminiChat() {
        _uiState.update {
            it.copy(
                geminiMessages = listOf(
                    GeminiChatMessage(
                        id = "welcome_agent",
                        isUser = false,
                        text = "Sohbet sıfırlandı! LingoHop Agent olarak dil öğrenimi, mini oyunlar veya özellikler hakkında sorularını bekliyorum."
                    )
                ),
                geminiHelpState = GeminiHelpState.Idle
            )
        }
    }

    fun openTeamGames() {
        _uiState.update {
            it.copy(
                returnTabFromGames = it.activeTab,
                destination = AppDestination.TeamGames
            )
        }
    }

    fun exitTeamGames() {
        _uiState.update {
            it.copy(
                destination = AppDestination.MainTabs,
                activeTab = it.returnTabFromGames
            )
        }
    }

    fun recordClubGamePoints(clubPoints: Int, personalXp: Int) {
        val profile = currentProfileOrNull()
        soundEngine.playLessonComplete()
        viewModelScope.launch {
            val clubBoostUsed = progressRepository.consumeClubBoostIfActive()
            val effectiveClubPoints = if (clubBoostUsed) clubPoints * 2 else clubPoints
            val effectiveXp = if (_uiState.value.progress.planTierEnum == PlanTier.PRO) personalXp * 2 else personalXp

            progressRepository.recordPracticeReward(
                earnedXp = effectiveXp,
                earnedCoins = (effectiveClubPoints / 5).coerceAtLeast(5),
                countedAsGame = true
            )
            if (cloudRepo != null && profile != null) {
                cloudRepo.recordTeamGamePoints(profile, effectiveClubPoints, effectiveXp).onFailure { err ->
                    _uiState.update {
                        it.copy(socialErrorMessage = err.localizedMessage ?: "Puanlar senkronize edilemedi.")
                    }
                }
            }
            if (clubBoostUsed) {
                _uiState.update {
                    it.copy(socialStatusMessage = "2x Kulüp Puan Ateşi kullanıldı! Kulübüne +$effectiveClubPoints puan gönderildi.")
                }
            }
        }
    }

    fun claimDailyQuest(questId: String, bonusXp: Int, bonusCoins: Int) {
        viewModelScope.launch {
            val claimed = progressRepository.claimDailyQuestReward(questId, bonusXp, bonusCoins)
            if (claimed) {
                soundEngine.playLessonComplete()
                if (cloudRepo != null && currentUserId != null) {
                    val updated = progressRepository.progressFlow.first()
                    cloudRepo.syncProgressToCloud(updated, currentProfileOrNull(), xpDelta = bonusXp.toLong())
                }
                _uiState.update {
                    it.copy(socialStatusMessage = "Günlük Görev Ödülü alındı: +$bonusXp XP & +$bonusCoins Altın!")
                }
            }
        }
    }

    fun claimMilestoneQuest(milestoneId: String, bonusXp: Int, bonusCoins: Int) {
        viewModelScope.launch {
            val claimed = progressRepository.claimMilestoneReward(milestoneId, bonusXp, bonusCoins)
            if (claimed) {
                soundEngine.playLessonComplete()
                if (cloudRepo != null && currentUserId != null) {
                    val updated = progressRepository.progressFlow.first()
                    cloudRepo.syncProgressToCloud(updated, currentProfileOrNull(), xpDelta = bonusXp.toLong())
                }
                _uiState.update {
                    it.copy(socialStatusMessage = "Başarım Ödülü alındı: +$bonusXp XP & +$bonusCoins Altın!")
                }
            }
        }
    }

    fun startDailyBlitzChallenge() {
        val course = _uiState.value.course
        val pool = course.units.flatMap { it.lessons }.flatMap { it.exercises }.filter {
            it is MultipleChoiceExercise || it is WordBankExercise || it is FillInBlankExercise
        }.shuffled().take(12)
        if (pool.isEmpty()) return
        val blitzLesson = LessonData(
            id = "daily_blitz_${course.languageCode}",
            unitId = course.units.firstOrNull()?.id ?: "blitz",
            order = 0,
            title = "Günün Hız Turu ⚡",
            description = "12 karışık soruda kombo yap, ekstra XP ve Altın kap!",
            xpReward = 60,
            coinReward = 40,
            icon = LessonIcon.BOLT,
            exercises = pool
        )
        openLevelWithLoading(
            lesson = blitzLesson,
            unitTitle = "${course.languageName} • Günlük Mücadele",
            hearts = _uiState.value.progress.hearts.coerceAtLeast(1),
            heartMissProgress = _uiState.value.progress.heartMissProgress,
            isQuickMatch = true
        )
    }

    fun submitOnboardingProfile(
        email: String,
        firstName: String,
        surname: String,
        nickname: String,
        phoneNumber: String,
        password: String
    ) {
        val repo = cloudRepo ?: return
        if (_uiState.value.isSavingProfile) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingProfile = true, onboardingError = null) }
            val result = repo.saveOnboardingProfile(
                email = email,
                firstName = firstName,
                surname = surname,
                nickname = nickname,
                phoneNumber = phoneNumber,
                rawPassword = password,
                initialProgress = _uiState.value.progress
            )
            result.fold(
                onSuccess = {
                    soundEngine.playLessonComplete()
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            onboardingError = null,
                            onboardingCelebrationActive = true
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            onboardingError = err.localizedMessage ?: "Profil kaydedilemedi."
                        )
                    }
                }
            )
        }
    }

    fun onOnboardingCelebrationFinished() {
        _uiState.update { it.copy(onboardingCelebrationActive = false) }
    }

    fun completeTutorial() {
        _uiState.update { it.copy(replayTutorialActive = false) }
        val profile = currentProfileOrNull()
        if (cloudRepo != null && profile != null && !profile.tutorialDone) {
            viewModelScope.launch {
                cloudRepo.markTutorialDone()
            }
        }
    }

    fun replayTutorial() {
        _uiState.update { it.copy(replayTutorialActive = true) }
    }

    fun createTeam(teamName: String) {
        val repo = cloudRepo ?: return
        val profile = currentProfileOrNull() ?: return
        if (_uiState.value.isSocialBusy) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSocialBusy = true, socialErrorMessage = null, socialStatusMessage = null)
            }
            repo.createTeam(teamName, profile).fold(
                onSuccess = { inviteCode ->
                    soundEngine.playCorrectChime()
                    _uiState.update {
                        it.copy(
                            isSocialBusy = false,
                            socialStatusMessage = "Kulüp kuruldu! Davet kodu: $inviteCode"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSocialBusy = false,
                            socialErrorMessage = err.localizedMessage ?: "Kulüp kurulamadı."
                        )
                    }
                }
            )
        }
    }

    fun joinTeam(team: StudyTeamDoc) {
        val repo = cloudRepo ?: return
        val profile = currentProfileOrNull() ?: return
        if (_uiState.value.isSocialBusy) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSocialBusy = true, socialErrorMessage = null, socialStatusMessage = null)
            }
            repo.joinTeam(team, profile).fold(
                onSuccess = {
                    soundEngine.playCorrectChime()
                    _uiState.update {
                        it.copy(
                            isSocialBusy = false,
                            socialStatusMessage = "${team.name} kulübüne katıldın!"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSocialBusy = false,
                            socialErrorMessage = err.localizedMessage ?: "Kulübe katılınamadı."
                        )
                    }
                }
            )
        }
    }

    fun joinTeamByCode(code: String) {
        val repo = cloudRepo ?: return
        val profile = currentProfileOrNull() ?: return
        if (_uiState.value.isSocialBusy) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSocialBusy = true, socialErrorMessage = null, socialStatusMessage = null)
            }
            repo.joinTeamByInviteCode(code, profile).fold(
                onSuccess = {
                    soundEngine.playCorrectChime()
                    _uiState.update {
                        it.copy(
                            isSocialBusy = false,
                            socialStatusMessage = "${code.trim().uppercase()} koduyla kulübe katıldın!"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSocialBusy = false,
                            socialErrorMessage = err.localizedMessage ?: "Kulüp bulunamadı veya katılınamadı."
                        )
                    }
                }
            )
        }
    }

    fun leaveTeam(team: StudyTeamDoc) {
        val repo = cloudRepo ?: return
        val profile = currentProfileOrNull() ?: return
        if (_uiState.value.isSocialBusy) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSocialBusy = true, socialErrorMessage = null, socialStatusMessage = null)
            }
            repo.leaveTeam(team, profile).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSocialBusy = false,
                            socialStatusMessage = "${team.name} kulübünden ayrıldın."
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSocialBusy = false,
                            socialErrorMessage = err.localizedMessage ?: "Kulüpten ayrılınamadı."
                        )
                    }
                }
            )
        }
    }

    fun clearSocialBanner() {
        _uiState.update { it.copy(socialStatusMessage = null, socialErrorMessage = null) }
    }

    fun updateProfilePersonality(
        avatarPresetId: String,
        customAvatarPath: String,
        bio: String,
        youtubeUrl: String,
        instagramHandle: String,
        websiteUrl: String
    ) {
        if (_uiState.value.isSocialBusy) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSocialBusy = true, socialErrorMessage = null, socialStatusMessage = null)
            }
            progressRepository.saveProfilePersonality(
                avatarPresetId = avatarPresetId,
                customAvatarPath = customAvatarPath,
                bio = bio,
                youtubeUrl = youtubeUrl,
                instagramHandle = instagramHandle,
                websiteUrl = websiteUrl
            )
            val repo = cloudRepo
            if (repo != null && currentUserId != null && currentProfileOrNull() != null) {
                repo.updateProfilePersonality(
                    bio = bio,
                    avatarPresetId = avatarPresetId,
                    youtubeUrl = youtubeUrl,
                    instagramHandle = instagramHandle,
                    websiteUrl = websiteUrl
                ).fold(
                    onSuccess = {
                        soundEngine.playCorrectChime()
                        _uiState.update {
                            it.copy(
                                isSocialBusy = false,
                                socialStatusMessage = "Profilin, avatarın ve sosyal bağlantıların güncellendi!"
                            )
                        }
                    },
                    onFailure = { err ->
                        _uiState.update {
                            it.copy(
                                isSocialBusy = false,
                                socialErrorMessage = err.localizedMessage ?: "Profil buluta kaydedilemedi."
                            )
                        }
                    }
                )
            } else {
                soundEngine.playCorrectChime()
                _uiState.update {
                    it.copy(
                        isSocialBusy = false,
                        socialStatusMessage = "Profil görünümün cihazında güncellendi!"
                    )
                }
            }
        }
    }

    fun createForumPost(
        category: ForumCategory,
        title: String,
        body: String,
        deviceInfo: String
    ) {
        val repo = cloudRepo ?: return
        val profile = currentProfileOrNull()
        val progress = _uiState.value.progress
        if (_uiState.value.isSocialBusy) return

        val nick = profile?.nickname?.ifBlank { profile.firstName } ?: progress.guestDisplayName
        val avatarId = profile?.avatarPresetId?.ifBlank { progress.avatarPresetId }
            ?: progress.avatarPresetId.ifBlank { ProfileAvatarPreset.HOPPY_CLASSIC.id }
        val ytUrl = profile?.youtubeUrl?.ifBlank { progress.youtubeUrl } ?: progress.youtubeUrl

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSocialBusy = true, socialErrorMessage = null, socialStatusMessage = null)
            }
            repo.createForumPost(
                authorNickname = nick,
                authorAvatarId = avatarId,
                authorYoutubeUrl = ytUrl,
                category = category,
                title = title,
                body = body,
                deviceInfo = deviceInfo
            ).fold(
                onSuccess = {
                    soundEngine.playLessonComplete()
                    _uiState.update {
                        it.copy(
                            isSocialBusy = false,
                            socialStatusMessage = "Gönderin topluluk forumunda yayınlandı!"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSocialBusy = false,
                            socialErrorMessage = err.localizedMessage ?: "Forum gönderisi paylaşılamadı."
                        )
                    }
                }
            )
        }
    }

    fun toggleForumUpvote(postId: String) {
        val repo = cloudRepo ?: return
        if (postId.isBlank()) return
        soundEngine.playTapPop()
        viewModelScope.launch {
            repo.toggleForumUpvote(postId).onFailure { err ->
                _uiState.update {
                    it.copy(socialErrorMessage = err.localizedMessage ?: "Oy verilemedi.")
                }
            }
        }
    }

    fun deleteForumPost(postId: String) {
        val repo = cloudRepo ?: return
        if (postId.isBlank()) return
        viewModelScope.launch {
            repo.deleteForumPost(postId).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(socialStatusMessage = "Gönderin forumdan silindi.")
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(socialErrorMessage = err.localizedMessage ?: "Gönderi silinemedi.")
                    }
                }
            )
        }
    }

    fun openUnitFlashcards(unit: UnitData) {
        val firstCard = unit.flashcards.firstOrNull() ?: return
        _uiState.update {
            it.copy(
                destination = AppDestination.Flashcards(unit.id),
                flashcardSession = FlashcardSessionState(
                    unit = unit,
                    currentIndex = 0,
                    isFlipped = false,
                    reviewedIds = setOf(firstCard.id)
                )
            )
        }
    }

    fun flipFlashcard() {
        soundEngine.playTapPop()
        _uiState.update { state ->
            val fc = state.flashcardSession ?: return@update state
            state.copy(flashcardSession = fc.copy(isFlipped = !fc.isFlipped))
        }
    }

    fun nextFlashcard() {
        speechController.stop()
        val state = _uiState.value
        val fc = state.flashcardSession ?: return
        if (fc.currentIndex < fc.unit.flashcards.lastIndex) {
            val nextIdx = fc.currentIndex + 1
            val nextCard = fc.unit.flashcards[nextIdx]
            _uiState.update {
                it.copy(
                    flashcardSession = fc.copy(
                        currentIndex = nextIdx,
                        isFlipped = false,
                        reviewedIds = fc.reviewedIds + nextCard.id
                    )
                )
            }
        } else {
            soundEngine.playLessonComplete()
            val xp = 10
            val coins = 10
            viewModelScope.launch {
                progressRepository.recordPracticeReward(earnedXp = xp, earnedCoins = coins)
                if (cloudRepo != null && currentUserId != null) {
                    val updated = progressRepository.progressFlow.first()
                    cloudRepo.syncProgressToCloud(updated, currentProfileOrNull(), xpDelta = xp.toLong())
                }
            }
            _uiState.update {
                it.copy(
                    destination = AppDestination.LessonComplete,
                    flashcardSession = null,
                    lastSummary = LessonSummary(
                        lessonId = "",
                        unitId = fc.unit.id,
                        lessonTitle = "${fc.unit.title} • Bilgi Kartları",
                        passed = true,
                        starsEarned = 3,
                        xpEarned = xp,
                        coinsEarned = coins,
                        accuracyPercent = 100,
                        totalQuestions = fc.unit.flashcards.size,
                        correctQuestions = fc.unit.flashcards.size
                    )
                )
            }
        }
    }

    fun previousFlashcard() {
        speechController.stop()
        _uiState.update { state ->
            val fc = state.flashcardSession ?: return@update state
            if (fc.currentIndex <= 0) return@update state
            state.copy(
                flashcardSession = fc.copy(
                    currentIndex = fc.currentIndex - 1,
                    isFlipped = false
                )
            )
        }
    }

    fun exitFlashcards() {
        speechController.stop()
        _uiState.update {
            it.copy(
                destination = AppDestination.MainTabs,
                flashcardSession = null
            )
        }
    }

    fun startUnitMatchPractice(unit: UnitData) {
        val pairs = unit.flashcards.take(4).mapIndexed { index, card ->
            TapMatchPair(
                id = "unit_match_${unit.id}_$index",
                promptWord = card.term,
                matchMeaning = card.partOfSpeech + ": " + card.meaning.substringBefore(".")
            )
        }
        if (pairs.isEmpty()) return
        val practiceLesson = LessonData(
            id = "practice_match_${unit.id}",
            unitId = unit.id,
            order = 0,
            title = "${unit.title} • Eşleştirme",
            description = "Kelimeleri anlamlarıyla eşleştir",
            xpReward = 15,
            coinReward = 15,
            icon = LessonIcon.BOLT,
            exercises = listOf(
                TapMatchExercise(
                    id = "um_${unit.id}",
                    prompt = "Her terime dokun ve doğru anlamıyla eşleştir:",
                    pairs = pairs,
                    explanation = "Kelimeleri anlamlarıyla eşleştirmek hızlı hatırlamayı güçlendirir."
                )
            )
        )
        openLevelWithLoading(
            lesson = practiceLesson,
            unitTitle = unit.title,
            hearts = _uiState.value.progress.hearts.coerceAtLeast(1),
            heartMissProgress = _uiState.value.progress.heartMissProgress,
            isQuickMatch = true
        )
    }

    fun getLessonStatus(lesson: LessonData): LessonNodeStatus {
        val state = _uiState.value
        val completed = state.progress.completedLessonIds
        if (lesson.id in completed) return LessonNodeStatus.COMPLETED

        // Easy learning: Stage 1 of every unit + next stage after any completed stage is immediately open
        if (lesson.order == 1) return LessonNodeStatus.ACTIVE

        val unitLessons = state.course.units
            .firstOrNull { it.id == lesson.unitId }
            ?.lessons
            .orEmpty()
        val idxInUnit = unitLessons.indexOfFirst { it.id == lesson.id }
        if (idxInUnit > 0 && unitLessons[idxInUnit - 1].id in completed) {
            return LessonNodeStatus.ACTIVE
        }

        val orderedLessons = state.course.units.flatMap { it.lessons }
        val firstIncomplete = orderedLessons.firstOrNull { it.id !in completed }
        return if (firstIncomplete?.id == lesson.id) {
            LessonNodeStatus.ACTIVE
        } else {
            LessonNodeStatus.LOCKED
        }
    }

    fun startLesson(lesson: LessonData) {
        val unitTitle = _uiState.value.course.units
            .firstOrNull { it.id == lesson.unitId }
            ?.title ?: _uiState.value.course.languageName
        val currentHearts = _uiState.value.progress.hearts
        val currentMiss = _uiState.value.progress.heartMissProgress
        if (currentHearts <= 0) {
            viewModelScope.launch {
                progressRepository.refillHearts()
                openLevelWithLoading(
                    lesson = lesson,
                    unitTitle = unitTitle,
                    hearts = UserProgress.MAX_HEARTS,
                    heartMissProgress = 0,
                    isQuickMatch = false
                )
            }
        } else {
            openLevelWithLoading(
                lesson = lesson,
                unitTitle = unitTitle,
                hearts = currentHearts,
                heartMissProgress = currentMiss,
                isQuickMatch = false
            )
        }
    }

    private fun openLevelWithLoading(
        lesson: LessonData,
        unitTitle: String,
        hearts: Int,
        heartMissProgress: Int,
        isQuickMatch: Boolean
    ) {
        soundEngine.playLevelStartSound()
        _uiState.update {
            it.copy(
                destination = AppDestination.LevelLoading(
                    lesson = lesson,
                    unitTitle = unitTitle,
                    hearts = hearts,
                    heartMissProgress = heartMissProgress,
                    isQuickMatch = isQuickMatch
                )
            )
        }
    }

    fun confirmLevelLoadingFinished() {
        val loadingDest = _uiState.value.destination as? AppDestination.LevelLoading ?: return
        launchLessonSession(
            lesson = loadingDest.lesson,
            hearts = loadingDest.hearts,
            heartMissProgress = loadingDest.heartMissProgress,
            isQuickMatch = loadingDest.isQuickMatch
        )
    }

    fun cancelLevelLoading() {
        _uiState.update {
            it.copy(destination = AppDestination.MainTabs)
        }
    }

    private fun launchLessonSession(
        lesson: LessonData,
        hearts: Int,
        heartMissProgress: Int,
        isQuickMatch: Boolean
    ) {
        val firstExercise = lesson.exercises.firstOrNull() ?: return
        val session = LessonSessionState(
            lesson = lesson,
            isQuickMatchPractice = isQuickMatch,
            currentIndex = 0,
            heartsRemaining = hearts,
            heartMissProgress = heartMissProgress,
            tapMatchState = buildTapMatchState(firstExercise)
        )
        _uiState.update {
            it.copy(
                destination = AppDestination.LessonPlayer,
                activeSession = session
            )
        }
        autoSpeakIfListening(firstExercise)
    }

    fun exitLesson() {
        speechController.stop()
        _uiState.update {
            it.copy(
                destination = AppDestination.MainTabs,
                activeSession = null
            )
        }
    }

    fun useExerciseHint() {
        val session = _uiState.value.activeSession ?: return
        if (session.feedback != null || session.outOfHearts) return
        soundEngine.playHintSparkle()
        val hasSuperHint = !session.hintRevealedForCurrent && _uiState.value.progress.bonusHintPacks > 0
        if (hasSuperHint) {
            viewModelScope.launch {
                if (progressRepository.consumeBonusHintIfAvailable()) {
                    progressRepository.recordPracticeReward(earnedXp = 10, earnedCoins = 0)
                }
            }
        }
        val bonusSuffix = if (hasSuperHint) " (+10 Süper İpucu XP!)" else ""

        when (val ex = session.currentExercise) {
            is MultipleChoiceExercise -> {
                val wrongIndices = ex.options.indices
                    .filter { it != ex.correctIndex && it !in session.eliminatedChoiceIndices }
                    .shuffled()
                    .take(2)
                    .toSet()
                val nextSelected = if (session.selectedChoiceIndex in wrongIndices) null else session.selectedChoiceIndex
                _uiState.update {
                    it.copy(
                        activeSession = session.copy(
                            selectedChoiceIndex = nextSelected,
                            eliminatedChoiceIndices = session.eliminatedChoiceIndices + wrongIndices,
                            hintRevealedForCurrent = true,
                            hintMessage = "İki yanlış seçenek elendi! İpucu: ${ex.explanation}$bonusSuffix"
                        )
                    )
                }
            }

            is WordBankExercise -> {
                val nextPos = session.selectedWordChips.size
                val updatedChips = if (nextPos < ex.correctSequence.size) {
                    val neededWord = ex.correctSequence[nextPos]
                    val usedIndices = session.selectedWordChips.map { it.bankIndex }.toSet()
                    val candidateIdx = ex.wordBank.indices.firstOrNull { idx ->
                        idx !in usedIndices && ex.wordBank[idx] == neededWord
                    }
                    if (candidateIdx != null) {
                        session.selectedWordChips + WordChipItem(candidateIdx, ex.wordBank[candidateIdx])
                    } else {
                        session.selectedWordChips
                    }
                } else {
                    session.selectedWordChips
                }
                _uiState.update {
                    it.copy(
                        activeSession = session.copy(
                            selectedWordChips = updatedChips,
                            hintRevealedForCurrent = true,
                            hintMessage = "Sıradaki doğru kelime eklendi! (${ex.correctSequence.take(2).joinToString(" ")}...)"
                        )
                    )
                }
            }

            is FillInBlankExercise -> {
                val primary = ex.acceptedAnswers.firstOrNull().orEmpty()
                val prefixLen = (primary.length / 2).coerceAtLeast(2).coerceAtMost(primary.length)
                val starter = primary.take(prefixLen)
                val updatedTyped = if (session.typedAnswer.length < starter.length) starter else session.typedAnswer
                _uiState.update {
                    it.copy(
                        activeSession = session.copy(
                            typedAnswer = updatedTyped,
                            hintRevealedForCurrent = true,
                            hintMessage = "Başlangıç harfleri eklendi: \"$starter...\" • ${ex.hint ?: ex.explanation}"
                        )
                    )
                }
            }

            is ListeningExercise -> {
                speechController.speak(
                    text = ex.audioText,
                    slow = true,
                    languageCode = _uiState.value.course.languageCode,
                    isAuto = false
                )
                if (ex.mode == ListeningMode.CHOICE) {
                    val wrongIndices = ex.options.indices
                        .filter { ex.options[it] != ex.correctAnswer && it !in session.eliminatedChoiceIndices }
                        .shuffled()
                        .take(2)
                        .toSet()
                    val nextSelected = if (session.selectedChoiceIndex in wrongIndices) null else session.selectedChoiceIndex
                    _uiState.update {
                        it.copy(
                            activeSession = session.copy(
                                selectedChoiceIndex = nextSelected,
                                eliminatedChoiceIndices = session.eliminatedChoiceIndices + wrongIndices,
                                hintRevealedForCurrent = true,
                                hintMessage = "Yavaş ses çalındı ve iki yanlış şık elendi!"
                            )
                        )
                    }
                } else {
                    val firstWord = ex.correctAnswer.split(" ").firstOrNull().orEmpty()
                    val updatedTyped = if (session.typedAnswer.isBlank()) firstWord else session.typedAnswer
                    _uiState.update {
                        it.copy(
                            activeSession = session.copy(
                                typedAnswer = updatedTyped,
                                hintRevealedForCurrent = true,
                                hintMessage = "Yavaş ses çalındı! İlk kelime ipucu: \"$firstWord\""
                            )
                        )
                    }
                }
            }

            is TapMatchExercise -> {
                val tm = session.tapMatchState ?: return
                val nextPair = ex.pairs.firstOrNull { it.id !in tm.matchedIds }
                if (nextPair != null) {
                    val newMatched = tm.matchedIds + nextPair.id
                    val allMatched = newMatched.size >= ex.pairs.size
                    val feedback = if (allMatched) {
                        AnswerFeedback(
                            isCorrect = true,
                            correctAnswerText = "",
                            explanation = ex.explanation
                        )
                    } else {
                        null
                    }
                    _uiState.update {
                        it.copy(
                            activeSession = session.copy(
                                tapMatchState = tm.copy(
                                    selectedLeftId = null,
                                    selectedRightId = null,
                                    matchedIds = newMatched
                                ),
                                correctCount = if (allMatched) session.correctCount + 1 else session.correctCount,
                                feedback = feedback,
                                hintRevealedForCurrent = true,
                                hintMessage = "Bir eşleştirme Hoppy tarafından tamamlandı!"
                            )
                        )
                    }
                }
            }
        }
    }

    fun selectMultipleChoice(index: Int) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            if (session.feedback != null || index in session.eliminatedChoiceIndices) return@update state
            soundEngine.playTapPop()
            state.copy(activeSession = session.copy(selectedChoiceIndex = index))
        }
    }

    fun toggleWordBankChip(bankIndex: Int, text: String) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            if (session.feedback != null) return@update state
            soundEngine.playTapPop()
            val current = session.selectedWordChips
            val existing = current.indexOfFirst { it.bankIndex == bankIndex }
            val updated = if (existing >= 0) {
                current.toMutableList().apply { removeAt(existing) }
            } else {
                current + WordChipItem(bankIndex = bankIndex, text = text)
            }
            state.copy(activeSession = session.copy(selectedWordChips = updated))
        }
    }

    fun removeSelectedWordChip(bankIndex: Int) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            if (session.feedback != null) return@update state
            val updated = session.selectedWordChips.filterNot { it.bankIndex == bankIndex }
            state.copy(activeSession = session.copy(selectedWordChips = updated))
        }
    }

    fun updateTypedAnswer(value: String) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            if (session.feedback != null) return@update state
            state.copy(activeSession = session.copy(typedAnswer = value))
        }
    }

    fun selectTapMatchLeft(pairId: String) {
        val state = _uiState.value
        val session = state.activeSession ?: return
        val tm = session.tapMatchState ?: return
        if (session.feedback != null || pairId in tm.matchedIds) return

        val nextLeft = if (tm.selectedLeftId == pairId) null else pairId
        val updatedTm = tm.copy(
            selectedLeftId = nextLeft,
            mismatchLeftId = null,
            mismatchRightId = null
        )
        evaluateTapMatchPairIfReady(session, updatedTm)
    }

    fun selectTapMatchRight(pairId: String) {
        val state = _uiState.value
        val session = state.activeSession ?: return
        val tm = session.tapMatchState ?: return
        if (session.feedback != null || pairId in tm.matchedIds) return

        val nextRight = if (tm.selectedRightId == pairId) null else pairId
        val updatedTm = tm.copy(
            selectedRightId = nextRight,
            mismatchLeftId = null,
            mismatchRightId = null
        )
        evaluateTapMatchPairIfReady(session, updatedTm)
    }

    private fun evaluateTapMatchPairIfReady(
        session: LessonSessionState,
        tm: TapMatchSessionState
    ) {
        val leftId = tm.selectedLeftId
        val rightId = tm.selectedRightId
        val exercise = session.currentExercise as? TapMatchExercise ?: return

        if (leftId == null || rightId == null) {
            _uiState.update {
                it.copy(activeSession = session.copy(tapMatchState = tm))
            }
            return
        }

        if (leftId == rightId) {
            soundEngine.playCorrectChime()
            val newMatched = tm.matchedIds + leftId
            val allMatched = newMatched.size >= exercise.pairs.size
            val newCorrectCount = if (allMatched && !tm.hadMistake) {
                session.correctCount + 1
            } else {
                session.correctCount
            }
            val nextCombo = session.currentCombo + 1
            val nextBest = maxOf(session.bestCombo, nextCombo)
            val feedback = if (allMatched) {
                AnswerFeedback(
                    isCorrect = true,
                    correctAnswerText = "",
                    explanation = exercise.explanation
                )
            } else {
                null
            }
            _uiState.update {
                it.copy(
                    activeSession = session.copy(
                        tapMatchState = tm.copy(
                            selectedLeftId = null,
                            selectedRightId = null,
                            matchedIds = newMatched
                        ),
                        lastTapMatchWarning = null,
                        correctCount = newCorrectCount,
                        currentCombo = nextCombo,
                        bestCombo = nextBest,
                        feedback = feedback
                    )
                )
            }
        } else {
            soundEngine.playErrorBuzz()
            val (nextHearts, nextMiss, lostHeart) = HeartSystemLogic.applyWrongAttempt(
                currentHearts = session.heartsRemaining,
                currentMissProgress = session.heartMissProgress
            )
            viewModelScope.launch {
                progressRepository.updateHearts(nextHearts, nextMiss)
            }

            val warningText = when {
                nextHearts <= 0 -> "2. Hata: Son kalbin de gitti!"
                lostHeart -> "2. Hata: 1 kalp gitti! ($nextHearts/${UserProgress.MAX_HEARTS} kalp kaldı)"
                else -> "1/2 Hata: Kalbin çatladı! Bir hata daha yaparsan 1 kalp gider."
            }

            if (nextHearts <= 0) {
                val feedback = AnswerFeedback(
                    isCorrect = false,
                    correctAnswerText = "Eşleştirme sırasında kalplerin bitti",
                    explanation = exercise.explanation,
                    heartWarningText = warningText
                )
                _uiState.update {
                    it.copy(
                        activeSession = session.copy(
                            heartsRemaining = 0,
                            heartMissProgress = 0,
                            lastWrongLostHeart = true,
                            lastTapMatchWarning = warningText,
                            currentCombo = 0,
                            tapMatchState = tm.copy(
                                selectedLeftId = null,
                                selectedRightId = null,
                                hadMistake = true,
                                mismatchLeftId = leftId,
                                mismatchRightId = rightId
                            ),
                            feedback = feedback,
                            outOfHearts = true
                        )
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        activeSession = session.copy(
                            heartsRemaining = nextHearts,
                            heartMissProgress = nextMiss,
                            lastWrongLostHeart = lostHeart,
                            lastTapMatchWarning = warningText,
                            currentCombo = 0,
                            tapMatchState = tm.copy(
                                selectedLeftId = null,
                                selectedRightId = null,
                                hadMistake = true,
                                mismatchLeftId = leftId,
                                mismatchRightId = rightId
                            )
                        )
                    )
                }
            }
        }
    }

    fun speakText(text: String, slow: Boolean = false, speechRate: Float? = null) {
        val lang = _uiState.value.course.languageCode
        speechController.speak(text, slow = slow, languageCode = lang, speedRate = speechRate)
    }

    fun stopSpeaking() {
        speechController.stop()
    }

    fun checkAnswer() {
        val state = _uiState.value
        val session = state.activeSession ?: return
        if (!session.canSubmitCheck) return

        val (isCorrect, correctDisplay) = evaluateExercise(session)

        val (nextHearts, nextMiss, lostHeart) = if (isCorrect) {
            Triple(session.heartsRemaining, session.heartMissProgress, false)
        } else {
            HeartSystemLogic.applyWrongAttempt(session.heartsRemaining, session.heartMissProgress)
        }

        val newCorrectCount = if (isCorrect) session.correctCount + 1 else session.correctCount
        val nextCombo = if (isCorrect) session.currentCombo + 1 else 0
        val nextBestCombo = maxOf(session.bestCombo, nextCombo)

        if (isCorrect) {
            soundEngine.playCorrectChime()
        } else {
            soundEngine.playErrorBuzz()
            viewModelScope.launch {
                progressRepository.updateHearts(nextHearts, nextMiss)
            }
        }

        val heartWarning = when {
            isCorrect -> null
            nextHearts <= 0 -> "2. Hata: Günlük kalplerin bitti! Yenileyip hemen devam edebilirsin."
            lostHeart -> "2. Hata: -1 Kalp gitti! ($nextHearts/${UserProgress.MAX_HEARTS} kalp kaldı)"
            else -> "1/2 Hata: Kalbin çatladı! Bir hata daha yaparsan 1 kalp gider."
        }

        val feedback = AnswerFeedback(
            isCorrect = isCorrect,
            correctAnswerText = correctDisplay,
            explanation = session.currentExercise.explanation,
            heartWarningText = heartWarning
        )

        _uiState.update {
            it.copy(
                activeSession = session.copy(
                    heartsRemaining = nextHearts,
                    heartMissProgress = nextMiss,
                    lastWrongLostHeart = lostHeart,
                    feedback = feedback,
                    correctCount = newCorrectCount,
                    currentCombo = nextCombo,
                    bestCombo = nextBestCombo,
                    outOfHearts = !isCorrect && nextHearts <= 0
                )
            )
        }
    }

    fun continueAfterFeedback() {
        val state = _uiState.value
        val session = state.activeSession ?: return
        speechController.stop()

        if (session.outOfHearts) {
            val attempted = (session.currentIndex + 1).coerceAtLeast(1)
            val accuracy = ((session.correctCount.toFloat() / attempted) * 100f).roundToInt()
            val effortXp = (session.correctCount * 4).coerceAtLeast(5)
            val effortCoins = (session.correctCount * 2).coerceAtLeast(5)

            soundEngine.playLessonComplete()
            viewModelScope.launch {
                progressRepository.recordPracticeReward(
                    earnedXp = effortXp,
                    earnedCoins = effortCoins,
                    remainingHearts = 0,
                    heartMissProgress = 0
                )
                if (cloudRepo != null && currentUserId != null) {
                    val updated = progressRepository.progressFlow.first()
                    cloudRepo.syncProgressToCloud(updated, currentProfileOrNull(), xpDelta = effortXp.toLong())
                }
            }

            _uiState.update {
                it.copy(
                    destination = AppDestination.LessonComplete,
                    activeSession = null,
                    lastSummary = LessonSummary(
                        lessonId = session.lesson.id,
                        unitId = session.lesson.unitId,
                        lessonTitle = session.lesson.title,
                        passed = false,
                        starsEarned = 0,
                        xpEarned = effortXp,
                        coinsEarned = effortCoins,
                        accuracyPercent = accuracy,
                        totalQuestions = session.totalExercises,
                        correctQuestions = session.correctCount,
                        bestCombo = session.bestCombo
                    )
                )
            }
            return
        }

        if (session.isLastExercise) {
            val total = session.totalExercises.coerceAtLeast(1)
            val accuracy = ((session.correctCount.toFloat() / total) * 100f).roundToInt()
            val stars = when {
                accuracy >= 90 -> 3
                accuracy >= 65 -> 2
                else -> 1
            }
            val comboBonusXp = if (session.bestCombo >= 2) session.bestCombo * 2 else 0
            val bonusXp = (if (stars == 3) 5 else 0) + comboBonusXp
            val baseXp = session.lesson.xpReward + bonusXp
            val hasPotion = state.progress.xpBoostCharges > 0
            val planMultiplier = when {
                hasPotion || state.progress.planTierEnum == PlanTier.PRO -> 2.0
                state.progress.planTierEnum == PlanTier.PLUS -> 1.5
                else -> 1.0
            }
            val xpEarned = (baseXp * planMultiplier).roundToInt()
            val bonusCoins = stars * 5
            val coinsEarned = session.lesson.coinReward + bonusCoins

            soundEngine.playLessonComplete()

            viewModelScope.launch {
                if (hasPotion) {
                    progressRepository.consumeXpBoostIfActive()
                }
                if (session.isQuickMatchPractice) {
                    progressRepository.recordPracticeReward(
                        earnedXp = xpEarned,
                        earnedCoins = coinsEarned,
                        remainingHearts = session.heartsRemaining,
                        heartMissProgress = session.heartMissProgress
                    )
                } else {
                    progressRepository.recordLessonCompletion(
                        lessonId = session.lesson.id,
                        earnedXp = xpEarned,
                        earnedCoins = coinsEarned,
                        stars = stars,
                        remainingHearts = session.heartsRemaining,
                        heartMissProgress = session.heartMissProgress
                    )
                }
                if (cloudRepo != null && currentUserId != null) {
                    val updated = progressRepository.progressFlow.first()
                    cloudRepo.syncProgressToCloud(updated, currentProfileOrNull(), xpDelta = xpEarned.toLong())
                }
            }

            _uiState.update {
                it.copy(
                    destination = AppDestination.LessonComplete,
                    activeSession = null,
                    lastSummary = LessonSummary(
                        lessonId = session.lesson.id,
                        unitId = session.lesson.unitId,
                        lessonTitle = session.lesson.title,
                        passed = true,
                        starsEarned = stars,
                        xpEarned = xpEarned,
                        coinsEarned = coinsEarned,
                        accuracyPercent = accuracy,
                        totalQuestions = session.totalExercises,
                        correctQuestions = session.correctCount,
                        bestCombo = session.bestCombo
                    )
                )
            }
        } else {
            val nextIndex = session.currentIndex + 1
            val nextExercise = session.lesson.exercises.getOrNull(nextIndex) ?: return
            val nextSession = session.copy(
                currentIndex = nextIndex,
                lastWrongLostHeart = false,
                lastTapMatchWarning = null,
                selectedChoiceIndex = null,
                selectedWordChips = emptyList(),
                typedAnswer = "",
                tapMatchState = buildTapMatchState(nextExercise),
                feedback = null,
                hintRevealedForCurrent = false,
                hintMessage = null,
                eliminatedChoiceIndices = emptySet()
            )
            _uiState.update {
                it.copy(activeSession = nextSession)
            }
            autoSpeakIfListening(nextExercise)
        }
    }

    fun refillHeartsAndRetryLastLesson() {
        val summary = _uiState.value.lastSummary
        viewModelScope.launch {
            progressRepository.refillHearts()
            if (cloudRepo != null && currentUserId != null) {
                val updated = progressRepository.progressFlow.first()
                cloudRepo.syncProgressToCloud(updated, currentProfileOrNull(), xpDelta = 0L)
            }
            val lesson = _uiState.value.course.units
                .flatMap { it.lessons }
                .firstOrNull { it.id == summary?.lessonId }
            if (lesson != null) {
                launchLessonSession(
                    lesson = lesson,
                    hearts = UserProgress.MAX_HEARTS,
                    heartMissProgress = 0,
                    isQuickMatch = false
                )
            } else {
                _uiState.update {
                    it.copy(
                        destination = AppDestination.MainTabs,
                        lastSummary = null
                    )
                }
            }
        }
    }

    fun refillHearts() {
        soundEngine.playHintSparkle()
        viewModelScope.launch {
            progressRepository.refillHearts()
            if (cloudRepo != null && currentUserId != null) {
                val updated = progressRepository.progressFlow.first()
                cloudRepo.syncProgressToCloud(updated, currentProfileOrNull(), xpDelta = 0L)
            }
        }
    }

    fun returnToPathFromSummary() {
        _uiState.update {
            it.copy(
                destination = AppDestination.MainTabs,
                activeTab = MainTab.LEARN,
                lastSummary = null
            )
        }
    }

    fun toggleSound() {
        val next = !_uiState.value.progress.soundEnabled
        if (next) soundEngine.playTapPop()
        viewModelScope.launch {
            progressRepository.toggleSound(next)
        }
    }

    private fun buildTapMatchState(exercise: Exercise): TapMatchSessionState? {
        if (exercise !is TapMatchExercise) return null
        return TapMatchSessionState(
            shuffledLeft = exercise.pairs.shuffled(),
            shuffledRight = exercise.pairs.shuffled()
        )
    }

    private fun autoSpeakIfListening(exercise: Exercise) {
        if (exercise is ListeningExercise) {
            speechController.speak(
                text = exercise.audioText,
                slow = false,
                languageCode = _uiState.value.course.languageCode,
                isAuto = true
            )
        }
    }

    private fun evaluateExercise(session: LessonSessionState): Pair<Boolean, String> {
        return when (val ex = session.currentExercise) {
            is MultipleChoiceExercise -> {
                val chosen = session.selectedChoiceIndex
                val correctText = ex.options.getOrNull(ex.correctIndex).orEmpty()
                (chosen == ex.correctIndex) to correctText
            }

            is WordBankExercise -> {
                val chosenNormalized = session.selectedWordChips.map { normalizeSentence(it.text) }
                val expectedNormalized = ex.correctSequence.map { normalizeSentence(it) }
                val correct = chosenNormalized == expectedNormalized
                correct to ex.correctSequence.joinToString(" ")
            }

            is FillInBlankExercise -> {
                val normalized = normalizeAnswer(session.typedAnswer)
                val isMatch = ex.acceptedAnswers.any { normalizeAnswer(it) == normalized }
                isMatch to ex.acceptedAnswers.firstOrNull().orEmpty()
            }

            is ListeningExercise -> {
                when (ex.mode) {
                    ListeningMode.CHOICE -> {
                        val chosenText = session.selectedChoiceIndex?.let { ex.options.getOrNull(it) }
                        val isMatch = chosenText == ex.correctAnswer
                        isMatch to ex.correctAnswer
                    }

                    ListeningMode.TYPE_WHAT_YOU_HEAR -> {
                        val isMatch = normalizeSentence(session.typedAnswer) ==
                            normalizeSentence(ex.correctAnswer)
                        isMatch to ex.correctAnswer
                    }
                }
            }

            is TapMatchExercise -> true to ""
        }
    }

    private fun normalizeAnswer(raw: String): String {
        val pre = raw.trim()
            .replace("İ", "i")
            .replace("I", "i")
            .replace("ı", "i")
            .lowercase(Locale.ENGLISH)
            .replace("’", "'")
            .replace("'", "")
        val decomposed = Normalizer.normalize(pre, Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun normalizeSentence(raw: String): String {
        return normalizeAnswer(raw)
            .replace(Regex("[.,!?¿¡;:]+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    override fun onCleared() {
        super.onCleared()
        speechController.shutdown()
        soundEngine.release()
    }
}
