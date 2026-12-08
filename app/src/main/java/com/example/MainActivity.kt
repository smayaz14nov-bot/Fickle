package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.configureAppCheck
import com.example.auth.signOutUser
import com.example.data.AiQuizRepository
import com.example.data.FicKleRepository
import com.example.data.SampleQuestionBank
import com.example.data.SoundEffectsManager
import com.example.data.ThemePreferences
import com.example.model.AchievementBadge
import com.example.model.CustomQuizDoc
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.QuizQuestion
import com.example.model.QuizStatus
import com.example.model.UserProfile
import com.example.ui.components.FicKleBottomNavBar
import com.example.ui.components.FicKleLoadingView
import com.example.ui.components.FicKleNavRail
import com.example.ui.components.FicKleTopBrandBar
import com.example.ui.components.MainTab
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiGeneratorScreen
import com.example.ui.screens.CreateHubScreen
import com.example.ui.screens.CreatorInitialSeed
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.PlayHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizAnalyticsScreen
import com.example.ui.screens.QuizCreatorWorkspaceScreen
import com.example.ui.screens.QuizPlayScreen
import com.example.ui.screens.QuizResultScreen
import com.example.ui.theme.FicKleTheme
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.QuizGameViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class ActiveScreen {
    MAIN_TABS,
    QUIZ_PLAY,
    QUIZ_RESULT,
    AI_GENERATOR,
    PLAY_ARENA,
    CREATOR_WORKSPACE,
    QUIZ_ANALYTICS,
    ADMIN_DASHBOARD
}

private data class LastQuizConfig(
    val quizId: String,
    val quizTitle: String,
    val categoryId: String,
    val gameMode: GameMode,
    val difficulty: Difficulty,
    val questions: List<QuizQuestion>,
    val roomCode: String? = null,
    val quizCreatorId: String? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Required App Check configuration before setContent, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val initialDeepLinkCode = intent?.data?.lastPathSegment?.takeIf {
            intent?.data?.path?.contains("/quiz/") == true || intent?.data?.host == "quiz"
        }

        setContent {
            val context = LocalContext.current
            val prefs = remember { ThemePreferences(context.applicationContext) }
            val isDarkMode by prefs.isDarkMode.collectAsStateWithLifecycle(initialValue = false)

            FicKleTheme(darkTheme = isDarkMode) {
                FicKleRootApp(initialDeepLinkCode = initialDeepLinkCode)
            }
        }
    }
}

@Composable
private fun FicKleRootApp(initialDeepLinkCode: String? = null) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            FicKleAuthenticatedShell(
                currentUserId = user.uid,
                initialDeepLinkCode = initialDeepLinkCode
            )
        }
    }
}

