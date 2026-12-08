package com.example.data

import android.util.Log
import com.example.model.CategoryConfig
import com.example.model.ChallengeRoom
import com.example.model.CustomQuizDoc
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.LeaderboardEntry
import com.example.model.QuizAnalyticsAttempt
import com.example.model.QuizAttempt
import com.example.model.QuizQuestion
import com.example.model.QuizResultSummary
import com.example.model.QuizShareLink
import com.example.model.QuizStatus
import com.example.model.QuizVisibility
import com.example.model.ReportedQuestion
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

private const val TAG = "FicKleRepository"
private const val BOOTSTRAPPED_ADMIN_EMAIL = "Smayaz14Nov@gmail.com"

class FicKleRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun isCurrentUserBootstrappedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email?.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) == true
    }

    suspend fun checkIsAdmin(uid: String): Boolean {
        if (isCurrentUserBootstrappedAdmin()) return true
        return try {
            val snap = db.collection("admins").document(uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun ensureUserProfileAndLeaderboard(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val userPath = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val displayName = (user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")
                ?: "QuizPlayer").take(40)
            val photoUrl = user.photoUrl?.toString()?.take(500)
            val email = user.email?.take(120)

            if (!snap.exists()) {
                val profile = UserProfile(
                    userId = uid,
                    username = displayName,
                    photoUrl = photoUrl,
                    email = email,
                    xp = 100L,
                    weeklyXp = 100L,
                    monthlyXp = 100L,
                    level = 1L
                )
                docRef.set(profile.toCreateMap()).await()

                val lbEntry = LeaderboardEntry(
                    userId = uid,
                    username = displayName,
                    photoUrl = photoUrl,
                    xp = 100L,
                    weeklyXp = 100L,
                    monthlyXp = 100L,
                    level = 1L,
                    currentStreak = 0L,
                    totalQuizzes = 0L,
                    publicProfile = true
                )
                db.collection("leaderboard").document(uid).set(lbEntry.toWriteMap()).await()
            } else {
                // Ensure leaderboard entry exists
                val lbSnap = db.collection("leaderboard").document(uid).get().await()
                if (!lbSnap.exists()) {
                    val existing = snap.toObject(UserProfile::class.java)
                    val lbEntry = LeaderboardEntry(
                        userId = uid,
                        username = existing?.username ?: displayName,
                        photoUrl = existing?.photoUrl ?: photoUrl,
                        xp = existing?.xp ?: 100L,
                        weeklyXp = existing?.weeklyXp ?: 100L,
                        monthlyXp = existing?.monthlyXp ?: 100L,
                        level = existing?.level ?: 1L,
                        currentStreak = existing?.currentStreak ?: 0L,
                        totalQuizzes = existing?.totalQuizzes ?: 0L,
                        publicProfile = true
                    )
                    db.collection("leaderboard").document(uid).set(lbEntry.toWriteMap()).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "Blank userId" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, userId)
                }
        )
    }

    fun observeQuizHistory(userId: String): Flow<List<QuizAttempt>> = flow {
        require(userId.isNotBlank()) { "Blank userId" }
        val path = "users/$userId/quiz_history"
        emitAll(
            db.collection("users").document(userId).collection("quiz_history")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { it.toObjects(QuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                }
        )
    }

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> = flow {
        require(userId.isNotBlank()) { "Blank userId" }
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereEqualTo("publicProfile", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.xp }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                }
        )
    }

    fun observePublishedQuizzes(userId: String): Flow<List<CustomQuizDoc>> = flow {
        require(userId.isNotBlank()) { "Blank userId" }
        val path = "custom_quizzes"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomQuizDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                }
        )
    }

    fun observeMyCreatedQuizzes(userId: String): Flow<List<CustomQuizDoc>> = flow {
        require(userId.isNotBlank()) { "Blank userId" }
        val path = "custom_quizzes"
        emitAll(
            db.collection(path)
                .whereEqualTo("creatorId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CustomQuizDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                }
        )
    }

    fun observeAnalyticsAttemptsForCreator(userId: String): Flow<List<QuizAnalyticsAttempt>> = flow {
        require(userId.isNotBlank()) { "Blank userId" }
        val path = "quiz_attempts"
        emitAll(
            db.collection(path)
                .whereEqualTo("quizCreatorId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizAnalyticsAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                }
        )
    }

    fun observeActiveCategories(userId: String): Flow<List<CategoryConfig>> = flow {
        require(userId.isNotBlank()) { "Blank userId" }
        val path = "categories"
        emitAll(
            db.collection(path)
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CategoryConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                }
        )
    }

    fun observeOpenChallengeRooms(userId: String): Flow<List<ChallengeRoom>> = flow {
        require(userId.isNotBlank()) { "Blank userId" }
        val path = "challenge_rooms"
        emitAll(
            db.collection(path)
                .whereEqualTo("joinable", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, userId)
                }
        )
    }

    fun observeChallengeRoom(roomCode: String, userId: String): Flow<ChallengeRoom?> = flow {
        require(roomCode.isNotBlank() && userId.isNotBlank())
        val path = "challenge_rooms/$roomCode"
        emitAll(
            db.collection("challenge_rooms").document(roomCode)
                .snapshots()
                .map { it.toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, userId)
                }
        )
    }

    suspend fun recordQuizCompletion(
        currentProfile: UserProfile,
        summary: QuizResultSummary,
        newBadgeIds: List<String>
    ): Result<Unit> {
        val uid = requireUserId()
        val userPath = "users/$uid"
        return try {
            val today = SampleQuestionBank.todayDateKey()
            val newXp = currentProfile.xp + summary.totalXpEarned
            val newWeeklyXp = currentProfile.weeklyXp + summary.totalXpEarned
            val newMonthlyXp = currentProfile.monthlyXp + summary.totalXpEarned
            val newLevel = (newXp / 500L) + 1L
            val newTotalQuizzes = currentProfile.totalQuizzes + 1L
            val newTotalCorrect = currentProfile.totalCorrect + summary.correctCount
            val newTotalAnswered = currentProfile.totalAnswered + summary.totalQuestions

            val updatedStreak = if (currentProfile.lastDailyChallengeDate != today) {
                currentProfile.currentStreak + 1L
            } else {
                maxOf(1L, currentProfile.currentStreak)
            }
            val updatedLongest = maxOf(currentProfile.longestStreak, updatedStreak)
            val updatedBadges = (currentProfile.unlockedBadges + newBadgeIds).distinct().take(25)

            val userUpdates = mutableMapOf<String, Any>(
                "xp" to newXp,
                "weeklyXp" to newWeeklyXp,
                "monthlyXp" to newMonthlyXp,
                "level" to newLevel,
                "totalQuizzes" to newTotalQuizzes,
                "totalCorrect" to newTotalCorrect,
                "totalAnswered" to newTotalAnswered,
                "currentStreak" to updatedStreak,
                "longestStreak" to updatedLongest,
                "unlockedBadges" to updatedBadges,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (summary.gameMode == GameMode.DAILY_CHALLENGE) {
                userUpdates["lastDailyChallengeDate"] = today
            }
            db.collection("users").document(uid).update(userUpdates).await()

            val attemptId = "att_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val attemptPayload = mapOf(
                "userId" to uid,
                "quizId" to summary.quizId.take(128).ifBlank { "quiz" },
                "quizTitle" to summary.quizTitle.take(120).ifBlank { "FicKle Quiz" },
                "categoryId" to summary.categoryId.take(64).ifBlank { "general_knowledge" },
                "gameMode" to summary.gameMode.name,
                "difficulty" to summary.difficulty.label,
                "score" to summary.score.toLong(),
                "totalQuestions" to summary.totalQuestions.toLong(),
                "correctCount" to summary.correctCount.toLong(),
                "xpEarned" to summary.totalXpEarned.toLong(),
                "timeTakenSec" to summary.timeTakenSec.toLong(),
                "completed" to true,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).collection("quiz_history")
                .document(attemptId).set(attemptPayload).await()

            val lbPayload = LeaderboardEntry(
                userId = uid,
                username = currentProfile.username,
                photoUrl = currentProfile.photoUrl,
                xp = newXp,
                weeklyXp = newWeeklyXp,
                monthlyXp = newMonthlyXp,
                level = newLevel,
                currentStreak = updatedStreak,
                totalQuizzes = newTotalQuizzes,
                publicProfile = true
            ).toWriteMap()
            db.collection("leaderboard").document(uid).set(lbPayload).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun claimDailyLoginReward(profile: UserProfile): Result<Long> {
        val uid = requireUserId()
        val today = SampleQuestionBank.todayDateKey()
        if (profile.lastDailyRewardDate == today) {
            return Result.failure(IllegalStateException("Daily login reward already claimed today."))
        }
        return try {
            val bonusXp = 100L + (profile.currentStreak.coerceAtMost(7L) * 20L)
            val newXp = profile.xp + bonusXp
            val newLevel = (newXp / 500L) + 1L
            val newStreak = profile.currentStreak + 1L
            val newLongest = maxOf(profile.longestStreak, newStreak)

            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to newXp,
                    "weeklyXp" to (profile.weeklyXp + bonusXp),
                    "monthlyXp" to (profile.monthlyXp + bonusXp),
                    "level" to newLevel,
                    "currentStreak" to newStreak,
                    "longestStreak" to newLongest,
                    "lastDailyRewardDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            db.collection("leaderboard").document(uid).update(
                mapOf(
                    "xp" to newXp,
                    "weeklyXp" to (profile.weeklyXp + bonusXp),
                    "monthlyXp" to (profile.monthlyXp + bonusXp),
                    "level" to newLevel,
                    "currentStreak" to newStreak,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(bonusXp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun toggleFavoriteCategory(profile: UserProfile, categoryId: String): Result<Unit> {
        val uid = requireUserId()
        return try {
            val updated = if (categoryId in profile.favoriteCategories) {
                profile.favoriteCategories - categoryId
            } else {
                (profile.favoriteCategories + categoryId).take(20)
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "favoriteCategories" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateUsername(newUsername: String): Result<Unit> {
        val uid = requireUserId()
        val clean = newUsername.trim().take(40)
        if (clean.isBlank()) return Result.failure(IllegalArgumentException("Username cannot be empty"))
        return try {
            db.collection("users").document(uid).update(
                mapOf("username" to clean, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            db.collection("leaderboard").document(uid).update(
                mapOf("username" to clean, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun addFriend(profile: UserProfile, friendUid: String): Result<Unit> {
        val uid = requireUserId()
        val clean = friendUid.trim()
        if (clean.isBlank() || clean == uid) {
            return Result.failure(IllegalArgumentException("Enter a valid friend User ID."))
        }
        return try {
            val updated = (profile.friendUids + clean).distinct().take(50)
            db.collection("users").document(uid).update(
                mapOf(
                    "friendUids" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun saveCustomQuiz(
        title: String,
        description: String,
        categoryId: String,
        difficulty: Difficulty,
        questions: List<QuizQuestion>,
        official: Boolean
    ): Result<String> {
        return upsertCreatedQuiz(
            existingQuizId = null,
            existingShareCode = null,
            creatorName = auth.currentUser?.displayName ?: "Creator",
            title = title,
            description = description,
            coverImageUrl = null,
            categoryId = categoryId,
            difficulty = difficulty,
            tags = emptyList(),
            estimatedDurationMin = ((questions.size * difficulty.secondsPerQuestion) / 60).coerceAtLeast(2),
            status = QuizStatus.PUBLISHED,
            visibility = QuizVisibility.PUBLIC,
            language = "English",
            targetAudience = "General",
            questions = questions,
            official = official
        ).map { it.first }
    }

    suspend fun upsertCreatedQuiz(
        existingQuizId: String?,
        existingShareCode: String?,
        creatorName: String,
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
        official: Boolean = false
    ): Result<Pair<String, String>> {
        val uid = requireUserId()
        val cleanTitle = title.trim().take(120)
        if (cleanTitle.length < 2) {
            return Result.failure(IllegalArgumentException("Title must be at least 2 characters."))
        }
        val validQuestions = questions.filter { it.prompt.isNotBlank() && it.options.any { opt -> opt.isNotBlank() } }
        if (validQuestions.isEmpty()) {
            return Result.failure(IllegalArgumentException("Add at least 1 valid question before saving."))
        }

        val quizId = existingQuizId?.takeIf { it.isNotBlank() }
            ?: "qz_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val shareCode = existingShareCode?.takeIf { it.length >= 4 }
            ?: "FK${UUID.randomUUID().toString().replace("-", "").uppercase().take(6)}"

        val cleanTags = tags.map { it.trim().take(24) }.filter { it.isNotBlank() }.distinct().take(12)
        val cleanQuestions = validQuestions.take(30).map { it.toFirestoreMap() }
        val isExplorePublished = status == QuizStatus.PUBLISHED && visibility == QuizVisibility.PUBLIC
        val cleanCover = coverImageUrl?.trim()?.take(145_000) ?: ""

        return try {
            val docRef = db.collection("custom_quizzes").document(quizId)
            val existingSnap = if (existingQuizId != null) docRef.get().await() else null

            if (existingSnap != null && existingSnap.exists()) {
                val updatePayload = mapOf(
                    "creatorName" to creatorName.trim().take(40).ifBlank { "Creator" },
                    "title" to cleanTitle,
                    "description" to description.trim().take(500),
                    "coverImageUrl" to cleanCover,
                    "categoryId" to categoryId.trim().take(64).ifBlank { "general_knowledge" },
                    "difficulty" to difficulty.label,
                    "tags" to cleanTags,
                    "estimatedDurationMin" to estimatedDurationMin.coerceIn(1, 180).toLong(),
                    "status" to status.name,
                    "visibility" to visibility.name,
                    "shareCode" to shareCode,
                    "language" to language.trim().take(40).ifBlank { "English" },
                    "targetAudience" to targetAudience.trim().take(60).ifBlank { "General" },
                    "published" to isExplorePublished,
                    "questionCount" to cleanQuestions.size.toLong(),
                    "questions" to cleanQuestions,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mapOf(
                    "creatorId" to uid,
                    "creatorName" to creatorName.trim().take(40).ifBlank { "Creator" },
                    "title" to cleanTitle,
                    "description" to description.trim().take(500),
                    "coverImageUrl" to cleanCover,
                    "categoryId" to categoryId.trim().take(64).ifBlank { "general_knowledge" },
                    "difficulty" to difficulty.label,
                    "tags" to cleanTags,
                    "estimatedDurationMin" to estimatedDurationMin.coerceIn(1, 180).toLong(),
                    "status" to status.name,
                    "visibility" to visibility.name,
                    "shareCode" to shareCode,
                    "language" to language.trim().take(40).ifBlank { "English" },
                    "targetAudience" to targetAudience.trim().take(60).ifBlank { "General" },
                    "official" to official,
                    "published" to isExplorePublished,
                    "questionCount" to cleanQuestions.size.toLong(),
                    "questions" to cleanQuestions,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            }

            syncShareLinkDoc(
                shareCode = shareCode,
                quizId = quizId,
                creatorId = uid,
                title = cleanTitle,
                active = status == QuizStatus.PUBLISHED
            )

            Result.success(quizId to shareCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "custom_quizzes/$quizId")
            Result.failure(e)
        }
    }

    private suspend fun syncShareLinkDoc(
        shareCode: String,
        quizId: String,
        creatorId: String,
        title: String,
        active: Boolean
    ) {
        val linkRef = db.collection("quiz_links").document(shareCode)
        val snap = linkRef.get().await()
        if (snap.exists()) {
            linkRef.update(
                mapOf(
                    "quizId" to quizId,
                    "title" to title.take(120).ifBlank { "FicKle Quiz" },
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            linkRef.set(
                mapOf(
                    "shareCode" to shareCode,
                    "quizId" to quizId,
                    "creatorId" to creatorId,
                    "title" to title.take(120).ifBlank { "FicKle Quiz" },
                    "active" to active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun updateQuizLifecycle(
        quizId: String,
        shareCode: String,
        title: String,
        status: QuizStatus,
        visibility: QuizVisibility
    ): Result<Unit> {
        val uid = requireUserId()
        val cleanCode = shareCode.takeIf { it.length >= 4 }
            ?: "FK${UUID.randomUUID().toString().replace("-", "").uppercase().take(6)}"
        val isExplorePublished = status == QuizStatus.PUBLISHED && visibility == QuizVisibility.PUBLIC
        return try {
            db.collection("custom_quizzes").document(quizId).update(
                mapOf(
                    "status" to status.name,
                    "visibility" to visibility.name,
                    "shareCode" to cleanCode,
                    "published" to isExplorePublished,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncShareLinkDoc(
                shareCode = cleanCode,
                quizId = quizId,
                creatorId = uid,
                title = title,
                active = status == QuizStatus.PUBLISHED
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "custom_quizzes/$quizId")
            Result.failure(e)
        }
    }

    suspend fun deleteCustomQuiz(quizId: String, shareCode: String? = null): Result<Unit> {
        requireUserId()
        return try {
            db.collection("custom_quizzes").document(quizId).delete().await()
            if (!shareCode.isNullOrBlank()) {
                runCatching { db.collection("quiz_links").document(shareCode).delete().await() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "custom_quizzes/$quizId")
            Result.failure(e)
        }
    }

    suspend fun resolveQuizByCodeOrLink(input: String): Result<CustomQuizDoc> {
        val uid = requireUserId()
        val raw = input.trim().trimEnd('/')
        val extracted = raw
            .substringAfterLast("/")
            .substringBefore("?")
            .trim()
        if (extracted.length < 4 || !extracted.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid quiz share code or link."))
        }

        return try {
            val upperCode = extracted.uppercase()
            val linkSnap = if (upperCode.length <= 24) {
                db.collection("quiz_links").document(upperCode).get().await()
            } else null
            val targetQuizId = if (linkSnap != null && linkSnap.exists()) {
                val link = linkSnap.toObject(QuizShareLink::class.java)
                if (link == null || (!link.active && link.creatorId != uid)) {
                    return Result.failure(IllegalStateException("This shared quiz is currently unpublished or unavailable."))
                }
                link.quizId
            } else {
                extracted
            }

            val quizSnap = db.collection("custom_quizzes").document(targetQuizId).get().await()
            val quiz = quizSnap.toObject(CustomQuizDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Quiz \"$extracted\" was not found."))

            if (quiz.resolvedStatus != QuizStatus.PUBLISHED && quiz.creatorId != uid) {
                return Result.failure(IllegalStateException("This quiz is not published yet."))
            }
            Result.success(quiz)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "quiz_links/$extracted")
            Result.failure(e)
        }
    }

    suspend fun recordQuizAnalyticsAttempt(
        quizId: String,
        quizCreatorId: String,
        username: String,
        summary: QuizResultSummary
    ): Result<Unit> {
        val uid = requireUserId()
        val attemptId = "qa_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val questionResults = summary.reviews.take(50).map { review ->
            mapOf(
                "questionId" to review.question.id.ifBlank { "q_${review.question.prompt.hashCode()}" },
                "prompt" to review.question.prompt.take(200),
                "isCorrect" to review.isCorrect
            )
        }
        return try {
            val payload = mapOf(
                "quizId" to quizId.take(128),
                "quizCreatorId" to quizCreatorId.take(128),
                "userId" to uid,
                "username" to username.trim().take(40).ifBlank { "Player" },
                "scorePercent" to summary.accuracyPercent.coerceIn(0, 100).toLong(),
                "scorePoints" to summary.score.coerceAtLeast(0).toLong(),
                "correctCount" to summary.correctCount.coerceIn(0, summary.totalQuestions).toLong(),
                "totalQuestions" to summary.totalQuestions.coerceIn(1, 100).toLong(),
                "timeTakenSec" to summary.timeTakenSec.coerceAtLeast(0).toLong(),
                "questionResults" to questionResults,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("quiz_attempts").document(attemptId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "quiz_attempts/$attemptId")
            Result.failure(e)
        }
    }

    suspend fun createChallengeRoom(
        hostProfile: UserProfile,
        mode: GameMode,
        categoryId: String,
        difficulty: Difficulty,
        questions: List<QuizQuestion>
    ): Result<ChallengeRoom> {
        val uid = requireUserId()
        val roomCode = "FK" + UUID.randomUUID().toString().replace("-", "").uppercase().take(4)
        return try {
            val payload = mapOf(
                "hostId" to uid,
                "hostName" to hostProfile.username.take(40).ifBlank { "Host" },
                "memberUids" to listOf(uid),
                "mode" to if (mode == GameMode.TOPIC_BATTLE) "TOPIC_BATTLE" else "FRIEND_CHALLENGE",
                "categoryId" to categoryId,
                "difficulty" to difficulty.label,
                "status" to "WAITING",
                "hostScore" to 0L,
                "guestScore" to 0L,
                "hostFinished" to false,
                "guestFinished" to false,
                "joinable" to true,
                "questions" to questions.take(20).map { it.toFirestoreMap() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("challenge_rooms").document(roomCode).set(payload).await()
            val snap = db.collection("challenge_rooms").document(roomCode).get().await()
            val room = snap.toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: ChallengeRoom(id = roomCode, hostId = uid, hostName = hostProfile.username, memberUids = listOf(uid))
            Result.success(room)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "challenge_rooms/$roomCode")
            Result.failure(e)
        }
    }

    suspend fun joinChallengeRoom(roomCode: String, guestProfile: UserProfile): Result<ChallengeRoom> {
        val uid = requireUserId()
        val cleanCode = roomCode.trim().uppercase()
        if (cleanCode.length < 4 || !cleanCode.matches(Regex("^[A-Za-z0-9_\\-]+$"))) {
            return Result.failure(IllegalArgumentException("Invalid room code format."))
        }
        return try {
            val docRef = db.collection("challenge_rooms").document(cleanCode)
            val snap = docRef.get().await()
            val room = snap.toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Room $cleanCode not found."))

            if (room.hostId == uid) {
                return Result.success(room)
            }
            if (room.status != "WAITING" || !room.joinable || room.guestId != null) {
                return Result.failure(IllegalStateException("Room $cleanCode is no longer open."))
            }

            docRef.update(
                mapOf(
                    "guestId" to uid,
                    "guestName" to guestProfile.username.take(40).ifBlank { "Challenger" },
                    "memberUids" to listOf(room.hostId, uid),
                    "status" to "ACTIVE",
                    "joinable" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val updated = docRef.get().await()
                .toObject(ChallengeRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: room
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/$cleanCode")
            Result.failure(e)
        }
    }

    suspend fun submitChallengeScore(roomCode: String, score: Int): Result<Unit> {
        val uid = requireUserId()
        return try {
            val docRef = db.collection("challenge_rooms").document(roomCode)
            val snap = docRef.get().await()
            val room = snap.toObject(ChallengeRoom::class.java) ?: return Result.failure(IllegalStateException("Room missing"))
            if (room.status == "FINISHED") return Result.success(Unit)

            val isHost = room.hostId == uid
            val bothDone = if (isHost) room.guestFinished else room.hostFinished
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isHost) {
                updates["hostScore"] = score.toLong()
                updates["hostFinished"] = true
            } else {
                updates["guestScore"] = score.toLong()
                updates["guestFinished"] = true
            }
            if (bothDone) {
                updates["status"] = "FINISHED"
                updates["joinable"] = false
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "challenge_rooms/$roomCode")
            Result.failure(e)
        }
    }

    suspend fun reportQuestion(
        reporterName: String,
        question: QuizQuestion,
        quizTitle: String,
        reason: String
    ): Result<Unit> {
        val uid = requireUserId()
        val cleanReason = reason.trim().take(300)
        if (cleanReason.length < 3) {
            return Result.failure(IllegalArgumentException("Please enter at least 3 characters describing the issue."))
        }
        val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        return try {
            val payload = mapOf(
                "reporterId" to uid,
                "reporterName" to reporterName.take(40).ifBlank { "Player" },
                "questionId" to question.id.take(128).ifBlank { "q_unknown" },
                "questionPrompt" to question.prompt.take(300),
                "quizTitle" to quizTitle.take(120),
                "reason" to cleanReason,
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("reported_questions").document(reportId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reported_questions/$reportId")
            Result.failure(e)
        }
    }

    // --- ADMIN METHODS ---

    fun observeAllReportsAdmin(userId: String): Flow<List<ReportedQuestion>> = flow {
        require(userId.isNotBlank())
        emitAll(
            db.collection("reported_questions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ReportedQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { handleFlowError(it, OperationType.LIST, "reported_questions", userId) }
        )
    }

    fun observeAllUsersAdmin(userId: String): Flow<List<UserProfile>> = flow {
        require(userId.isNotBlank())
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.xp }
                }
                .catch { handleFlowError(it, OperationType.LIST, "users", userId) }
        )
    }

    suspend fun resolveReportAdmin(reportId: String, status: String): Result<Unit> {
        requireUserId()
        return try {
            db.collection("reported_questions").document(reportId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "reported_questions/$reportId")
            Result.failure(e)
        }
    }

    suspend fun upsertCategoryAdmin(
        id: String?,
        name: String,
        description: String,
        iconKey: String,
        accentHex: String
    ): Result<Unit> {
        val uid = requireUserId()
        val docId = id?.takeIf { it.isNotBlank() } ?: "cat_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        return try {
            val payload = mapOf(
                "name" to name.trim().take(60),
                "description" to description.trim().take(200),
                "iconKey" to iconKey.trim().take(40).ifBlank { "sparkles" },
                "accentHex" to accentHex.trim().ifBlank { "#8B5CF6" },
                "active" to true,
                "updatedBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("categories").document(docId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "categories/$docId")
            Result.failure(e)
        }
    }

    suspend fun deleteCategoryAdmin(categoryId: String): Result<Unit> {
        requireUserId()
        return try {
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "categories/$categoryId")
            Result.failure(e)
        }
    }

    suspend fun resetLeaderboardEntryAdmin(targetUserId: String): Result<Unit> {
        requireUserId()
        return try {
            db.collection("leaderboard").document(targetUserId).update(
                mapOf(
                    "xp" to 0L,
                    "weeklyXp" to 0L,
                    "monthlyXp" to 0L,
                    "level" to 1L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "leaderboard/$targetUserId")
            Result.failure(e)
        }
    }

    private fun handleFlowError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        userId: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, operationType, path)
        } else {
            Log.w(TAG, "Stream error on $path", error)
        }
        throw error
    }
}
