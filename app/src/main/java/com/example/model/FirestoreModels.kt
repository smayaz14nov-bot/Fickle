package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "Player",
    val photoUrl: String? = null,
    val email: String? = null,
    val xp: Long = 0L,
    val weeklyXp: Long = 0L,
    val monthlyXp: Long = 0L,
    val level: Long = 1L,
    val totalQuizzes: Long = 0L,
    val totalCorrect: Long = 0L,
    val totalAnswered: Long = 0L,
    val currentStreak: Long = 0L,
    val longestStreak: Long = 0L,
    val lastDailyChallengeDate: String? = null,
    val lastDailyRewardDate: String? = null,
    val unlockedBadges: List<String> = emptyList(),
    val favoriteCategories: List<String> = emptyList(),
    val friendUids: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val accuracyPercent: Int
        get() = if (totalAnswered <= 0L) 0 else ((totalCorrect * 100L) / totalAnswered).toInt()

    val xpIntoCurrentLevel: Long
        get() = xp % 500L

    val xpForNextLevel: Long
        get() = 500L

    fun toCreateMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to userId,
            "username" to username.take(40).ifBlank { "Player" },
            "photoUrl" to photoUrl?.take(500),
            "email" to email?.take(120),
            "xp" to xp,
            "weeklyXp" to weeklyXp,
            "monthlyXp" to monthlyXp,
            "level" to level.coerceAtLeast(1L),
            "totalQuizzes" to totalQuizzes,
            "totalCorrect" to totalCorrect,
            "totalAnswered" to totalAnswered,
            "currentStreak" to currentStreak,
            "longestStreak" to longestStreak,
            "lastDailyChallengeDate" to lastDailyChallengeDate,
            "lastDailyRewardDate" to lastDailyRewardDate,
            "unlockedBadges" to unlockedBadges.take(25),
            "favoriteCategories" to favoriteCategories.take(20),
            "friendUids" to friendUids.take(50),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "Player",
    val photoUrl: String? = null,
    val xp: Long = 0L,
    val weeklyXp: Long = 0L,
    val monthlyXp: Long = 0L,
    val level: Long = 1L,
    val currentStreak: Long = 0L,
    val totalQuizzes: Long = 0L,
    val publicProfile: Boolean = true,
    val updatedAt: Timestamp? = null
) {
    fun toWriteMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to userId,
            "username" to username.take(40).ifBlank { "Player" },
            "photoUrl" to photoUrl?.take(500),
            "xp" to xp.coerceAtLeast(0L),
            "weeklyXp" to weeklyXp.coerceAtLeast(0L),
            "monthlyXp" to monthlyXp.coerceAtLeast(0L),
            "level" to level.coerceIn(1L, 999L),
            "currentStreak" to currentStreak.coerceAtLeast(0L),
            "totalQuizzes" to totalQuizzes.coerceAtLeast(0L),
            "publicProfile" to true,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val categoryId: String = "",
    val gameMode: String = "",
    val difficulty: String = "Medium",
    val score: Long = 0L,
    val totalQuestions: Long = 10L,
    val correctCount: Long = 0L,
    val xpEarned: Long = 0L,
    val timeTakenSec: Long = 0L,
    val completed: Boolean = true,
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomQuizDoc(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val title: String = "",
    val description: String = "",
    val coverImageUrl: String? = null,
    val categoryId: String = "general_knowledge",
    val difficulty: String = "Medium",
    val tags: List<String> = emptyList(),
    val estimatedDurationMin: Long = 5L,
    val status: String = "",
    val visibility: String = "PUBLIC",
    val shareCode: String = "",
    val language: String = "English",
    val targetAudience: String = "General",
    val official: Boolean = false,
    val published: Boolean = true,
    val questionCount: Long = 0L,
    val questions: List<Map<String, Any?>> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val resolvedStatus: QuizStatus
        get() = if (status.isBlank()) {
            if (published) QuizStatus.PUBLISHED else QuizStatus.DRAFT
        } else {
            QuizStatus.safeValueOf(status)
        }

    val resolvedVisibility: QuizVisibility
        get() = QuizVisibility.safeValueOf(visibility)

    val shareLink: String
        get() {
            val code = shareCode.ifBlank { id }
            return "https://fickle.app/quiz/$code"
        }

    fun parsedQuestions(): List<QuizQuestion> = questions.map { QuizQuestion.fromMap(it) }
}

@Keep
@IgnoreExtraProperties
data class QuizShareLink(
    @DocumentId val id: String = "",
    val shareCode: String = "",
    val quizId: String = "",
    val creatorId: String = "",
    val title: String = "",
    val active: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAnalyticsAttempt(
    @DocumentId val id: String = "",
    val quizId: String = "",
    val quizCreatorId: String = "",
    val userId: String = "",
    val username: String = "Player",
    val scorePercent: Long = 0L,
    val scorePoints: Long = 0L,
    val correctCount: Long = 0L,
    val totalQuestions: Long = 1L,
    val timeTakenSec: Long = 0L,
    val questionResults: List<Map<String, Any?>> = emptyList(),
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val guestId: String? = null,
    val guestName: String? = null,
    val memberUids: List<String> = emptyList(),
    val mode: String = "FRIEND_CHALLENGE",
    val categoryId: String = "general_knowledge",
    val difficulty: String = "Medium",
    val status: String = "WAITING",
    val hostScore: Long = 0L,
    val guestScore: Long = 0L,
    val hostFinished: Boolean = false,
    val guestFinished: Boolean = false,
    val joinable: Boolean = true,
    val questions: List<Map<String, Any?>> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun parsedQuestions(): List<QuizQuestion> = questions.map { QuizQuestion.fromMap(it) }
}

@Keep
@IgnoreExtraProperties
data class ReportedQuestion(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val questionId: String = "",
    val questionPrompt: String = "",
    val quizTitle: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CategoryConfig(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val iconKey: String = "sparkles",
    val accentHex: String = "#7386B8",
    val active: Boolean = true,
    val updatedBy: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)
