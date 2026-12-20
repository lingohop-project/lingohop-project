package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.configureAppCheck
import com.example.audio.SoundEffectsEngine
import com.example.audio.SpeechController
import com.example.billing.PlayBillingManager
import com.example.network.NetworkStatusMonitor
import com.example.data.CloudSocialRepository
import com.example.data.CourseRegistry
import com.example.data.EnglishPlacementLevel
import com.example.data.PlanTier
import com.example.data.ProgressRepository
import com.example.data.StoreSubscriptionSku
import com.example.data.UserProgress
import com.example.ui.AppDestination
import com.example.ui.CloudUiState
import com.example.ui.HubSubTab
import com.example.ui.LingoViewModel
import com.example.ui.MainTab
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutFromApp
import com.example.ui.components.GamepassCheckoutDialog
import com.example.ui.components.LanguagePickerOverlay
import com.example.ui.components.LingoLiquidGlassHotbar
import com.example.ui.components.LingoLiquidGlassHubSubTabBar
import com.example.ui.components.TactileButton
import com.example.ui.screens.AppStartupLoadingScreen
import com.example.ui.screens.EnglishPlacementScreen
import com.example.ui.screens.FlashcardScreen
import com.example.ui.screens.ForumScreen
import com.example.ui.screens.HelpAndFaqScreen
import com.example.ui.screens.HomePathScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LegalConsentScreen
import com.example.ui.screens.LegalPoliciesDialog
import com.example.ui.screens.LessonCompleteScreen
import com.example.ui.screens.LessonPlayerScreen
import com.example.ui.screens.LevelLoadingScreen
import com.example.ui.screens.MascotScreen
import com.example.ui.screens.OnboardingRegistrationScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.TeamGamesScreen
import com.example.ui.screens.TeamsScreen
import com.example.ui.screens.TutorialScreen
import com.example.ui.screens.WelcomeGreetingScreen
import com.example.ui.theme.LingoHopTheme
import com.example.ui.theme.LocalLingoColors
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            LingoHopTheme {
                val scope = rememberCoroutineScope()
                val progressRepo = remember(applicationContext) { ProgressRepository(applicationContext) }
                androidx.compose.runtime.LaunchedEffect(progressRepo) {
                    progressRepo.ensureSchemaMigrated()
                }
                val legalConsentState by progressRepo.legalConsentFlow.collectAsStateWithLifecycle(initialValue = null)
                val placementChosenState by progressRepo.placementChosenFlow.collectAsStateWithLifecycle(initialValue = null)
                var startupSplashDone by remember { mutableStateOf(false) }

                if (!startupSplashDone) {
                    val splashSoundEngine = remember { SoundEffectsEngine() }
                    DisposableEffect(splashSoundEngine) {
                        onDispose { splashSoundEngine.release() }
                    }
                    AppStartupLoadingScreen(
                        soundEngine = splashSoundEngine,
                        onFinished = { startupSplashDone = true }
                    )
                } else {
                    when (legalConsentState) {
                        null -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.background),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(32.dp))
                            }
                        }

                        false -> {
                            LegalConsentScreen(
                                onAcceptAndContinue = {
                                    scope.launch {
                                        progressRepo.acceptLegalConsent()
                                    }
                                }
                            )
                        }

                        true -> {
                            when (placementChosenState) {
                                null -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.background),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                                    }
                                }

                                false -> {
                                    var showPlacementQuiz by remember { mutableStateOf(false) }
                                    if (!showPlacementQuiz) {
                                        WelcomeGreetingScreen(
                                            onStartQuiz = { showPlacementQuiz = true }
                                        )
                                    } else {
                                        EnglishPlacementScreen(
                                            initialLevel = EnglishPlacementLevel.STARTER,
                                            allowDismiss = false,
                                            onConfirmLevel = { level ->
                                                scope.launch {
                                                    val preCompleted = EnglishPlacementLevel.preCompletedLessonIds(
                                                        CourseRegistry.getCourse("en"),
                                                        level
                                                    )
                                                    progressRepo.saveEnglishPlacement(level, preCompleted)
                                                }
                                            },
                                            onDismiss = { showPlacementQuiz = false }
                                        )
                                    }
                                }

                                true -> {
                                    val authFlow = remember { Firebase.auth.authStateFlow() }
                                    val currentUser by authFlow.collectAsStateWithLifecycle(
                                        initialValue = Firebase.auth.currentUser
                                    )
                                    val isGuestMode by progressRepo.guestModeFlow.collectAsStateWithLifecycle(
                                        initialValue = false
                                    )
                                    val progressSnapshot by progressRepo.progressFlow.collectAsStateWithLifecycle(
                                        initialValue = UserProgress()
                                    )

                                    val user = currentUser
                                    if (user == null && !isGuestMode) {
                                        AuthScreen(
                                            initialCourseCode = progressSnapshot.selectedLanguageCode,
                                            onSelectCourseLanguage = { code ->
                                                scope.launch { progressRepo.setSelectedCourseLanguage(code) }
                                            },
                                            onStartGuestMode = {
                                                scope.launch { progressRepo.setGuestMode(true) }
                                            },
                                            onAuthSuccess = {
                                                scope.launch { progressRepo.setGuestMode(false) }
                                            }
                                        )
                                    } else {
                                        key(user?.uid ?: "guest") {
                                            MainAppExperience(
                                                user = user,
                                                isGuestMode = user == null && isGuestMode,
                                                onRequestSignIn = {
                                                    scope.launch { progressRepo.setGuestMode(false) }
                                                }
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
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
private fun MainAppExperience(
    user: FirebaseUser?,
    isGuestMode: Boolean,
    onRequestSignIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val lingoColors = LocalLingoColors.current

    val viewModel: LingoViewModel = viewModel(
        key = user?.uid ?: "guest",
        factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                val cloudRepo = if (user != null) {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    CloudSocialRepository(FirebaseFirestore.getInstance(databaseId))
                } else {
                    null
                }
                LingoViewModel(
                    progressRepository = ProgressRepository(app),
                    cloudRepo = cloudRepo,
                    soundEngine = SoundEffectsEngine(),
                    speechController = SpeechController(app),
                    currentUserId = user?.uid
                )
            }
        }
    )

    val playBillingManager = remember(context, viewModel) {
        PlayBillingManager(context) { skuId, purchaseToken, orderId ->
            viewModel.onPlayPurchaseVerified(skuId, purchaseToken, orderId)
        }
    }
    DisposableEffect(playBillingManager) {
        playBillingManager.startConnection()
        onDispose {
            playBillingManager.endConnection()
        }
    }
    val isOnline by remember(context) {
        NetworkStatusMonitor.observeOnlineStatus(context)
    }.collectAsStateWithLifecycle(initialValue = true)
    val billingState by playBillingManager.billingState.collectAsStateWithLifecycle()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val publicTeamsState by viewModel.publicTeamsState.collectAsStateWithLifecycle()
    val teamMembersState by viewModel.teamMembersState.collectAsStateWithLifecycle()
    val forumPostsState by viewModel.forumPostsState.collectAsStateWithLifecycle()

    if (uiState.showGamepassCheckout) {
        GamepassCheckoutDialog(
            uiLangCode = uiState.progress.appUiLanguage,
            isBusy = uiState.isSocialBusy,
            billingState = billingState,
            selectedSku = StoreSubscriptionSku.PRO_GAMEPASS,
            onDismiss = {
                playBillingManager.clearNotices()
                viewModel.closeGamepassCheckout()
            },
            onLaunchGooglePlayBilling = { activity, sku ->
                playBillingManager.launchSubscriptionPurchase(activity, sku)
            }
        )
    }

    if (uiState.showLegalSheet) {
        LegalPoliciesDialog(onDismiss = viewModel::closeLegalSheet)
    }

    val pickerBlurRadius by animateDpAsState(
        targetValue = if (uiState.showLanguagePicker) 22.dp else 0.dp,
        animationSpec = tween(durationMillis = 240),
        label = "language_picker_blur"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = pickerBlurRadius)
        ) {
    if (uiState.showPlacementDialog) {
        EnglishPlacementScreen(
            initialLevel = EnglishPlacementLevel.fromCode(uiState.progress.englishPlacementLevel),
            allowDismiss = true,
            onConfirmLevel = viewModel::updateEnglishPlacement,
            onDismiss = viewModel::closePlacementDialog
        )
    } else when (val dest = uiState.destination) {
        is AppDestination.Flashcards -> {
            val fcSession = uiState.flashcardSession
            if (fcSession != null) {
                FlashcardScreen(
                    session = fcSession,
                    onFlipCard = viewModel::flipFlashcard,
                    onSpeak = viewModel::speakText,
                    onPrevious = viewModel::previousFlashcard,
                    onNextOrFinish = viewModel::nextFlashcard,
                    onExit = viewModel::exitFlashcards
                )
            }
        }

        is AppDestination.LevelLoading -> {
            LevelLoadingScreen(
                lesson = dest.lesson,
                unitTitle = dest.unitTitle,
                onReadyToEnter = viewModel::confirmLevelLoadingFinished,
                onCancel = viewModel::cancelLevelLoading
            )
        }

        AppDestination.LessonPlayer -> {
            val session = uiState.activeSession
            if (session != null) {
                LessonPlayerScreen(
                    session = session,
                    uiStrings = uiState.courseUiStrings,
                    isSpeaking = uiState.isSpeaking,
                    onExitLesson = viewModel::exitLesson,
                    onSelectChoice = viewModel::selectMultipleChoice,
                    onToggleWordBankChip = viewModel::toggleWordBankChip,
                    onRemoveSelectedChip = viewModel::removeSelectedWordChip,
                    onUpdateTypedAnswer = viewModel::updateTypedAnswer,
                    onSelectTapMatchLeft = viewModel::selectTapMatchLeft,
                    onSelectTapMatchRight = viewModel::selectTapMatchRight,
                    onSpeakText = viewModel::speakText,
                    onUseHint = viewModel::useExerciseHint,
                    onCheckAnswer = viewModel::checkAnswer,
                    onContinue = viewModel::continueAfterFeedback
                )
            }
        }

        AppDestination.LessonComplete -> {
            val summary = uiState.lastSummary
            if (summary != null) {
                LessonCompleteScreen(
                    summary = summary,
                    uiStrings = uiState.courseUiStrings,
                    onRefillAndRetry = viewModel::refillHeartsAndRetryLastLesson,
                    onBackToStages = viewModel::returnToPathFromSummary
                )
            }
        }

        AppDestination.TeamGames -> {
            val profile = (profileState as? CloudUiState.Success)?.data
            val teams = (publicTeamsState as? CloudUiState.Success)?.data.orEmpty()
            val activeTeam = profile?.teamId
                ?.takeIf { it.isNotBlank() }
                ?.let { tid -> teams.firstOrNull { it.id == tid } }

            TeamGamesScreen(
                team = activeTeam,
                course = uiState.course,
                isUserPro = profile != null && PlanTier.fromRaw(profile.planTier) == PlanTier.PRO,
                uiLangCode = uiState.progress.appUiLanguage,
                onScoreClubPoints = viewModel::recordClubGamePoints,
                onViewClubsLeaderboard = viewModel::openClubsLeaderboard,
                onExit = viewModel::exitTeamGames
            )
        }

        AppDestination.MainTabs -> {
            when (val pState = profileState) {
                CloudUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(36.dp))
                            Text(
                                text = "LingoHop profilin senkronize ediliyor...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is CloudUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, lingoColors.wrongBorder),
                            modifier = Modifier.widthIn(max = 460.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Bağlantı Sorunu",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = lingoColors.wrongText
                                )
                                Text(
                                    text = pState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                TactileButton(
                                    onClick = {
                                        if (isGuestMode) {
                                            onRequestSignIn()
                                        } else {
                                            signOutFromApp(credentialManager, scope)
                                        }
                                    },
                                    fillWidth = true,
                                    containerColor = lingoColors.coral,
                                    shadowColor = lingoColors.coralDark
                                ) {
                                    Text(uiState.appStrings.signOutCta)
                                }
                            }
                        }
                    }
                }

                is CloudUiState.Success -> {
                    val profile = pState.data
                    if (!isGuestMode && user != null && (profile == null || !profile.onboardingDone || uiState.onboardingCelebrationActive)) {
                        OnboardingRegistrationScreen(
                            initialEmail = user.email.orEmpty(),
                            initialDisplayName = user.displayName.orEmpty(),
                            isSaving = uiState.isSavingProfile,
                            errorMessage = uiState.onboardingError,
                            formCompletedSuccess = uiState.onboardingCelebrationActive,
                            onSubmitProfile = viewModel::submitOnboardingProfile,
                            onCelebrationFinished = viewModel::onOnboardingCelebrationFinished
                        )
                    } else if (!isGuestMode && user != null && profile != null && (!profile.tutorialDone || uiState.replayTutorialActive)) {
                        BackHandler(enabled = uiState.replayTutorialActive) {
                            viewModel.completeTutorial()
                        }
                        TutorialScreen(
                            nickname = profile.nickname.ifBlank { profile.firstName },
                            uiLangCode = uiState.progress.appUiLanguage,
                            appStrings = uiState.appStrings,
                            onFinishTutorial = viewModel::completeTutorial
                        )
                    } else if (isGuestMode && uiState.replayTutorialActive) {
                        BackHandler { viewModel.completeTutorial() }
                        TutorialScreen(
                            nickname = "Misafir",
                            uiLangCode = uiState.progress.appUiLanguage,
                            appStrings = uiState.appStrings,
                            onFinishTutorial = viewModel::completeTutorial
                        )
                    } else {
                        BackHandler(enabled = uiState.activeTab != MainTab.LEARN) {
                            if (uiState.activeTab == MainTab.HUB && uiState.activeHubSubTab != HubSubTab.TEAMS) {
                                viewModel.selectHubSubTab(HubSubTab.TEAMS)
                            } else {
                                viewModel.selectTab(MainTab.LEARN)
                            }
                        }

                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            bottomBar = {
                                LingoLiquidGlassHotbar(
                                    activeTab = uiState.activeTab,
                                    appStrings = uiState.appStrings,
                                    onSelectTab = viewModel::selectTab
                                )
                            }
                        ) { innerPadding ->
                            val contentMod = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)

                            when (uiState.activeTab) {
                                MainTab.LEARN -> {
                                    HomePathScreen(
                                        course = uiState.course,
                                        courseUiStrings = uiState.courseUiStrings,
                                        progress = uiState.progress,
                                        appStrings = uiState.appStrings,
                                        nickname = profile?.nickname?.ifBlank { profile.firstName } ?: "Misafir",
                                        planTier = if (profile != null) PlanTier.fromRaw(profile.planTier) else uiState.progress.planTierEnum,
                                        isGuestMode = isGuestMode,
                                        isOffline = !isOnline,
                                        getLessonStatus = viewModel::getLessonStatus,
                                        onStartStage = viewModel::startLesson,
                                        onOpenFlashcards = viewModel::openUnitFlashcards,
                                        onOpenWordMatch = viewModel::startUnitMatchPractice,
                                        onRefillHearts = viewModel::refillHearts,
                                        onToggleSound = viewModel::toggleSound,
                                        onOpenLanguagePicker = viewModel::openLanguagePicker,
                                        onOpenStore = viewModel::openStoreTab,
                                        onOpenGames = viewModel::openTeamGames,
                                        onOpenQuests = viewModel::openQuestsTab,
                                        onOpenPlacementPicker = viewModel::openPlacementDialog,
                                        modifier = contentMod
                                    )
                                }

                                MainTab.QUESTS -> {
                                    QuestsScreen(
                                        progress = uiState.progress,
                                        course = uiState.course,
                                        uiLangCode = uiState.progress.appUiLanguage,
                                        statusMessage = uiState.socialStatusMessage,
                                        onStartDailyBlitz = viewModel::startDailyBlitzChallenge,
                                        onClaimDailyQuest = viewModel::claimDailyQuest,
                                        onClaimMilestone = viewModel::claimMilestoneQuest,
                                        onOpenStore = viewModel::openStoreTab,
                                        modifier = contentMod
                                    )
                                }

                                MainTab.MASCOT -> {
                                    MascotScreen(
                                        course = uiState.course,
                                        progress = uiState.progress,
                                        profile = profile,
                                        uiLangCode = uiState.progress.appUiLanguage,
                                        mascotMood = uiState.mascotMood,
                                        mascotReactionNote = uiState.mascotReactionNote,
                                        chatMessages = uiState.mascotChatMessages,
                                        chatState = uiState.mascotChatState,
                                        privateMessages = uiState.privateLessonMessages,
                                        privateState = uiState.privateLessonState,
                                        selectedTrack = uiState.selectedTutorTrack,
                                        billingState = billingState,
                                        isSocialBusy = uiState.isSocialBusy,
                                        isSpeaking = uiState.isSpeaking,
                                        speechAmplitude = uiState.speechAmplitude,
                                        isHumanVoiceActive = uiState.isHumanVoiceActive,
                                        selectedVoicePersona = uiState.selectedVoicePersona,
                                        onPlayCallRing = viewModel::playCallRing,
                                        onInteractMascot = viewModel::interactWithMascot,
                                        onEquipAccessory = viewModel::equipMascotAccessory,
                                        onSpeakText = { text, rate -> viewModel.speakText(text, false, rate) },
                                        onStopSpeaking = viewModel::stopSpeaking,
                                        onSendChatMessage = viewModel::sendMascotChatMessage,
                                        onClearChat = viewModel::clearMascotChat,
                                        onSelectTutorTrack = viewModel::selectTutorTrack,
                                        onSelectVoicePersona = viewModel::selectVoicePersona,
                                        onSendPrivateLessonMessage = viewModel::sendPrivateLessonMessage,
                                        onClearPrivateLesson = viewModel::clearPrivateLessonChat,
                                        onPurchasePrivateLessons = { activity ->
                                            playBillingManager.launchSubscriptionPurchase(
                                                activity,
                                                StoreSubscriptionSku.PRIVATE_LESSONS
                                            )
                                        },
                                        onOpenStore = viewModel::openStoreTab,
                                        modifier = contentMod
                                    )
                                }

                                MainTab.STORE -> {
                                    StoreScreen(
                                        progress = uiState.progress,
                                        profile = profile,
                                        appStrings = uiState.appStrings,
                                        uiLangCode = uiState.progress.appUiLanguage,
                                        isGuestMode = isGuestMode,
                                        billingState = billingState,
                                        isSocialBusy = uiState.isSocialBusy,
                                        statusMessage = uiState.socialStatusMessage,
                                        errorMessage = uiState.socialErrorMessage,
                                        onBuyCoinItem = viewModel::buyStoreCoinItem,
                                        onPurchaseSubscription = { activity, sku ->
                                            playBillingManager.launchSubscriptionPurchase(activity, sku)
                                        },
                                        onEquipAccessory = viewModel::equipMascotAccessory,
                                        onOpenMascot = viewModel::openMascotTab,
                                        onCancelPro = viewModel::cancelProSubscription,
                                        onClearBanner = {
                                            playBillingManager.clearNotices()
                                            viewModel.clearSocialBanner()
                                        },
                                        modifier = contentMod
                                    )
                                }

                                MainTab.HUB -> {
                                    Column(modifier = contentMod) {
                                        LingoLiquidGlassHubSubTabBar(
                                            selectedSubTab = uiState.activeHubSubTab,
                                            appStrings = uiState.appStrings,
                                            onSelectSubTab = viewModel::selectHubSubTab
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .consumeWindowInsets(WindowInsets.statusBars)
                                        ) {
                                            when (uiState.activeHubSubTab) {
                                                HubSubTab.TEAMS -> {
                                                    TeamsScreen(
                                                        profile = profile,
                                                        appStrings = uiState.appStrings,
                                                        publicTeamsState = publicTeamsState,
                                                        teamMembersState = teamMembersState,
                                                        isGuestMode = isGuestMode,
                                                        isBusy = uiState.isSocialBusy,
                                                        statusMessage = uiState.socialStatusMessage,
                                                        errorMessage = uiState.socialErrorMessage,
                                                        onCreateTeam = viewModel::createTeam,
                                                        onJoinTeam = viewModel::joinTeam,
                                                        onJoinByCode = viewModel::joinTeamByCode,
                                                        onLeaveTeam = viewModel::leaveTeam,
                                                        onOpenGamepass = viewModel::openStoreTab,
                                                        onPlayClubGames = viewModel::openTeamGames,
                                                        onClearBanner = viewModel::clearSocialBanner,
                                                        onSignInToUnlock = onRequestSignIn,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }

                                                HubSubTab.LEADERBOARD -> {
                                                    LeaderboardScreen(
                                                        currentUserId = user?.uid.orEmpty(),
                                                        currentTeamId = profile?.teamId.orEmpty(),
                                                        appStrings = uiState.appStrings,
                                                        clubsMode = uiState.leaderboardClubsMode,
                                                        onToggleMode = viewModel::setLeaderboardClubsMode,
                                                        leaderboardState = leaderboardState,
                                                        publicTeamsState = publicTeamsState,
                                                        isGuestMode = isGuestMode,
                                                        localXp = uiState.progress.totalXp,
                                                        localStreak = uiState.progress.dailyStreak,
                                                        onSignInToUnlock = onRequestSignIn,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }

                                                HubSubTab.FORUM -> {
                                                    ForumScreen(
                                                        currentUserId = user?.uid.orEmpty(),
                                                        uiLangCode = uiState.progress.appUiLanguage,
                                                        forumState = forumPostsState,
                                                        isGuestMode = isGuestMode,
                                                        isBusy = uiState.isSocialBusy,
                                                        statusMessage = uiState.socialStatusMessage,
                                                        errorMessage = uiState.socialErrorMessage,
                                                        onCreatePost = viewModel::createForumPost,
                                                        onToggleUpvote = viewModel::toggleForumUpvote,
                                                        onDeletePost = viewModel::deleteForumPost,
                                                        onClearBanner = viewModel::clearSocialBanner,
                                                        onSignInToUnlock = onRequestSignIn,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }

                                                HubSubTab.HELP -> {
                                                    HelpAndFaqScreen(
                                                        geminiMessages = uiState.geminiMessages,
                                                        geminiHelpState = uiState.geminiHelpState,
                                                        onSendGeminiMessage = viewModel::sendGeminiHelpMessage,
                                                        onClearGeminiChat = viewModel::clearGeminiChat,
                                                        onOpenLegalSheet = viewModel::openLegalSheet,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }

                                                HubSubTab.PROFILE -> {
                                                    ProfileScreen(
                                                        profile = profile,
                                                        progress = uiState.progress,
                                                        appStrings = uiState.appStrings,
                                                        currentCourse = uiState.course,
                                                        currentUiLangCode = uiState.progress.appUiLanguage,
                                                        isGuestMode = isGuestMode,
                                                        isBusy = uiState.isSocialBusy,
                                                        statusMessage = uiState.socialStatusMessage,
                                                        errorMessage = uiState.socialErrorMessage,
                                                        onOpenLanguagePicker = viewModel::openLanguagePicker,
                                                        onOpenPlacementPicker = viewModel::openPlacementDialog,
                                                        onOpenGamepass = viewModel::openStoreTab,
                                                        onCancelPro = viewModel::cancelProSubscription,
                                                        onOpenHelpFaq = { viewModel.selectHubSubTab(HubSubTab.HELP) },
                                                        onOpenLegalSheet = viewModel::openLegalSheet,
                                                        onReplayTutorial = viewModel::replayTutorial,
                                                        onSaveProfilePersonality = viewModel::updateProfilePersonality,
                                                        onRedeemSecretCode = viewModel::redeemSecretCode,
                                                        onSignInToAccount = onRequestSignIn,
                                                        onDeleteAccount = {
                                                            viewModel.deleteCurrentAccount {
                                                                signOutFromApp(credentialManager, scope)
                                                            }
                                                        },
                                                        onSignOut = { signOutFromApp(credentialManager, scope) },
                                                        modifier = Modifier.fillMaxSize()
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
        }
    }
        } // end blurred content Box

        AnimatedVisibility(
            visible = uiState.showLanguagePicker,
            enter = fadeIn(animationSpec = tween(220)) + scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(
                    dampingRatio = 0.80f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
            exit = fadeOut(animationSpec = tween(180)) + scaleOut(
                targetScale = 0.95f,
                animationSpec = tween(180)
            )
        ) {
            LanguagePickerOverlay(
                selectedCourseCode = uiState.course.languageCode,
                selectedUiCode = uiState.progress.appUiLanguage,
                appStrings = uiState.appStrings,
                onSelectCourseLanguage = viewModel::selectCourseLanguage,
                onSelectAppUiLanguage = viewModel::selectAppUiLanguage,
                onDismiss = viewModel::closeLanguagePicker
            )
        }
    } // end root overlay Box
}

