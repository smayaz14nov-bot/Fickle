package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AchievementBadge
import com.example.model.ChallengeRoom
import com.example.model.QuizResultSummary
import com.example.ui.components.EditorialPrimaryButton
import com.example.ui.components.FicKleBrandFooter
import com.example.ui.components.FicKleBrandLogo
import com.example.ui.components.categoryIconForKey
import com.example.ui.theme.LocalFicKleColors

@Composable
fun QuizResultScreen(
    summary: QuizResultSummary,
    unlockedBadges: List<AchievementBadge>,
    activeRoom: ChallengeRoom?,
    onPlayAgain: () -> Unit,
    onTryAnotherQuiz: () -> Unit,
    onChallengeFriend: () -> Unit,
    onReturnHome: () -> Unit
) {
    BackHandler(onBack = onReturnHome)
    val ext = LocalFicKleColors.current
    val context = LocalContext.current
    var showReviewList by remember { mutableStateOf(false) }

    val performanceTitle = when {
        summary.accuracyPercent >= 90 -> "Mastermind Performance"
        summary.accuracyPercent >= 70 -> "Sharp & Fast"
        summary.accuracyPercent >= 50 -> "Solid Effort"
        else -> "Keep Training"
    }
    val performanceAnalysis = when {
        summary.accuracyPercent >= 90 -> "Outstanding precision and pace! You cleared ${summary.difficulty.label} mode with a ${summary.maxStreakInRun}x streak."
        summary.accuracyPercent >= 70 -> "Strong instincts. Review the explanations below to push for a 100% Perfect Score badge."
        summary.accuracyPercent >= 50 -> "Good foundation. Using 50:50 or Hint lifelines on tricky prompts can preserve your streak."
        else -> "Every run adds XP. Try Easy or Medium mode to warm up and build momentum."
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FicKleBrandLogo(
                        height = 26.dp,
                        contentDescription = "FicKle",
                        onClick = onReturnHome
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.limeAccent,
                        border = BorderStroke(1.dp, ext.inkText),
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = "Trophy", tint = ext.inkText, modifier = Modifier.size(34.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(performanceTitle, style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${summary.quizTitle} • ${summary.gameMode.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.blueAccent
                    )
                }
            }

            // Score & Breakdown Card
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("FINAL SCORE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${summary.score}", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ext.limeAccent,
                                border = BorderStroke(1.dp, ext.inkText)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.Bolt, contentDescription = null, tint = ext.inkText, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("+${summary.totalXpEarned} XP", style = MaterialTheme.typography.titleMedium, color = ext.inkText, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        HorizontalDivider(color = ext.cardBorder)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ResultMetric("Correct", "${summary.correctCount}", ext.correct)
                            ResultMetric("Wrong", "${summary.incorrectCount}", ext.incorrect)
                            ResultMetric("Accuracy", "${summary.accuracyPercent}%", ext.blueAccent)
                            ResultMetric("Time", "${summary.timeTakenSec}s", MaterialTheme.colorScheme.onSurface)
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "XP Breakdown: Base ${summary.baseXp} + Speed ${summary.speedBonusXp} + Streak ${summary.streakBonusXp} + Difficulty ${summary.difficultyBonusXp}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Room battle status if multiplayer
            if (activeRoom != null && summary.roomCode == activeRoom.id) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.blueAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Room ${activeRoom.id} Scoreboard", style = MaterialTheme.typography.titleMedium, color = ext.blueAccent)
                            Text("${activeRoom.hostName}: ${activeRoom.hostScore} pts ${if (activeRoom.hostFinished) "(Finished)" else "(Playing)"}")
                            if (!activeRoom.guestName.isNullOrBlank()) {
                                Text("${activeRoom.guestName}: ${activeRoom.guestScore} pts ${if (activeRoom.guestFinished) "(Finished)" else "(Playing)"}")
                            } else {
                                Text("Waiting for a friend to join room ${activeRoom.id}.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Newly Unlocked Badges
            if (unlockedBadges.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = ext.limeAccent.copy(alpha = 0.25f)),
                        border = BorderStroke(1.dp, ext.inkText),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("New Achievements Unlocked", style = MaterialTheme.typography.titleLarge)
                            unlockedBadges.forEach { badge ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(categoryIconForKey(badge.iconKey), contentDescription = badge.title, tint = ext.inkText, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(badge.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("${badge.description} (+${badge.xpBonus} XP)", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Performance Analysis
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Performance Analysis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(performanceAnalysis, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Action Buttons
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        EditorialPrimaryButton(
                            text = "Play Again",
                            icon = Icons.Default.Replay,
                            useLimeAccent = true,
                            onClick = onPlayAgain,
                            modifier = Modifier.weight(1f).testTag("result_play_again")
                        )
                        Button(
                            onClick = onTryAnotherQuiz,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("result_try_another")
                        ) {
                            Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Explore")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showReviewList = !showReviewList },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("result_review_answers")
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showReviewList) "Hide Review" else "Review Answers")
                        }
                        OutlinedButton(
                            onClick = {
                                val msg = "I scored ${summary.score} pts (${summary.accuracyPercent}% accuracy) on ${summary.quizTitle} in FicKle! Think Fast. Guess Smart."
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, msg)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(intent, "Challenge a Friend"))
                                onChallengeFriend()
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("result_challenge_friend")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Challenge")
                        }
                    }

                    OutlinedButton(
                        onClick = onReturnHome,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("result_return_home")
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Return Home")
                    }
                }
            }

            if (showReviewList) {
                itemsIndexed(summary.reviews) { index, rev ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (rev.isCorrect) ext.correct else ext.incorrect),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (rev.isCorrect) ext.correct else ext.incorrect,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Q${index + 1}. ${rev.question.prompt}", style = MaterialTheme.typography.titleMedium)
                            }
                            val userAnswer = if (rev.selectedIndices.isNotEmpty()) {
                                rev.selectedIndices.mapNotNull { rev.shuffledOptions.getOrNull(it) }.joinToString(", ")
                            } else if (rev.wasSkipped) {
                                "Skipped"
                            } else {
                                "Timed out"
                            }
                            val correctAnswer = rev.correctShuffledIndices
                                .mapNotNull { rev.shuffledOptions.getOrNull(it) }
                                .joinToString(", ")
                            Text("Your answer: $userAnswer", style = MaterialTheme.typography.bodyMedium, color = if (rev.isCorrect) ext.correct else ext.incorrect)
                            Text("Correct: $correctAnswer", style = MaterialTheme.typography.bodyMedium, color = ext.correct, fontWeight = FontWeight.SemiBold)
                            if (rev.question.explanation.isNotBlank()) {
                                Text(rev.question.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item { FicKleBrandFooter(onLogoClick = onReturnHome) }
        }
    }
}

@Composable
private fun ResultMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
