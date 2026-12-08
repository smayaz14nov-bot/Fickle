package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SoundEffectsManager
import com.example.model.AnswerReviewItem
import com.example.model.CreatorQuestionFormat
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.QuizQuestion
import com.example.model.QuizResultSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ShuffledQuestion(
    val original: QuizQuestion,
    val shuffledOptions: List<String>,
    val correctShuffledIndex: Int,
    val correctShuffledIndices: Set<Int> = setOf(correctShuffledIndex)
)

data class QuizGameUiState(
    val quizId: String = "",
    val quizTitle: String = "",
    val categoryId: String = "general_knowledge",
    val gameMode: GameMode = GameMode.QUICK_PLAY,
    val difficulty: Difficulty = Difficulty.Medium,
    val questions: List<ShuffledQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val selectedOptionIndices: Set<Int> = emptySet(),
    val isAnswerRevealed: Boolean = false,
    val eliminatedOptionIndices: Set<Int> = emptySet(),
    val fiftyFiftyRemaining: Int = 1,
    val extraTimeRemaining: Int = 1,
    val hintRemaining: Int = 1,
    val activeHintText: String? = null,
    val secondsRemaining: Int = 20,
    val totalTimerSeconds: Int = 20,
    val score: Int = 0,
    val currentStreakInRun: Int = 0,
    val maxStreakInRun: Int = 0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val skippedCount: Int = 0,
    val speedBonusAccumulated: Int = 0,
    val streakBonusAccumulated: Int = 0,
    val totalTimeTakenSec: Int = 0,
    val reviews: List<AnswerReviewItem> = emptyList(),
    val isGameOver: Boolean = false,
    val resultSummary: QuizResultSummary? = null,
    val roomCode: String? = null,
    val quizCreatorId: String? = null
) {
    val currentQuestion: ShuffledQuestion?
        get() = questions.getOrNull(currentIndex)
}

