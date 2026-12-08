package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CustomQuizDoc
import com.example.model.QuestionAnalyticsItem
import com.example.model.QuizAnalyticsSummary
import com.example.ui.components.FicKleBrandFooter
import com.example.ui.components.FicKleBrandLogo
import com.example.ui.components.QuizShareDialog
import com.example.ui.theme.LocalFicKleColors

@Composable
fun QuizAnalyticsScreen(
    quiz: CustomQuizDoc,
    analytics: QuizAnalyticsSummary?,
    onEditQuiz: () -> Unit,
    onPlayQuiz: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val ext = LocalFicKleColors.current
    var showShareDialog by remember { mutableStateOf(false) }

    val totalAttempts = analytics?.totalAttempts ?: 0
    val uniqueParticipants = analytics?.uniqueParticipants ?: 0
    val avgPercent = analytics?.averageScorePercent ?: 0
    val avgTimeSec = analytics?.averageCompletionSec ?: 0
    val hardest = analytics?.mostDifficultQuestion
    val questionStats: List<QuestionAnalyticsItem> = analytics?.questionStats
        ?: quiz.parsedQuestions().mapIndexed { idx, q ->
            QuestionAnalyticsItem(
                questionId = q.id.ifBlank { "q_$idx" },
                prompt = q.prompt,
                attemptCount = 0,
                correctCount = 0
            )
        }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("analytics_list"),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FicKleBrandLogo(
                        height = 22.dp,
                        contentDescription = "FicKle Analytics",
                        onClick = onBack,
                        modifier = Modifier.testTag("analytics_brand_logo")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                            Column {
                                Text("QUIZ ANALYTICS", style = MaterialTheme.typography.labelSmall, color = ext.blueAccent)
                                Text(quiz.title, style = MaterialTheme.typography.headlineLarge)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ext.limeAccent,
                            border = BorderStroke(1.dp, ext.inkText)
                        ) {
                            Text(
                                text = quiz.resolvedStatus.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.inkText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Action strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onEditQuiz, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit")
                    }
                    OutlinedButton(onClick = onPlayQuiz, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Attempt")
                    }
                    Button(
                        onClick = { showShareDialog = true },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.limeAccent, contentColor = ext.inkText),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }

            // KPI 2x2 Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AnalyticsKpiCard(
                            label = "Total Attempts",
                            value = "$totalAttempts",
                            accent = ext.inkText,
                            modifier = Modifier.weight(1f).testTag("analytics_total_attempts")
                        )
                        AnalyticsKpiCard(
                            label = "Unique Participants",
                            value = "$uniqueParticipants",
                            accent = ext.blueAccent,
                            modifier = Modifier.weight(1f).testTag("analytics_unique_participants")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AnalyticsKpiCard(
                            label = "Average Score",
                            value = if (totalAttempts == 0) "—" else "$avgPercent%",
                            accent = ext.correct,
                            modifier = Modifier.weight(1f).testTag("analytics_avg_score")
                        )
                        AnalyticsKpiCard(
                            label = "Avg Completion Time",
                            value = if (totalAttempts == 0) "—" else "${avgTimeSec}s",
                            accent = ext.coralAccent,
                            modifier = Modifier.weight(1f).testTag("analytics_avg_time")
                        )
                    }
                }
            }

            // Most Difficult Question Spotlight
            if (hardest != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = ext.incorrectContainer),
                        border = BorderStroke(1.dp, ext.coralAccent),
                        modifier = Modifier.fillMaxWidth().testTag("analytics_hardest_question")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = ext.coralAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "MOST DIFFICULT QUESTION (${hardest.correctPercent}% CORRECT)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.coralAccent
                                )
                            }
                            Text(
                                text = hardest.prompt,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${hardest.correctCount} of ${hardest.attemptCount} attempts answered correctly",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Question-wise Accuracy Breakdown
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Question-by-Question Accuracy", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = if (totalAttempts == 0) {
                            "No attempts recorded yet. Share or play this quiz to populate live statistics."
                        } else {
                            "Percentage of correct answers across $totalAttempts total attempts."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            itemsIndexed(questionStats) { idx, qStat ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "Q${idx + 1}. ${qStat.prompt}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (qStat.attemptCount == 0) "—" else "${qStat.correctPercent}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (qStat.correctPercent >= 60) ext.correct else ext.coralAccent
                            )
                        }
                        LinearProgressIndicator(
                            progress = { if (qStat.attemptCount == 0) 0f else qStat.correctPercent / 100f },
                            color = if (qStat.correctPercent >= 60) ext.correct else ext.coralAccent,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                        HorizontalDivider(color = ext.cardBorder)
                        Text(
                            text = "${qStat.correctCount} correct out of ${qStat.attemptCount} responses",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                FicKleBrandFooter(onLogoClick = onBack)
            }
        }
    }

    if (showShareDialog) {
        QuizShareDialog(
            quiz = quiz,
            onDismiss = { showShareDialog = false },
            onCopied = onShowMessage
        )
    }
}

@Composable
private fun AnalyticsKpiCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalFicKleColors.current
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium,
                color = accent
            )
        }
    }
}
