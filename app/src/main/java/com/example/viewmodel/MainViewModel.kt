package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiQuizRepository
import com.example.data.FicKleRepository
import com.example.data.SampleQuestionBank
import com.example.data.SoundEffectsManager
import com.example.data.ThemePreferences
import com.example.model.AchievementBadge
import com.example.model.CategoryConfig
import com.example.model.ChallengeRoom
import com.example.model.CreatorQuestionFormat
import com.example.model.CustomQuizDoc
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.LeaderboardEntry
import com.example.model.QuestionAnalyticsItem
import com.example.model.QuizAnalyticsAttempt
import com.example.model.QuizAnalyticsSummary
import com.example.model.QuizAttempt
import com.example.model.QuizCategory
import com.example.model.QuizQuestion
import com.example.model.QuizResultSummary
import com.example.model.QuizStatus
import com.example.model.QuizVisibility
import com.example.model.ReportedQuestion
import com.example.model.UserProfile
import com.example.model.WeeklyChallenge
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiGeneratorUiState {
    data object Idle : AiGeneratorUiState
    data object Loading : AiGeneratorUiState
    data class Ready(
        val topic: String,
        val title: String,
        val description: String,
        val tags: List<String>,
        val estimatedDurationMin: Int,
        val difficulty: Difficulty,
        val format: CreatorQuestionFormat,
        val language: String,
        val targetAudience: String,
        val questions: List<QuizQuestion>
    ) : AiGeneratorUiState
    data class Error(val message: String) : AiGeneratorUiState
}

enum class AutosaveStatus(val label: String) {
    IDLE("Ready"),
    SAVING("Autosaving..."),
    SAVED("Draft saved"),
    ERROR("Save pending")
}