class QuizGameViewModel(
    private val soundEffects: SoundEffectsManager
) : ViewModel() {

    private val _state = MutableStateFlow(QuizGameUiState())
    val state: StateFlow<QuizGameUiState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var questionStartSec: Int = 0

    fun startQuiz(
        quizId: String,
        quizTitle: String,
        categoryId: String,
        gameMode: GameMode,
        difficulty: Difficulty,
        rawQuestions: List<QuizQuestion>,
        roomCode: String? = null,
        quizCreatorId: String? = null,
        preserveQuestionOrder: Boolean = false
    ) {
        timerJob?.cancel()
        val orderedRaw = if (preserveQuestionOrder || quizCreatorId != null) {
            rawQuestions
        } else {
            rawQuestions.shuffled()
        }

        val prepared = orderedRaw.map { q ->
            val origCorrectSet = q.effectiveCorrectIndices
            val format = q.formatEnum
            if (format == CreatorQuestionFormat.TRUE_FALSE || q.options.size <= 2) {
                val safeCorrect = origCorrectSet.ifEmpty { setOf(0) }
                ShuffledQuestion(
                    original = q,
                    shuffledOptions = q.options,
                    correctShuffledIndex = safeCorrect.first(),
                    correctShuffledIndices = safeCorrect
                )
            } else {
                val indexed = q.options.mapIndexed { idx, text -> idx to text }.shuffled()
                val newCorrectSet = indexed.mapIndexedNotNull { newIdx, pair ->
                    if (pair.first in origCorrectSet) newIdx else null
                }.toSet().ifEmpty { setOf(0) }
                ShuffledQuestion(
                    original = q,
                    shuffledOptions = indexed.map { it.second },
                    correctShuffledIndex = newCorrectSet.first(),
                    correctShuffledIndices = newCorrectSet
                )
            }
        }

        val firstQ = prepared.firstOrNull()
        val initialTimer = resolveQuestionTimer(gameMode, difficulty, firstQ)

        _state.value = QuizGameUiState(
            quizId = quizId,
            quizTitle = quizTitle,
            categoryId = categoryId,
            gameMode = gameMode,
            difficulty = difficulty,
            questions = prepared,
            secondsRemaining = initialTimer,
            totalTimerSeconds = initialTimer,
            roomCode = roomCode,
            quizCreatorId = quizCreatorId
        )
        questionStartSec = initialTimer
        startTimer()
    }

    private fun resolveQuestionTimer(
        gameMode: GameMode,
        difficulty: Difficulty,
        question: ShuffledQuestion?
    ): Int = when (gameMode) {
        GameMode.TIME_ATTACK -> 90
        GameMode.BLITZ -> 7
        else -> question?.original?.timerSec?.takeIf { it in 5..300 } ?: difficulty.secondsPerQuestion
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _state.value
                if (current.isGameOver) break

                if (current.gameMode != GameMode.TIME_ATTACK && current.isAnswerRevealed) {
                    continue
                }

                val nextSec = current.secondsRemaining - 1
                if (nextSec <= 0) {
                    if (current.gameMode == GameMode.TIME_ATTACK) {
                        _state.update { it.copy(secondsRemaining = 0, totalTimeTakenSec = it.totalTimeTakenSec + 1) }
                        finishGame()
                        break
                    } else {
                        onTimeExpired()
                    }
                } else {
                    if (nextSec <= 4) soundEffects.playTick()
                    _state.update {
                        it.copy(
                            secondsRemaining = nextSec,
                            totalTimeTakenSec = it.totalTimeTakenSec + 1
                        )
                    }
                }
            }
        }
    }

    private fun onTimeExpired() {
        val current = _state.value
        val q = current.currentQuestion ?: return
        if (current.isAnswerRevealed) return
        soundEffects.playIncorrect()

        val review = AnswerReviewItem(
            question = q.original,
            shuffledOptions = q.shuffledOptions,
            correctShuffledIndex = q.correctShuffledIndex,
            selectedIndex = null,
            isCorrect = false,
            wasSkipped = false,
            timeSpentSec = current.totalTimerSeconds,
            correctShuffledIndices = q.correctShuffledIndices,
            selectedIndices = emptySet()
        )

        _state.update {
            it.copy(
                secondsRemaining = 0,
                selectedOptionIndex = null,
                selectedOptionIndices = emptySet(),
                isAnswerRevealed = true,
                currentStreakInRun = 0,
                incorrectCount = it.incorrectCount + 1,
                reviews = it.reviews + review
            )
        }
    }

    fun selectAnswer(optionIndex: Int) {
        val current = _state.value
        if (current.isAnswerRevealed || current.isGameOver) return
        if (optionIndex in current.eliminatedOptionIndices) return
        val q = current.currentQuestion ?: return

        if (q.original.formatEnum == CreatorQuestionFormat.MULTIPLE_SELECT) {
            toggleMultiSelectOption(optionIndex)
            return
        }

        val isCorrect = optionIndex in q.correctShuffledIndices
        recordEvaluatedAnswer(
            current = current,
            q = q,
            selectedPrimary = optionIndex,
            selectedSet = setOf(optionIndex),
            isCorrect = isCorrect
        )
    }

    fun toggleMultiSelectOption(optionIndex: Int) {
        val current = _state.value
        if (current.isAnswerRevealed || current.isGameOver) return
        if (optionIndex in current.eliminatedOptionIndices) return
        _state.update {
            val nextSet = if (optionIndex in it.selectedOptionIndices) {
                it.selectedOptionIndices - optionIndex
            } else {
                it.selectedOptionIndices + optionIndex
            }
            it.copy(selectedOptionIndices = nextSet)
        }
    }

    fun submitMultiSelectAnswer() {
        val current = _state.value
        if (current.isAnswerRevealed || current.isGameOver) return
        val q = current.currentQuestion ?: return
        if (current.selectedOptionIndices.isEmpty()) return

        val isCorrect = current.selectedOptionIndices == q.correctShuffledIndices
        recordEvaluatedAnswer(
            current = current,
            q = q,
            selectedPrimary = current.selectedOptionIndices.firstOrNull(),
            selectedSet = current.selectedOptionIndices,
            isCorrect = isCorrect
        )
    }

    private fun recordEvaluatedAnswer(
        current: QuizGameUiState,
        q: ShuffledQuestion,
        selectedPrimary: Int?,
        selectedSet: Set<Int>,
        isCorrect: Boolean
    ) {
        if (isCorrect) soundEffects.playCorrect() else soundEffects.playIncorrect()

        val timeSpent = if (current.gameMode == GameMode.TIME_ATTACK) {
            (questionStartSec - current.secondsRemaining).coerceAtLeast(1)
        } else {
            (current.totalTimerSeconds - current.secondsRemaining).coerceAtLeast(1)
        }

        val nextStreak = if (isCorrect) current.currentStreakInRun + 1 else 0
        val maxStreak = maxOf(current.maxStreakInRun, nextStreak)

        val basePts = if (isCorrect) q.original.points.coerceIn(10, 1000) else 0
        val speedPts = if (isCorrect) {
            val ratio = (current.secondsRemaining.toFloat() / current.totalTimerSeconds.coerceAtLeast(1))
            ((ratio * 50f).toInt()).coerceAtLeast(5)
        } else 0
        val streakPts = if (isCorrect && nextStreak >= 2) (nextStreak - 1) * 15 else 0
        val questionScore = ((basePts + speedPts + streakPts) * current.difficulty.xpMultiplier).toInt()

        val review = AnswerReviewItem(
            question = q.original,
            shuffledOptions = q.shuffledOptions,
            correctShuffledIndex = q.correctShuffledIndex,
            selectedIndex = selectedPrimary,
            isCorrect = isCorrect,
            wasSkipped = false,
            timeSpentSec = timeSpent,
            correctShuffledIndices = q.correctShuffledIndices,
            selectedIndices = selectedSet
        )

        _state.update {
            it.copy(
                selectedOptionIndex = selectedPrimary,
                selectedOptionIndices = selectedSet,
                isAnswerRevealed = true,
                score = it.score + questionScore,
                currentStreakInRun = nextStreak,
                maxStreakInRun = maxStreak,
                correctCount = it.correctCount + if (isCorrect) 1 else 0,
                incorrectCount = it.incorrectCount + if (isCorrect) 0 else 1,
                speedBonusAccumulated = it.speedBonusAccumulated + (speedPts / 2),
                streakBonusAccumulated = it.streakBonusAccumulated + (streakPts / 2),
                reviews = it.reviews + review
            )
        }
    }

    fun skipQuestion() {
        val current = _state.value
        if (current.isAnswerRevealed || current.isGameOver) return
        val q = current.currentQuestion ?: return

        val review = AnswerReviewItem(
            question = q.original,
            shuffledOptions = q.shuffledOptions,
            correctShuffledIndex = q.correctShuffledIndex,
            selectedIndex = null,
            isCorrect = false,
            wasSkipped = true,
            timeSpentSec = 0,
            correctShuffledIndices = q.correctShuffledIndices,
            selectedIndices = emptySet()
        )

        _state.update {
            it.copy(
                skippedCount = it.skippedCount + 1,
                currentStreakInRun = 0,
                reviews = it.reviews + review
            )
        }
        advanceAfterSkipOrReveal(forceSurvivalCheck = false)
    }

    fun nextQuestion() {
        val current = _state.value
        if (!current.isAnswerRevealed && !current.isGameOver) return
        advanceAfterSkipOrReveal(forceSurvivalCheck = true)
    }

    private fun advanceAfterSkipOrReveal(forceSurvivalCheck: Boolean) {
        val current = _state.value
        if (forceSurvivalCheck && current.gameMode == GameMode.SURVIVAL) {
            val lastWasWrong = current.reviews.lastOrNull()?.isCorrect == false
            if (lastWasWrong) {
                finishGame()
                return
            }
        }

        val nextIdx = current.currentIndex + 1
        if (nextIdx >= current.questions.size) {
            finishGame()
            return
        }

        val nextQuestion = current.questions.getOrNull(nextIdx)
        val nextTimer = if (current.gameMode == GameMode.TIME_ATTACK) {
            current.secondsRemaining
        } else {
            resolveQuestionTimer(current.gameMode, current.difficulty, nextQuestion)
        }
        questionStartSec = nextTimer

        _state.update {
            it.copy(
                currentIndex = nextIdx,
                selectedOptionIndex = null,
                selectedOptionIndices = emptySet(),
                isAnswerRevealed = false,
                eliminatedOptionIndices = emptySet(),
                activeHintText = null,
                secondsRemaining = nextTimer,
                totalTimerSeconds = if (current.gameMode == GameMode.TIME_ATTACK) it.totalTimerSeconds else nextTimer
            )
        }
    }

    fun useFiftyFifty() {
        val current = _state.value
        if (current.fiftyFiftyRemaining <= 0 || current.isAnswerRevealed) return
        val q = current.currentQuestion ?: return
        if (q.shuffledOptions.size <= 2) return
        val wrongIndices = q.shuffledOptions.indices
            .filter { it !in q.correctShuffledIndices }
            .shuffled()
            .take(if (q.correctShuffledIndices.size >= 2) 1 else 2)
            .toSet()
        if (wrongIndices.isEmpty()) return
        _state.update {
            it.copy(
                fiftyFiftyRemaining = it.fiftyFiftyRemaining - 1,
                eliminatedOptionIndices = wrongIndices,
                selectedOptionIndices = it.selectedOptionIndices - wrongIndices
            )
        }
    }

    fun useExtraTime() {
        val current = _state.value
        if (current.extraTimeRemaining <= 0 || current.isAnswerRevealed) return
        _state.update {
            it.copy(
                extraTimeRemaining = it.extraTimeRemaining - 1,
                secondsRemaining = it.secondsRemaining + 15,
                totalTimerSeconds = maxOf(it.totalTimerSeconds, it.secondsRemaining + 15)
            )
        }
    }

    fun useHint() {
        val current = _state.value
        if (current.hintRemaining <= 0 || current.isAnswerRevealed) return
        val q = current.currentQuestion ?: return
        val hintText = q.original.hint.ifBlank { "Eliminate obviously unrelated options first." }
        _state.update {
            it.copy(
                hintRemaining = it.hintRemaining - 1,
                activeHintText = hintText
            )
        }
    }

    private fun finishGame() {
        timerJob?.cancel()
        soundEffects.playVictory()
        val current = _state.value
        val answeredTotal = maxOf(current.reviews.size, 1)
        val baseXp = current.correctCount * 18
        val diffBonus = ((baseXp * (current.difficulty.xpMultiplier - 1.0)).toInt()).coerceAtLeast(0)
        val totalXp = (baseXp + current.speedBonusAccumulated + current.streakBonusAccumulated + diffBonus).coerceAtLeast(10)

        val summary = QuizResultSummary(
            quizId = current.quizId,
            quizTitle = current.quizTitle,
            categoryId = current.categoryId,
            gameMode = current.gameMode,
            difficulty = current.difficulty,
            totalQuestions = answeredTotal,
            correctCount = current.correctCount,
            incorrectCount = current.incorrectCount,
            skippedCount = current.skippedCount,
            score = current.score,
            baseXp = baseXp,
            speedBonusXp = current.speedBonusAccumulated,
            streakBonusXp = current.streakBonusAccumulated,
            difficultyBonusXp = diffBonus,
            totalXpEarned = totalXp,
            timeTakenSec = current.totalTimeTakenSec.coerceAtLeast(1),
            maxStreakInRun = current.maxStreakInRun,
            newlyUnlockedBadges = emptyList(),
            reviews = current.reviews,
            roomCode = current.roomCode,
            quizCreatorId = current.quizCreatorId
        )

        _state.update {
            it.copy(
                isGameOver = true,
                resultSummary = summary
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
