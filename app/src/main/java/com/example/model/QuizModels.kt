package com.example.model

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

enum class Difficulty(
    val label: String,
    val secondsPerQuestion: Int,
    val xpMultiplier: Double
) {
    Easy("Easy", 25, 1.0),
    Medium("Medium", 20, 1.25),
    Hard("Hard", 15, 1.5),
    Expert("Expert", 12, 2.0);

    companion object {
        fun safeValueOf(raw: String?): Difficulty =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true) }
                ?: Medium
    }
}

enum class GameMode(
    val title: String,
    val subtitle: String,
    val defaultCount: Int,
    val timePerQuestionSec: Int
) {
    QUICK_PLAY("Quick Play", "10 randomized questions across categories", 10, 20),
    DAILY_CHALLENGE("Daily Challenge", "Fresh daily set to grow your streak", 10, 20),
    TIME_ATTACK("Time Attack", "Answer as many as possible in 90 seconds", 20, 90),
    SURVIVAL("Survival Mode", "One wrong answer ends the run", 20, 18),
    FRIEND_CHALLENGE("Friend Challenge", "Create or join a private room code", 10, 20),
    TOPIC_BATTLE("Topic Battle", "Pick a category and battle head-to-head", 10, 18),
    BLITZ("Blitz Mode", "Rapid-fire 7 seconds per question", 10, 7);

    companion object {
        fun safeValueOf(raw: String?): GameMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: QUICK_PLAY
    }
}

enum class QuestionType(val label: String) {
    MULTIPLE_CHOICE("Multiple Choice (4 Options)"),
    TRUE_FALSE_MIX("Concept & Fact Mix"),
    SCENARIO_BASED("Scenario & Logic")
}

enum class CreatorQuestionFormat(val label: String, val shortLabel: String) {
    SINGLE_CHOICE("Single-Choice MCQ", "Single"),
    MULTIPLE_SELECT("Multiple-Select", "Multi"),
    TRUE_FALSE("True or False", "T / F"),
    IMAGE_BASED("Image-Based", "Image");

    companion object {
        fun safeValueOf(raw: String?): CreatorQuestionFormat =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SINGLE_CHOICE
    }
}

enum class QuizStatus(val label: String) {
    DRAFT("Draft"),
    PUBLISHED("Published"),
    ARCHIVED("Archived");

    companion object {
        fun safeValueOf(raw: String?): QuizStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PUBLISHED
    }
}

enum class QuizVisibility(val label: String) {
    PUBLIC("Public"),
    PRIVATE("Private (Link Only)");

    companion object {
        fun safeValueOf(raw: String?): QuizVisibility =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PUBLIC
    }
}