class MainViewModel(
    private val repository: FicKleRepository,
    private val aiRepository: AiQuizRepository,
    private val themePreferences: ThemePreferences,
    val soundEffects: SoundEffectsManager,
    private val currentUserId: String
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(repository.isCurrentUserBootstrappedAdmin())
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _aiState = MutableStateFlow<AiGeneratorUiState>(AiGeneratorUiState.Idle)
    val aiState: StateFlow<AiGeneratorUiState> = _aiState.asStateFlow()

    private val _autosaveStatus = MutableStateFlow(AutosaveStatus.IDLE)
    val autosaveStatus: StateFlow<AutosaveStatus> = _autosaveStatus.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _activeRoom = MutableStateFlow<ChallengeRoom?>(null)
    val activeRoom: StateFlow<ChallengeRoom?> = _activeRoom.asStateFlow()
    private var roomObserverJob: Job? = null

    val isDarkMode: StateFlow<Boolean> = themePreferences.isDarkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val isSoundEnabled: StateFlow<Boolean> = themePreferences.isSoundEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val continuePlayingInfo: StateFlow<Triple<String, String, String>?> = themePreferences.continuePlayingInfo
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            if (profile != null) UiState.Success(profile) else UiState.Loading
        }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing profile", root)
            emit(UiState.Error(root.message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val historyState: StateFlow<UiState<List<QuizAttempt>>> = repository.observeQuizHistory(currentUserId)
        .map<List<QuizAttempt>, UiState<List<QuizAttempt>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing history", root)
            emit(UiState.Error(root.message ?: "Failed to load quiz history"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observeLeaderboard(currentUserId)
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing leaderboard", root)
            emit(UiState.Error(root.message ?: "Failed to load leaderboard"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val customQuizzesState: StateFlow<UiState<List<CustomQuizDoc>>> = repository.observePublishedQuizzes(currentUserId)
        .map<List<CustomQuizDoc>, UiState<List<CustomQuizDoc>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing custom quizzes", root)
            emit(UiState.Error(root.message ?: "Failed to load quizzes"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val myQuizzesState: StateFlow<UiState<List<CustomQuizDoc>>> = repository.observeMyCreatedQuizzes(currentUserId)
        .map<List<CustomQuizDoc>, UiState<List<CustomQuizDoc>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing my quizzes", root)
            emit(UiState.Error(root.message ?: "Failed to load your quizzes"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val rawCreatorAttempts: StateFlow<List<QuizAnalyticsAttempt>> =
        repository.observeAnalyticsAttemptsForCreator(currentUserId)
            .catch { error ->
                unwrapFirestoreError(error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val creatorAnalyticsMap: StateFlow<Map<String, QuizAnalyticsSummary>> = combine(
        myQuizzesState,
        rawCreatorAttempts
    ) { myQuizzesUi, attempts ->
        val quizzes = (myQuizzesUi as? UiState.Success)?.data ?: emptyList()
        computeAnalyticsMap(quizzes, attempts)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val openRoomsState: StateFlow<List<ChallengeRoom>> = repository.observeOpenChallengeRooms(currentUserId)
        .catch { error ->
            unwrapFirestoreError(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customCategoriesState: StateFlow<List<CategoryConfig>> = repository.observeActiveCategories(currentUserId)
        .catch { error ->
            unwrapFirestoreError(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val mergedCategories: StateFlow<List<QuizCategory>> = combine(
        customCategoriesState,
        customQuizzesState
    ) { remoteCats, quizzesUi ->
        val extraQuizzes = (quizzesUi as? UiState.Success)?.data ?: emptyList()
        val builtIn = SampleQuestionBank.categories.map { cat ->
            val extraCount = extraQuizzes.count { it.categoryId == cat.id }
            cat.copy(quizCount = cat.quizCount + extraCount)
        }
        val mappedRemote = remoteCats.mapNotNull { cfg ->
            if (builtIn.any { it.id == cfg.id }) null
            else {
                val parsedHex = runCatching {
                    java.lang.Long.parseLong(cfg.accentHex.removePrefix("#"), 16) or 0xFF000000L
                }.getOrDefault(0xFF7386B8L)
                val extraCount = extraQuizzes.count { it.categoryId == cfg.id }
                QuizCategory(
                    id = cfg.id,
                    name = cfg.name,
                    description = cfg.description,
                    iconKey = cfg.iconKey,
                    accentColorHex = parsedHex,
                    quizCount = maxOf(1, extraCount)
                )
            }
        }
        builtIn + mappedRemote
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SampleQuestionBank.categories)

    val adminReportsState: StateFlow<List<ReportedQuestion>> = repository.observeAllReportsAdmin(currentUserId)
        .catch { error ->
            unwrapFirestoreError(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminUsersState: StateFlow<List<UserProfile>> = repository.observeAllUsersAdmin(currentUserId)
        .catch { error ->
            unwrapFirestoreError(error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            Firebase.auth.currentUser?.let { user ->
                repository.ensureUserProfileAndLeaderboard(user)
            }
            _isAdmin.value = repository.checkIsAdmin(currentUserId)
        }
        viewModelScope.launch {
            isSoundEnabled.collect { enabled ->
                soundEffects.enabled = enabled
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setDarkMode(enabled) }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch { themePreferences.setSoundEnabled(enabled) }
    }

    fun markContinuePlaying(quizId: String, title: String, categoryId: String) {
        viewModelScope.launch { themePreferences.saveInProgressQuiz(quizId, title, categoryId) }
    }

    fun claimDailyLoginReward() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimDailyLoginReward(profile)
                .onSuccess { xp -> _toastMessage.value = "Daily Reward Claimed! +$xp XP" }
                .onFailure { err -> _toastMessage.value = err.message ?: "Already claimed today" }
        }
    }

    fun toggleFavoriteCategory(categoryId: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.toggleFavoriteCategory(profile, categoryId)
        }
    }

    fun updateUsername(newUsername: String) {
        viewModelScope.launch {
            repository.updateUsername(newUsername)
                .onSuccess { _toastMessage.value = "Username updated!" }
                .onFailure { _toastMessage.value = it.message ?: "Could not update username" }
        }
    }

    fun addFriend(friendUid: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.addFriend(profile, friendUid)
                .onSuccess { _toastMessage.value = "Friend added to your leaderboard!" }
                .onFailure { _toastMessage.value = it.message ?: "Failed to add friend" }
        }
    }

    fun computeUnlockedBadgesForRun(
        profile: UserProfile,
        summary: QuizResultSummary
    ): List<AchievementBadge> {
        val unlockedNow = mutableListOf<AchievementBadge>()
        val existing = profile.unlockedBadges.toSet()

        fun check(id: String, condition: Boolean) {
            if (id !in existing && condition) {
                SampleQuestionBank.badges.firstOrNull { it.id == id }?.let { unlockedNow.add(it) }
            }
        }

        check("first_victory", summary.correctCount > 0)
        check("brain_master", (profile.xp + summary.totalXpEarned) >= 2000L || ((profile.xp + summary.totalXpEarned) / 500L + 1L) >= 5L)
        check("speed_demon", summary.totalQuestions >= 10 && summary.timeTakenSec <= 45 && summary.accuracyPercent >= 60)
        check("perfect_score", summary.accuracyPercent == 100 && summary.totalQuestions >= 5)
        check("streak_7", profile.currentStreak + 1L >= 7L)
        check("quiz_champion", profile.totalQuizzes + 1L >= 10L)
        check("ai_architect", summary.quizId.startsWith("ai_") || summary.quizTitle.contains("AI", ignoreCase = true))
        check("survival_legend", summary.gameMode == GameMode.SURVIVAL && summary.correctCount >= 8)

        return unlockedNow
    }

    fun persistQuizResult(summary: QuizResultSummary, newlyUnlockedBadges: List<AchievementBadge>) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            themePreferences.clearInProgressQuiz()
            repository.recordQuizCompletion(
                currentProfile = profile,
                summary = summary,
                newBadgeIds = newlyUnlockedBadges.map { it.id }
            )
            summary.quizCreatorId?.takeIf { it.isNotBlank() }?.let { creatorId ->
                repository.recordQuizAnalyticsAttempt(
                    quizId = summary.quizId,
                    quizCreatorId = creatorId,
                    username = profile.username,
                    summary = summary
                )
            }
            summary.roomCode?.let { code ->
                repository.submitChallengeScore(code, summary.score)
            }
        }
    }

    // --- Quiz Creator Studio & Lifecycle ---

    fun resetAutosaveStatus() {
        _autosaveStatus.value = AutosaveStatus.IDLE
    }

    fun saveOrPublishCreatorQuiz(
        existingQuizId: String?,
        existingShareCode: String?,
        title: String,
        description: String,
        coverImageUrl: String?,
        categoryId: String,
        difficulty: Difficulty,
        tags: List<String>,
        estimatedDurationMin: Int,
        status: QuizStatus,
        visibility: QuizVisibility,
        language: String,
        targetAudience: String,
        questions: List<QuizQuestion>,
        silentAutosave: Boolean = false,
        onResult: (Result<Pair<String, String>>) -> Unit = {}
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        val creatorName = profile?.username ?: Firebase.auth.currentUser?.displayName ?: "Creator"
        viewModelScope.launch {
            if (silentAutosave) {
                _autosaveStatus.value = AutosaveStatus.SAVING
            }
            val result = repository.upsertCreatedQuiz(
                existingQuizId = existingQuizId,
                existingShareCode = existingShareCode,
                creatorName = creatorName,
                title = title,
                description = description,
                coverImageUrl = coverImageUrl,
                categoryId = categoryId,
                difficulty = difficulty,
                tags = tags,
                estimatedDurationMin = estimatedDurationMin,
                status = status,
                visibility = visibility,
                language = language,
                targetAudience = targetAudience,
                questions = questions,
                official = false
            )
            result.onSuccess {
                if (silentAutosave) {
                    _autosaveStatus.value = AutosaveStatus.SAVED
                } else {
                    _autosaveStatus.value = AutosaveStatus.SAVED
                    _toastMessage.value = when (status) {
                        QuizStatus.PUBLISHED -> "Quiz published (${visibility.label})!"
                        QuizStatus.DRAFT -> "Draft saved to My Quizzes"
                        QuizStatus.ARCHIVED -> "Quiz moved to Archive"
                    }
                }
            }.onFailure { err ->
                if (silentAutosave) {
                    _autosaveStatus.value = AutosaveStatus.ERROR
                } else {
                    _toastMessage.value = err.message ?: "Could not save quiz."
                }
            }
            onResult(result)
        }
    }

    fun updateQuizLifecycle(
        quiz: CustomQuizDoc,
        newStatus: QuizStatus,
        newVisibility: QuizVisibility = quiz.resolvedVisibility
    ) {
        viewModelScope.launch {
            repository.updateQuizLifecycle(
                quizId = quiz.id,
                shareCode = quiz.shareCode,
                title = quiz.title,
                status = newStatus,
                visibility = newVisibility
            ).onSuccess {
                _toastMessage.value = when {
                    newStatus == QuizStatus.PUBLISHED && quiz.resolvedStatus != QuizStatus.PUBLISHED -> "Quiz published!"
                    newStatus == QuizStatus.DRAFT -> "Quiz unpublished to Drafts"
                    newStatus == QuizStatus.ARCHIVED -> "Quiz archived"
                    else -> "Visibility updated to ${newVisibility.label}"
                }
            }.onFailure { err ->
                _toastMessage.value = err.message ?: "Could not update quiz status"
            }
        }
    }

    fun deleteCreatedQuiz(quiz: CustomQuizDoc) {
        viewModelScope.launch {
            repository.deleteCustomQuiz(quiz.id, quiz.shareCode.takeIf { it.isNotBlank() })
                .onSuccess { _toastMessage.value = "Quiz deleted" }
                .onFailure { _toastMessage.value = it.message ?: "Delete failed" }
        }
    }

    fun openQuizByShareCodeOrLink(input: String, onFound: (CustomQuizDoc) -> Unit) {
        viewModelScope.launch {
            repository.resolveQuizByCodeOrLink(input)
                .onSuccess(onFound)
                .onFailure { err ->
                    _toastMessage.value = err.message ?: "Could not open shared quiz"
                }
        }
    }

    // --- AI Quiz Generator ---

    fun generateAiQuiz(
        topic: String,
        difficulty: Difficulty,
        questionCount: Int,
        questionFormat: CreatorQuestionFormat,
        language: String = "English",
        targetAudience: String = "General"
    ) {
        viewModelScope.launch {
            _aiState.value = AiGeneratorUiState.Loading
            aiRepository.generateQuiz(
                topic = topic,
                difficulty = difficulty,
                questionCount = questionCount,
                questionFormat = questionFormat,
                language = language,
                targetAudience = targetAudience
            ).onSuccess { payload ->
                _aiState.value = AiGeneratorUiState.Ready(
                    topic = topic.trim(),
                    title = payload.title,
                    description = payload.description,
                    tags = payload.tags,
                    estimatedDurationMin = payload.estimatedDurationMin,
                    difficulty = difficulty,
                    format = questionFormat,
                    language = language.trim().ifBlank { "English" },
                    targetAudience = targetAudience.trim().ifBlank { "General" },
                    questions = payload.questions
                )
            }.onFailure { err ->
                _aiState.value = AiGeneratorUiState.Error(err.message ?: "Failed to generate quiz.")
            }
        }
    }

    fun resetAiGenerator() {
        _aiState.value = AiGeneratorUiState.Idle
    }

    fun saveGeneratedAiQuiz(asDraft: Boolean = false, onSaved: (String) -> Unit = {}) {
        val ready = _aiState.value as? AiGeneratorUiState.Ready ?: return
        val profile = (profileState.value as? UiState.Success)?.data
        val creatorName = profile?.username ?: "Creator"
        viewModelScope.launch {
            repository.upsertCreatedQuiz(
                existingQuizId = null,
                existingShareCode = null,
                creatorName = creatorName,
                title = ready.title,
                description = ready.description,
                coverImageUrl = null,
                categoryId = "general_knowledge",
                difficulty = ready.difficulty,
                tags = ready.tags,
                estimatedDurationMin = ready.estimatedDurationMin,
                status = if (asDraft) QuizStatus.DRAFT else QuizStatus.PUBLISHED,
                visibility = QuizVisibility.PUBLIC,
                language = ready.language,
                targetAudience = ready.targetAudience,
                questions = ready.questions,
                official = false
            ).onSuccess { (quizId, _) ->
                _toastMessage.value = if (asDraft) {
                    "Saved \"${ready.title}\" to Drafts"
                } else {
                    "Published \"${ready.title}\"!"
                }
                onSaved(quizId)
            }.onFailure {
                _toastMessage.value = it.message ?: "Could not save quiz."
            }
        }
    }

    // --- Challenge Rooms ---

    fun createChallengeRoom(
        mode: GameMode,
        categoryId: String,
        difficulty: Difficulty,
        questionCount: Int = 10,
        onCreated: (ChallengeRoom) -> Unit
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val questions = SampleQuestionBank.buildQuestionsForCategory(categoryId, questionCount, difficulty)
        viewModelScope.launch {
            repository.createChallengeRoom(profile, mode, categoryId, difficulty, questions)
                .onSuccess { room ->
                    observeRoom(room.id)
                    onCreated(room)
                }
                .onFailure {
                    _toastMessage.value = it.message ?: "Failed to create room"
                }
        }
    }

    fun joinChallengeRoom(roomCode: String, onJoined: (ChallengeRoom) -> Unit) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.joinChallengeRoom(roomCode, profile)
                .onSuccess { room ->
                    observeRoom(room.id)
                    onJoined(room)
                }
                .onFailure {
                    _toastMessage.value = it.message ?: "Could not join room"
                }
        }
    }

    fun observeRoom(roomCode: String) {
        roomObserverJob?.cancel()
        roomObserverJob = viewModelScope.launch {
            repository.observeChallengeRoom(roomCode, currentUserId)
                .catch { unwrapFirestoreError(it) }
                .collect { room -> _activeRoom.value = room }
        }
    }

    fun reportQuestion(question: QuizQuestion, quizTitle: String, reason: String) {
        val profile = (profileState.value as? UiState.Success)?.data
        val reporterName = profile?.username ?: "Player"
        viewModelScope.launch {
            repository.reportQuestion(reporterName, question, quizTitle, reason)
                .onSuccess { _toastMessage.value = "Question reported for admin review." }
                .onFailure { _toastMessage.value = it.message ?: "Could not submit report" }
        }
    }

    // --- Admin Actions ---

    fun createOfficialQuizAdmin(
        title: String,
        description: String,
        categoryId: String,
        difficulty: Difficulty,
        questions: List<QuizQuestion>
    ) {
        viewModelScope.launch {
            repository.saveCustomQuiz(title, description, categoryId, difficulty, questions, official = _isAdmin.value)
                .onSuccess { _toastMessage.value = "Quiz published!" }
                .onFailure { _toastMessage.value = it.message ?: "Failed to publish quiz" }
        }
    }

    fun deleteQuizAdmin(quizId: String) {
        viewModelScope.launch {
            repository.deleteCustomQuiz(quizId)
                .onSuccess { _toastMessage.value = "Quiz deleted" }
                .onFailure { _toastMessage.value = it.message ?: "Delete failed" }
        }
    }

    fun resolveReportAdmin(reportId: String, status: String) {
        viewModelScope.launch {
            repository.resolveReportAdmin(reportId, status)
                .onSuccess { _toastMessage.value = "Report marked $status" }
                .onFailure { _toastMessage.value = it.message ?: "Update failed" }
        }
    }

    fun upsertCategoryAdmin(id: String?, name: String, description: String, iconKey: String, accentHex: String) {
        viewModelScope.launch {
            repository.upsertCategoryAdmin(id, name, description, iconKey, accentHex)
                .onSuccess { _toastMessage.value = "Category saved" }
                .onFailure { _toastMessage.value = it.message ?: "Failed to save category" }
        }
    }

    fun deleteCategoryAdmin(categoryId: String) {
        viewModelScope.launch {
            repository.deleteCategoryAdmin(categoryId)
                .onSuccess { _toastMessage.value = "Category removed" }
                .onFailure { _toastMessage.value = it.message ?: "Delete failed" }
        }
    }

    fun resetLeaderboardEntryAdmin(targetUserId: String) {
        viewModelScope.launch {
            repository.resetLeaderboardEntryAdmin(targetUserId)
                .onSuccess { _toastMessage.value = "Leaderboard record reset" }
                .onFailure { _toastMessage.value = it.message ?: "Reset failed" }
        }
    }

    fun buildWeeklyChallenges(profile: UserProfile, history: List<QuizAttempt>): List<WeeklyChallenge> {
        val completedCount = history.size
        val hardCleared = history.count {
            (it.difficulty == "Hard" || it.difficulty == "Expert") &&
                (it.totalQuestions > 0 && (it.correctCount * 100 / it.totalQuestions) >= 80)
        }
        val perfectRuns = history.count { it.totalQuestions > 0 && it.correctCount == it.totalQuestions }
        return listOf(
            WeeklyChallenge("wc_play5", "Brain Warmup", "Complete 5 quizzes this week", 5, completedCount.coerceAtMost(5), 200),
            WeeklyChallenge("wc_hard", "Elite Challenger", "Score 80%+ on a Hard or Expert quiz", 1, hardCleared.coerceAtMost(1), 300),
            WeeklyChallenge("wc_perfect", "Flawless Run", "Achieve 100% accuracy in any quiz", 1, perfectRuns.coerceAtMost(1), 250)
        )
    }

    private fun unwrapFirestoreError(error: Throwable): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError ?: error
    }

    companion object {
        private const val TAG = "MainViewModel"

        fun computeAnalyticsMap(
            quizzes: List<CustomQuizDoc>,
            attempts: List<QuizAnalyticsAttempt>
        ): Map<String, QuizAnalyticsSummary> {
            val byQuiz = attempts.groupBy { it.quizId }
            val result = mutableMapOf<String, QuizAnalyticsSummary>()

            quizzes.forEach { quiz ->
                val quizAttempts = byQuiz[quiz.id].orEmpty()
                val totalAttempts = quizAttempts.size
                val uniqueParticipants = quizAttempts.map { it.userId }.distinct().size
                val avgPercent = if (totalAttempts == 0) 0 else quizAttempts.map { it.scorePercent }.average().toInt()
                val avgPoints = if (totalAttempts == 0) 0 else quizAttempts.map { it.scorePoints }.average().toInt()
                val avgTime = if (totalAttempts == 0) 0 else quizAttempts.map { it.timeTakenSec }.average().toInt()

                val parsedQs = quiz.parsedQuestions()
                val qStatAccum = linkedMapOf<String, Pair<String, MutableList<Boolean>>>()
                parsedQs.forEach { q ->
                    val qKey = q.id.ifBlank { "q_${q.prompt.hashCode()}" }
                    qStatAccum[qKey] = q.prompt to mutableListOf()
                }
                quizAttempts.forEach { att ->
                    att.questionResults.forEach { qr ->
                        val qId = qr["questionId"]?.toString().orEmpty()
                        val prompt = qr["prompt"]?.toString().orEmpty()
                        val isCorrect = qr["isCorrect"] as? Boolean ?: false
                        val key = qId.ifBlank { "q_${prompt.hashCode()}" }
                        val existing = qStatAccum[key]
                        if (existing != null) {
                            existing.second.add(isCorrect)
                        } else {
                            qStatAccum[key] = prompt.ifBlank { "Question" } to mutableListOf(isCorrect)
                        }
                    }
                }

                val qStats = qStatAccum.entries.map { (qId, pair) ->
                    val (prompt, outcomes) = pair
                    QuestionAnalyticsItem(
                        questionId = qId,
                        prompt = prompt,
                        attemptCount = outcomes.size,
                        correctCount = outcomes.count { it }
                    )
                }

                val hardest = qStats
                    .filter { it.attemptCount > 0 }
                    .minByOrNull { it.correctPercent }

                result[quiz.id] = QuizAnalyticsSummary(
                    quizId = quiz.id,
                    totalAttempts = totalAttempts,
                    uniqueParticipants = uniqueParticipants,
                    averageScorePercent = avgPercent,
                    averageScorePoints = avgPoints,
                    averageCompletionSec = avgTime,
                    mostDifficultQuestion = hardest,
                    questionStats = qStats
                )
            }
            return result
        }
    }
}