@Composable
private fun FicKleAuthenticatedShell(
    currentUserId: String,
    initialDeepLinkCode: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val mainViewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = FicKleRepository(db),
                    aiRepository = AiQuizRepository(),
                    themePreferences = ThemePreferences(app),
                    soundEffects = SoundEffectsManager(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val gameViewModel: QuizGameViewModel = viewModel(
        key = "game_$currentUserId",
        factory = viewModelFactory {
            initializer {
                QuizGameViewModel(mainViewModel.soundEffects)
            }
        }
    )

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val historyState by mainViewModel.historyState.collectAsStateWithLifecycle()
    val leaderboardState by mainViewModel.leaderboardState.collectAsStateWithLifecycle()
    val customQuizzesState by mainViewModel.customQuizzesState.collectAsStateWithLifecycle()
    val myQuizzesState by mainViewModel.myQuizzesState.collectAsStateWithLifecycle()
    val creatorAnalyticsMap by mainViewModel.creatorAnalyticsMap.collectAsStateWithLifecycle()
    val categories by mainViewModel.mergedCategories.collectAsStateWithLifecycle()
    val openRooms by mainViewModel.openRoomsState.collectAsStateWithLifecycle()
    val customCategories by mainViewModel.customCategoriesState.collectAsStateWithLifecycle()
    val adminReports by mainViewModel.adminReportsState.collectAsStateWithLifecycle()
    val adminUsers by mainViewModel.adminUsersState.collectAsStateWithLifecycle()
    val isDarkMode by mainViewModel.isDarkMode.collectAsStateWithLifecycle()
    val isSoundEnabled by mainViewModel.isSoundEnabled.collectAsStateWithLifecycle()
    val continuePlayingInfo by mainViewModel.continuePlayingInfo.collectAsStateWithLifecycle()
    val isAdmin by mainViewModel.isAdmin.collectAsStateWithLifecycle()
    val aiState by mainViewModel.aiState.collectAsStateWithLifecycle()
    val autosaveStatus by mainViewModel.autosaveStatus.collectAsStateWithLifecycle()
    val activeRoom by mainViewModel.activeRoom.collectAsStateWithLifecycle()
    val toastMsg by mainViewModel.toastMessage.collectAsStateWithLifecycle()

    val gameState by gameViewModel.state.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var activeScreen by remember { mutableStateOf(ActiveScreen.MAIN_TABS) }
    var lastQuizConfig by remember { mutableStateOf<LastQuizConfig?>(null) }
    var unlockedBadgesForLastRun by remember { mutableStateOf<List<AchievementBadge>>(emptyList()) }
    var persistedRunId by remember { mutableStateOf<String?>(null) }

    var creatorSeed by remember { mutableStateOf(CreatorInitialSeed()) }
    var analyticsQuiz by remember { mutableStateOf<CustomQuizDoc?>(null) }
    var handledDeepLink by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMsg) {
        val msg = toastMsg
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearToast()
        }
    }

    fun launchQuiz(
        quizId: String,
        quizTitle: String,
        categoryId: String,
        gameMode: GameMode,
        difficulty: Difficulty,
        questions: List<QuizQuestion>,
        roomCode: String? = null,
        quizCreatorId: String? = null
    ) {
        val config = LastQuizConfig(quizId, quizTitle, categoryId, gameMode, difficulty, questions, roomCode, quizCreatorId)
        lastQuizConfig = config
        persistedRunId = null
        unlockedBadgesForLastRun = emptyList()
        mainViewModel.markContinuePlaying(quizId, quizTitle, categoryId)
        gameViewModel.startQuiz(
            quizId = quizId,
            quizTitle = quizTitle,
            categoryId = categoryId,
            gameMode = gameMode,
            difficulty = difficulty,
            rawQuestions = questions,
            roomCode = roomCode,
            quizCreatorId = quizCreatorId
        )
        activeScreen = ActiveScreen.QUIZ_PLAY
    }

    fun launchCustomQuizDoc(customDoc: CustomQuizDoc) {
        val qs = customDoc.parsedQuestions()
        if (qs.isNotEmpty()) {
            launchQuiz(
                quizId = customDoc.id,
                quizTitle = customDoc.title,
                categoryId = customDoc.categoryId,
                gameMode = GameMode.QUICK_PLAY,
                difficulty = Difficulty.safeValueOf(customDoc.difficulty),
                questions = qs,
                roomCode = null,
                quizCreatorId = customDoc.creatorId.takeIf { it.isNotBlank() }
            )
        } else {
            mainViewModel.showToast("This quiz has no questions yet.")
        }
    }

    fun openWorkspaceForExisting(doc: CustomQuizDoc) {
        mainViewModel.resetAutosaveStatus()
        creatorSeed = CreatorInitialSeed(
            existingQuizId = doc.id,
            existingShareCode = doc.shareCode.takeIf { it.isNotBlank() },
            title = doc.title,
            description = doc.description,
            coverImageUrl = doc.coverImageUrl.orEmpty(),
            categoryId = doc.categoryId,
            difficulty = Difficulty.safeValueOf(doc.difficulty),
            tagsText = doc.tags.joinToString(", "),
            estimatedDurationMin = doc.estimatedDurationMin.toInt().coerceIn(1, 180),
            visibility = doc.resolvedVisibility,
            status = doc.resolvedStatus,
            language = doc.language.ifBlank { "English" },
            targetAudience = doc.targetAudience.ifBlank { "General" },
            questions = doc.parsedQuestions()
        )
        activeScreen = ActiveScreen.CREATOR_WORKSPACE
    }

    LaunchedEffect(initialDeepLinkCode) {
        if (!handledDeepLink && !initialDeepLinkCode.isNullOrBlank()) {
            handledDeepLink = true
            mainViewModel.openQuizByShareCodeOrLink(initialDeepLinkCode) { doc ->
                launchCustomQuizDoc(doc)
            }
        }
    }

    // Persist results once when game finishes
    LaunchedEffect(gameState.isGameOver) {
        val summary = gameState.resultSummary
        if (gameState.isGameOver && summary != null) {
            val runKey = "${summary.quizId}_${summary.score}_${summary.timeTakenSec}"
            if (persistedRunId != runKey) {
                persistedRunId = runKey
                val currentProfile = (profileState as? UiState.Success)?.data
                val newBadges = if (currentProfile != null) {
                    mainViewModel.computeUnlockedBadgesForRun(currentProfile, summary)
                } else emptyList()
                unlockedBadgesForLastRun = newBadges
                mainViewModel.persistQuizResult(summary, newBadges)
            }
            activeScreen = ActiveScreen.QUIZ_RESULT
        }
    }

    val historyList = (historyState as? UiState.Success)?.data ?: emptyList()
    val leaderboardList = (leaderboardState as? UiState.Success)?.data ?: emptyList()
    val customQuizzesList = (customQuizzesState as? UiState.Success)?.data ?: emptyList()
    val myQuizzesList = (myQuizzesState as? UiState.Success)?.data ?: emptyList()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { rootPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (activeScreen == ActiveScreen.MAIN_TABS) 0.dp else rootPadding.calculateBottomPadding())
        ) {
            when (activeScreen) {
                ActiveScreen.QUIZ_PLAY -> {
                    QuizPlayScreen(
                        state = gameState,
                        onSelectAnswer = { gameViewModel.selectAnswer(it) },
                        onSubmitMultiSelect = { gameViewModel.submitMultiSelectAnswer() },
                        onNextQuestion = { gameViewModel.nextQuestion() },
                        onSkipQuestion = { gameViewModel.skipQuestion() },
                        onUseFiftyFifty = { gameViewModel.useFiftyFifty() },
                        onUseExtraTime = { gameViewModel.useExtraTime() },
                        onUseHint = { gameViewModel.useHint() },
                        onReportQuestion = { q, reason ->
                            mainViewModel.reportQuestion(q, gameState.quizTitle, reason)
                        },
                        onExitQuiz = { activeScreen = ActiveScreen.MAIN_TABS }
                    )
                }

                ActiveScreen.QUIZ_RESULT -> {
                    val summary = gameState.resultSummary
                    if (summary != null) {
                        QuizResultScreen(
                            summary = summary,
                            unlockedBadges = unlockedBadgesForLastRun,
                            activeRoom = activeRoom,
                            onPlayAgain = {
                                lastQuizConfig?.let { cfg ->
                                    launchQuiz(
                                        cfg.quizId, cfg.quizTitle, cfg.categoryId,
                                        cfg.gameMode, cfg.difficulty, cfg.questions,
                                        cfg.roomCode, cfg.quizCreatorId
                                    )
                                } ?: run { activeScreen = ActiveScreen.MAIN_TABS }
                            },
                            onTryAnotherQuiz = {
                                currentTab = MainTab.EXPLORE
                                activeScreen = ActiveScreen.MAIN_TABS
                            },
                            onChallengeFriend = {
                                mainViewModel.createChallengeRoom(
                                    mode = GameMode.FRIEND_CHALLENGE,
                                    categoryId = summary.categoryId,
                                    difficulty = summary.difficulty,
                                    questionCount = 10
                                ) { room ->
                                    mainViewModel.showToast("Created Friend Room: ${room.id}")
                                }
                            },
                            onReturnHome = {
                                currentTab = MainTab.HOME
                                activeScreen = ActiveScreen.MAIN_TABS
                            }
                        )
                    } else {
                        activeScreen = ActiveScreen.MAIN_TABS
                    }
                }

                ActiveScreen.CREATOR_WORKSPACE -> {
                    key(creatorSeed.existingQuizId ?: creatorSeed.title.hashCode()) {
                        QuizCreatorWorkspaceScreen(
                            initialSeed = creatorSeed,
                            categories = categories,
                            autosaveStatus = autosaveStatus,
                            onSaveOrPublish = { existingId, shareCode, title, desc, cover, catId, diff, tags, duration, status, vis, lang, aud, qs, silent, cb ->
                                mainViewModel.saveOrPublishCreatorQuiz(
                                    existingQuizId = existingId,
                                    existingShareCode = shareCode,
                                    title = title,
                                    description = desc,
                                    coverImageUrl = cover,
                                    categoryId = catId,
                                    difficulty = diff,
                                    tags = tags,
                                    estimatedDurationMin = duration,
                                    status = status,
                                    visibility = vis,
                                    language = lang,
                                    targetAudience = aud,
                                    questions = qs,
                                    silentAutosave = silent,
                                    onResult = cb
                                )
                            },
                            onShowMessage = { mainViewModel.showToast(it) },
                            onBack = {
                                currentTab = MainTab.CREATE
                                activeScreen = ActiveScreen.MAIN_TABS
                            }
                        )
                    }
                }

                ActiveScreen.QUIZ_ANALYTICS -> {
                    val target = analyticsQuiz
                    if (target != null) {
                        val liveQuiz = myQuizzesList.firstOrNull { it.id == target.id } ?: target
                        QuizAnalyticsScreen(
                            quiz = liveQuiz,
                            analytics = creatorAnalyticsMap[liveQuiz.id],
                            onEditQuiz = { openWorkspaceForExisting(liveQuiz) },
                            onPlayQuiz = { launchCustomQuizDoc(liveQuiz) },
                            onShowMessage = { mainViewModel.showToast(it) },
                            onBack = {
                                currentTab = MainTab.CREATE
                                activeScreen = ActiveScreen.MAIN_TABS
                            }
                        )
                    } else {
                        activeScreen = ActiveScreen.MAIN_TABS
                    }
                }

                ActiveScreen.PLAY_ARENA -> {
                    val extraCustomQuestions = remember(customQuizzesList) {
                        customQuizzesList.flatMap { it.parsedQuestions() }
                    }
                    PlayHubScreen(
                        categories = categories,
                        openRooms = openRooms,
                        onStartMode = { mode, catId, diff, count ->
                            val qs = when (mode) {
                                GameMode.DAILY_CHALLENGE -> SampleQuestionBank.buildDailyChallengeQuestions(10)
                                GameMode.TIME_ATTACK, GameMode.SURVIVAL -> SampleQuestionBank.buildQuickPlayQuestions(20, extraCustomQuestions)
                                else -> SampleQuestionBank.buildQuestionsForCategory(catId, count, diff, extraCustomQuestions)
                            }
                            launchQuiz("mode_${mode.name.lowercase()}", mode.title, catId, mode, diff, qs, null, null)
                        },
                        onCreateRoom = { mode, catId, diff, count, onCreated ->
                            mainViewModel.createChallengeRoom(mode, catId, diff, count, onCreated)
                        },
                        onJoinRoom = { code, onJoined ->
                            mainViewModel.joinChallengeRoom(code, onJoined)
                        },
                        onStartRoomQuiz = { room ->
                            val qs = room.parsedQuestions()
                            val mode = GameMode.safeValueOf(room.mode)
                            launchQuiz(
                                "room_${room.id}",
                                "${mode.title} (${room.id})",
                                room.categoryId,
                                mode,
                                Difficulty.safeValueOf(room.difficulty),
                                qs,
                                room.id,
                                null
                            )
                        },
                        onOpenAiGenerator = { activeScreen = ActiveScreen.AI_GENERATOR },
                        onShowMessage = { mainViewModel.showToast(it) },
                        onBack = { activeScreen = ActiveScreen.MAIN_TABS }
                    )
                }

                ActiveScreen.AI_GENERATOR -> {
                    AiGeneratorScreen(
                        aiState = aiState,
                        onGenerate = { topic, diff, count, fmt, lang, aud ->
                            mainViewModel.generateAiQuiz(topic, diff, count, fmt, lang, aud)
                        },
                        onReset = { mainViewModel.resetAiGenerator() },
                        onSaveQuiz = { asDraft ->
                            mainViewModel.saveGeneratedAiQuiz(asDraft = asDraft) {
                                currentTab = MainTab.CREATE
                                activeScreen = ActiveScreen.MAIN_TABS
                            }
                        },
                        onEditInWorkspace = { ready ->
                            mainViewModel.resetAutosaveStatus()
                            creatorSeed = CreatorInitialSeed(
                                title = ready.title,
                                description = ready.description,
                                categoryId = "general_knowledge",
                                difficulty = ready.difficulty,
                                tagsText = ready.tags.joinToString(", "),
                                estimatedDurationMin = ready.estimatedDurationMin,
                                status = QuizStatus.DRAFT,
                                language = ready.language,
                                targetAudience = ready.targetAudience,
                                questions = ready.questions
                            )
                            activeScreen = ActiveScreen.CREATOR_WORKSPACE
                        },
                        onPlayGenerated = { title, diff, questions ->
                            launchQuiz(
                                quizId = "ai_${title.hashCode()}",
                                quizTitle = title,
                                categoryId = "general_knowledge",
                                gameMode = GameMode.QUICK_PLAY,
                                difficulty = diff,
                                questions = questions
                            )
                        },
                        onBack = { activeScreen = ActiveScreen.MAIN_TABS }
                    )
                }

                ActiveScreen.ADMIN_DASHBOARD -> {
                    AdminDashboardScreen(
                        users = adminUsers,
                        quizzes = customQuizzesList,
                        categories = customCategories,
                        reports = adminReports,
                        leaderboard = leaderboardList,
                        onCreateQuiz = { title, desc, catId, diff, qs ->
                            mainViewModel.createOfficialQuizAdmin(title, desc, catId, diff, qs)
                        },
                        onDeleteQuiz = { mainViewModel.deleteQuizAdmin(it) },
                        onUpsertCategory = { id, name, desc, iconKey, hex ->
                            mainViewModel.upsertCategoryAdmin(id, name, desc, iconKey, hex)
                        },
                        onDeleteCategory = { mainViewModel.deleteCategoryAdmin(it) },
                        onResolveReport = { id, status -> mainViewModel.resolveReportAdmin(id, status) },
                        onResetLeaderboard = { mainViewModel.resetLeaderboardEntryAdmin(it) },
                        onBack = { activeScreen = ActiveScreen.MAIN_TABS }
                    )
                }

                ActiveScreen.MAIN_TABS -> {
                    when (val pState = profileState) {
                        is UiState.Loading -> {
                            FicKleLoadingView(message = "Loading your FicKle studio...")
                        }

                        is UiState.Error -> {
                            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text("Connection Notice", style = MaterialTheme.typography.headlineMedium)
                                    Text(pState.message, style = MaterialTheme.typography.bodyMedium)
                                    Button(onClick = {
                                        signOutUser(credentialManager, scope)
                                    }) {
                                        Text("Switch Account")
                                    }
                                }
                            }
                        }

                        is UiState.Success -> {
                            val profile: UserProfile = pState.data
                            val extraCustomQuestions = remember(customQuizzesList) {
                                customQuizzesList.flatMap { it.parsedQuestions() }
                            }

                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val isWideScreen = maxWidth >= 600.dp

                                if (isWideScreen) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        FicKleTopBrandBar(
                                            currentTab = currentTab,
                                            onLogoClick = { currentTab = MainTab.HOME }
                                        )
                                        Row(modifier = Modifier.weight(1f).fillMaxSize()) {
                                            FicKleNavRail(
                                                currentTab = currentTab,
                                                onSelectTab = { currentTab = it }
                                            )
                                            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                                MainTabContent(
                                                    currentTab = currentTab,
                                                    profile = profile,
                                                    historyList = historyList,
                                                    leaderboardList = leaderboardList,
                                                    customQuizzesList = customQuizzesList,
                                                    myQuizzesState = myQuizzesState,
                                                    creatorAnalyticsMap = creatorAnalyticsMap,
                                                    categories = categories,
                                                    continuePlayingInfo = continuePlayingInfo,
                                                    isDarkMode = isDarkMode,
                                                    isSoundEnabled = isSoundEnabled,
                                                    isAdmin = isAdmin,
                                                    extraCustomQuestions = extraCustomQuestions,
                                                    mainViewModel = mainViewModel,
                                                    onNavigateTab = { currentTab = it },
                                                    onOpenPlayArena = { activeScreen = ActiveScreen.PLAY_ARENA },
                                                    onOpenAiStudio = { activeScreen = ActiveScreen.AI_GENERATOR },
                                                    onOpenManualCreator = {
                                                        mainViewModel.resetAutosaveStatus()
                                                        creatorSeed = CreatorInitialSeed()
                                                        activeScreen = ActiveScreen.CREATOR_WORKSPACE
                                                    },
                                                    onEditCreatedQuiz = ::openWorkspaceForExisting,
                                                    onOpenAnalytics = { doc ->
                                                        analyticsQuiz = doc
                                                        activeScreen = ActiveScreen.QUIZ_ANALYTICS
                                                    },
                                                    onOpenAdmin = { activeScreen = ActiveScreen.ADMIN_DASHBOARD },
                                                    onLaunchQuiz = ::launchQuiz,
                                                    onLaunchCustomQuiz = ::launchCustomQuizDoc,
                                                    onSignOut = { signOutUser(credentialManager, scope) }
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Scaffold(
                                        containerColor = MaterialTheme.colorScheme.background,
                                        topBar = {
                                            FicKleTopBrandBar(
                                                currentTab = currentTab,
                                                onLogoClick = { currentTab = MainTab.HOME }
                                            )
                                        },
                                        bottomBar = {
                                            FicKleBottomNavBar(
                                                currentTab = currentTab,
                                                onSelectTab = { currentTab = it }
                                            )
                                        }
                                    ) { tabPadding ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(tabPadding)
                                        ) {
                                            MainTabContent(
                                                currentTab = currentTab,
                                                profile = profile,
                                                historyList = historyList,
                                                leaderboardList = leaderboardList,
                                                customQuizzesList = customQuizzesList,
                                                myQuizzesState = myQuizzesState,
                                                creatorAnalyticsMap = creatorAnalyticsMap,
                                                categories = categories,
                                                continuePlayingInfo = continuePlayingInfo,
                                                isDarkMode = isDarkMode,
                                                isSoundEnabled = isSoundEnabled,
                                                isAdmin = isAdmin,
                                                extraCustomQuestions = extraCustomQuestions,
                                                mainViewModel = mainViewModel,
                                                onNavigateTab = { currentTab = it },
                                                onOpenPlayArena = { activeScreen = ActiveScreen.PLAY_ARENA },
                                                onOpenAiStudio = { activeScreen = ActiveScreen.AI_GENERATOR },
                                                onOpenManualCreator = {
                                                    mainViewModel.resetAutosaveStatus()
                                                    creatorSeed = CreatorInitialSeed()
                                                    activeScreen = ActiveScreen.CREATOR_WORKSPACE
                                                },
                                                onEditCreatedQuiz = ::openWorkspaceForExisting,
                                                onOpenAnalytics = { doc ->
                                                    analyticsQuiz = doc
                                                    activeScreen = ActiveScreen.QUIZ_ANALYTICS
                                                },
                                                onOpenAdmin = { activeScreen = ActiveScreen.ADMIN_DASHBOARD },
                                                onLaunchQuiz = ::launchQuiz,
                                                onLaunchCustomQuiz = ::launchCustomQuizDoc,
                                                onSignOut = { signOutUser(credentialManager, scope) }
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

@Composable
private fun MainTabContent(
    currentTab: MainTab,
    profile: UserProfile,
    historyList: List<com.example.model.QuizAttempt>,
    leaderboardList: List<com.example.model.LeaderboardEntry>,
    customQuizzesList: List<CustomQuizDoc>,
    myQuizzesState: UiState<List<CustomQuizDoc>>,
    creatorAnalyticsMap: Map<String, com.example.model.QuizAnalyticsSummary>,
    categories: List<com.example.model.QuizCategory>,
    continuePlayingInfo: Triple<String, String, String>?,
    isDarkMode: Boolean,
    isSoundEnabled: Boolean,
    isAdmin: Boolean,
    extraCustomQuestions: List<QuizQuestion>,
    mainViewModel: MainViewModel,
    onNavigateTab: (MainTab) -> Unit,
    onOpenPlayArena: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onOpenManualCreator: () -> Unit,
    onEditCreatedQuiz: (CustomQuizDoc) -> Unit,
    onOpenAnalytics: (CustomQuizDoc) -> Unit,
    onOpenAdmin: () -> Unit,
    onLaunchQuiz: (String, String, String, GameMode, Difficulty, List<QuizQuestion>, String?, String?) -> Unit,
    onLaunchCustomQuiz: (CustomQuizDoc) -> Unit,
    onSignOut: () -> Unit
) {
    when (currentTab) {
        MainTab.HOME -> {
            val weekly = remember(profile, historyList) {
                mainViewModel.buildWeeklyChallenges(profile, historyList)
            }
            HomeScreen(
                profile = profile,
                history = historyList,
                leaderboard = leaderboardList,
                weeklyChallenges = weekly,
                continuePlayingInfo = continuePlayingInfo,
                isAdmin = isAdmin,
                onStartQuickPlay = {
                    val qs = SampleQuestionBank.buildQuickPlayQuestions(10, extraCustomQuestions)
                    onLaunchQuiz("quick_play", "Quick Play Mix", "general_knowledge", GameMode.QUICK_PLAY, Difficulty.Medium, qs, null, null)
                },
                onStartDailyChallenge = {
                    val qs = SampleQuestionBank.buildDailyChallengeQuestions(10)
                    onLaunchQuiz("daily_${SampleQuestionBank.todayDateKey()}", "Daily Challenge", "general_knowledge", GameMode.DAILY_CHALLENGE, Difficulty.Medium, qs, null, null)
                },
                onClaimDailyReward = { mainViewModel.claimDailyLoginReward() },
                onPlayPack = { pack ->
                    val qs = if (pack.questions.isNotEmpty()) pack.questions else SampleQuestionBank.buildQuestionsForCategory(pack.categoryId, pack.questionCount, pack.difficulty)
                    onLaunchQuiz(pack.id, pack.title, pack.categoryId, GameMode.QUICK_PLAY, pack.difficulty, qs, null, null)
                },
                onResumeQuiz = { qId, qTitle, catId ->
                    val qs = SampleQuestionBank.buildQuestionsForCategory(catId, 10, Difficulty.Medium, extraCustomQuestions)
                    onLaunchQuiz(qId, qTitle, catId, GameMode.QUICK_PLAY, Difficulty.Medium, qs, null, null)
                },
                onOpenPlayArena = onOpenPlayArena,
                onOpenCreateTab = { onNavigateTab(MainTab.CREATE) },
                onOpenAiStudio = onOpenAiStudio,
                onOpenLeaderboard = { onNavigateTab(MainTab.LEADERBOARD) },
                onOpenAdmin = onOpenAdmin
            )
        }

        MainTab.EXPLORE -> {
            ExploreScreen(
                categories = categories,
                customQuizzes = customQuizzesList,
                profile = profile,
                onToggleFavorite = { mainViewModel.toggleFavoriteCategory(it) },
                onStartCategoryQuiz = { cat, diff, count ->
                    val qs = SampleQuestionBank.buildQuestionsForCategory(cat.id, count, diff, extraCustomQuestions)
                    onLaunchQuiz("cat_${cat.id}", cat.name, cat.id, GameMode.QUICK_PLAY, diff, qs, null, null)
                },
                onPlayCustomQuiz = onLaunchCustomQuiz,
                onOpenPlayArena = onOpenPlayArena
            )
        }

        MainTab.CREATE -> {
            CreateHubScreen(
                myQuizzesState = myQuizzesState,
                analyticsMap = creatorAnalyticsMap,
                categories = categories,
                onCreateManual = onOpenManualCreator,
                onOpenAiGenerator = onOpenAiStudio,
                onEditQuiz = onEditCreatedQuiz,
                onPlayOrPreviewQuiz = onLaunchCustomQuiz,
                onOpenAnalytics = onOpenAnalytics,
                onChangeStatus = { doc, status, vis ->
                    mainViewModel.updateQuizLifecycle(doc, status, vis)
                },
                onDeleteQuiz = { mainViewModel.deleteCreatedQuiz(it) },
                onOpenByLinkOrCode = { input ->
                    mainViewModel.openQuizByShareCodeOrLink(input) { doc ->
                        onLaunchCustomQuiz(doc)
                    }
                },
                onShowMessage = { mainViewModel.showToast(it) }
            )
        }

        MainTab.LEADERBOARD -> {
            LeaderboardScreen(
                entries = leaderboardList,
                profile = profile,
                onAddFriend = { mainViewModel.addFriend(it) }
            )
        }

        MainTab.PROFILE -> {
            ProfileScreen(
                profile = profile,
                history = historyList,
                categories = categories,
                isDarkMode = isDarkMode,
                isSoundEnabled = isSoundEnabled,
                isAdmin = isAdmin,
                onToggleDarkMode = { mainViewModel.toggleDarkMode(it) },
                onToggleSound = { mainViewModel.toggleSound(it) },
                onUpdateUsername = { mainViewModel.updateUsername(it) },
                onOpenAdmin = onOpenAdmin,
                onSignOut = onSignOut,
                onShowMessage = { mainViewModel.showToast(it) }
            )
        }
    }
}