@Keep
@IgnoreExtraProperties
data class QuizQuestion(
    val id: String = "",
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String = "",
    val hint: String = "",
    val categoryId: String = "general_knowledge",
    val difficulty: String = "Medium",
    val correctIndices: List<Int> = emptyList(),
    val questionType: String = CreatorQuestionFormat.SINGLE_CHOICE.name,
    val imageUri: String? = null,
    val timerSec: Int? = null,
    val points: Int = 100
) {
    val formatEnum: CreatorQuestionFormat
        get() = CreatorQuestionFormat.safeValueOf(questionType)

    val effectiveCorrectIndices: Set<Int>
        get() = if (formatEnum == CreatorQuestionFormat.MULTIPLE_SELECT && correctIndices.isNotEmpty()) {
            correctIndices.filter { it in options.indices }.toSet()
        } else {
            setOf(correctIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0)))
        }

    fun toFirestoreMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "id" to id,
            "prompt" to prompt,
            "options" to options,
            "correctIndex" to correctIndex,
            "correctIndices" to (if (correctIndices.isNotEmpty()) correctIndices else listOf(correctIndex)),
            "questionType" to questionType,
            "imageUri" to imageUri?.takeIf { it.isNotBlank() },
            "timerSec" to timerSec,
            "points" to points.coerceIn(10, 1000),
            "explanation" to explanation,
            "hint" to hint,
            "categoryId" to categoryId,
            "difficulty" to difficulty
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }

    companion object {
        fun fromMap(map: Map<String, Any?>): QuizQuestion {
            val rawOptions = (map["options"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
            val rawCorrectIndices = (map["correctIndices"] as? List<*>)?.mapNotNull { (it as? Number)?.toInt() } ?: emptyList()
            val cIdx = (map["correctIndex"] as? Number)?.toInt() ?: 0
            return QuizQuestion(
                id = map["id"]?.toString() ?: "",
                prompt = map["prompt"]?.toString() ?: "",
                options = rawOptions,
                correctIndex = cIdx,
                correctIndices = if (rawCorrectIndices.isNotEmpty()) rawCorrectIndices else listOf(cIdx),
                questionType = map["questionType"]?.toString() ?: CreatorQuestionFormat.SINGLE_CHOICE.name,
                imageUri = map["imageUri"]?.toString(),
                timerSec = (map["timerSec"] as? Number)?.toInt(),
                points = (map["points"] as? Number)?.toInt() ?: 100,
                explanation = map["explanation"]?.toString() ?: "",
                hint = map["hint"]?.toString() ?: "",
                categoryId = map["categoryId"]?.toString() ?: "general_knowledge",
                difficulty = map["difficulty"]?.toString() ?: "Medium"
            )
        }
    }
}

data class QuizCategory(
    val id: String,
    val name: String,
    val description: String,
    val iconKey: String,
    val accentColorHex: Long,
    val quizCount: Int
)

data class QuizPack(
    val id: String,
    val title: String,
    val subtitle: String,
    val categoryId: String,
    val difficulty: Difficulty,
    val questionCount: Int,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isOfficial: Boolean = true,
    val questions: List<QuizQuestion> = emptyList()
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val xpBonus: Int
)

data class WeeklyChallenge(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val currentCount: Int,
    val rewardXp: Int
)

data class AnswerReviewItem(
    val question: QuizQuestion,
    val shuffledOptions: List<String>,
    val correctShuffledIndex: Int,
    val selectedIndex: Int?,
    val isCorrect: Boolean,
    val wasSkipped: Boolean,
    val timeSpentSec: Int,
    val correctShuffledIndices: Set<Int> = setOf(correctShuffledIndex),
    val selectedIndices: Set<Int> = selectedIndex?.let { setOf(it) } ?: emptySet()
)

data class QuizResultSummary(
    val quizId: String,
    val quizTitle: String,
    val categoryId: String,
    val gameMode: GameMode,
    val difficulty: Difficulty,
    val totalQuestions: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val skippedCount: Int,
    val score: Int,
    val baseXp: Int,
    val speedBonusXp: Int,
    val streakBonusXp: Int,
    val difficultyBonusXp: Int,
    val totalXpEarned: Int,
    val timeTakenSec: Int,
    val maxStreakInRun: Int,
    val newlyUnlockedBadges: List<AchievementBadge>,
    val reviews: List<AnswerReviewItem>,
    val roomCode: String? = null,
    val quizCreatorId: String? = null
) {
    val accuracyPercent: Int
        get() = if (totalQuestions == 0) 0 else ((correctCount * 100f) / totalQuestions).toInt()
}

data class QuestionAnalyticsItem(
    val questionId: String,
    val prompt: String,
    val attemptCount: Int,
    val correctCount: Int
) {
    val correctPercent: Int
        get() = if (attemptCount <= 0) 0 else ((correctCount * 100f) / attemptCount).toInt()
}

data class QuizAnalyticsSummary(
    val quizId: String,
    val totalAttempts: Int,
    val uniqueParticipants: Int,
    val averageScorePercent: Int,
    val averageScorePoints: Int,
    val averageCompletionSec: Int,
    val mostDifficultQuestion: QuestionAnalyticsItem?,
    val questionStats: List<QuestionAnalyticsItem>
)
