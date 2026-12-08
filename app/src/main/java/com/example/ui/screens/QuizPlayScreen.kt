package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddAlarm
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Filter2
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.CreatorQuestionFormat
import com.example.model.GameMode
import com.example.model.QuizQuestion
import com.example.ui.components.EditorialPrimaryButton
import com.example.ui.components.FicKleBrandLogo
import com.example.ui.theme.LocalFicKleColors
import com.example.viewmodel.QuizGameUiState

@Composable
fun QuizPlayScreen(
    state: QuizGameUiState,
    onSelectAnswer: (Int) -> Unit,
    onSubmitMultiSelect: () -> Unit,
    onNextQuestion: () -> Unit,
    onSkipQuestion: () -> Unit,
    onUseFiftyFifty: () -> Unit,
    onUseExtraTime: () -> Unit,
    onUseHint: () -> Unit,
    onReportQuestion: (QuizQuestion, String) -> Unit,
    onExitQuiz: () -> Unit
) {
    val ext = LocalFicKleColors.current
    var showExitConfirm by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }

    BackHandler { showExitConfirm = true }

    val question = state.currentQuestion
    val progressTarget = if (state.questions.isEmpty()) 0f else (state.currentIndex + 1).toFloat() / state.questions.size
    val animatedProgress by animateFloatAsState(targetValue = progressTarget, label = "quizProgress")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 740.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { showExitConfirm = true }, modifier = Modifier.testTag("quiz_exit_button")) {
                    Icon(Icons.Default.Close, contentDescription = "Exit Quiz")
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    FicKleBrandLogo(
                        height = 18.dp,
                        contentDescription = "FicKle",
                        modifier = Modifier
                            .alpha(0.9f)
                            .testTag("quiz_header_brand_logo")
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.quizTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.gameMode.title} • ${state.difficulty.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.blueAccent
                    )
                }

                IconButton(
                    onClick = { showReportDialog = true },
                    enabled = question != null
                ) {
                    Icon(Icons.Default.Flag, contentDescription = "Report Question", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress Bar + Question Indicator + Timer + Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Q${state.currentIndex + 1} / ${state.questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.currentStreakInRun >= 2) {
                        Surface(shape = RoundedCornerShape(6.dp), color = ext.coralAccent.copy(alpha = 0.16f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = ext.coralAccent, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("${state.currentStreakInRun}x", style = MaterialTheme.typography.labelSmall, color = ext.coralAccent)
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (state.secondsRemaining <= 5) ext.incorrectContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (state.secondsRemaining <= 5) ext.incorrect else ext.cardBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                Icons.Default.Timer,
                                contentDescription = "Timer",
                                tint = if (state.secondsRemaining <= 5) ext.incorrect else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${state.secondsRemaining}s",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (state.secondsRemaining <= 5) ext.incorrect else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ext.limeAccent,
                        border = BorderStroke(1.dp, ext.inkText)
                    ) {
                        Text(
                            text = "${state.score} pts",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.inkText,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                color = ext.inkText,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Lifelines Row
            val canFiftyFifty = state.fiftyFiftyRemaining > 0 &&
                !state.isAnswerRevealed &&
                (question?.shuffledOptions?.size ?: 0) > 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LifelineButton(
                    icon = Icons.Default.Filter2,
                    label = "50:50 (${state.fiftyFiftyRemaining})",
                    enabled = canFiftyFifty,
                    onClick = onUseFiftyFifty,
                    modifier = Modifier.weight(1f).testTag("lifeline_5050")
                )
                LifelineButton(
                    icon = Icons.Default.AddAlarm,
                    label = "+15s (${state.extraTimeRemaining})",
                    enabled = state.extraTimeRemaining > 0 && !state.isAnswerRevealed && state.gameMode != GameMode.TIME_ATTACK,
                    onClick = onUseExtraTime,
                    modifier = Modifier.weight(1f).testTag("lifeline_extra_time")
                )
                LifelineButton(
                    icon = Icons.Default.Lightbulb,
                    label = "Hint (${state.hintRemaining})",
                    enabled = state.hintRemaining > 0 && !state.isAnswerRevealed,
                    onClick = onUseHint,
                    modifier = Modifier.weight(1f).testTag("lifeline_hint")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (question != null) {
                val isMultiSelect = question.original.formatEnum == CreatorQuestionFormat.MULTIPLE_SELECT
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Question Card
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = question.original.formatEnum.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.blueAccent
                                )
                                Text(
                                    text = "${question.original.points} PTS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = question.original.prompt,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (!question.original.imageUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = question.original.imageUri,
                                    contentDescription = "Question visual",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }

                            AnimatedVisibility(visible = !state.activeHintText.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ext.limeAccent.copy(alpha = 0.35f),
                                    border = BorderStroke(1.dp, ext.inkText),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = ext.inkText, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Hint: ${state.activeHintText}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ext.inkText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Options (Single Choice, Multiple Select, True/False, Image-Based)
                    val letters = listOf("A", "B", "C", "D")
                    question.shuffledOptions.forEachIndexed { idx, optionText ->
                        val isEliminated = idx in state.eliminatedOptionIndices
                        val isSelected = if (isMultiSelect) {
                            idx in state.selectedOptionIndices
                        } else {
                            state.selectedOptionIndex == idx
                        }
                        val isCorrectOption = idx in question.correctShuffledIndices

                        val targetBg = when {
                            !state.isAnswerRevealed && isSelected -> ext.limeAccent.copy(alpha = 0.35f)
                            !state.isAnswerRevealed -> MaterialTheme.colorScheme.surface
                            isCorrectOption -> ext.correctContainer
                            isSelected && !isCorrectOption -> ext.incorrectContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val targetBorder = when {
                            !state.isAnswerRevealed && isSelected -> ext.inkText
                            !state.isAnswerRevealed -> ext.cardBorder
                            isCorrectOption -> ext.correct
                            isSelected && !isCorrectOption -> ext.incorrect
                            else -> ext.cardBorder
                        }
                        val bgColor by animateColorAsState(targetBg, label = "optBg")
                        val borderColor by animateColorAsState(targetBorder, label = "optBorder")

                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = bgColor),
                            border = BorderStroke(
                                if ((state.isAnswerRevealed && (isCorrectOption || isSelected)) || isSelected) 1.5.dp else 1.dp,
                                borderColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (isEliminated) 0.3f else 1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !state.isAnswerRevealed && !isEliminated) {
                                    onSelectAnswer(idx)
                                }
                                .testTag("quiz_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    if (isMultiSelect) {
                                        Icon(
                                            imageVector = if (isSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                            contentDescription = null,
                                            tint = if (isSelected) ext.inkText else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (state.isAnswerRevealed && isCorrectOption) ext.correct else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = letters.getOrElse(idx) { "${idx + 1}" },
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (state.isAnswerRevealed && isCorrectOption) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (state.isAnswerRevealed && isCorrectOption) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = ext.correct)
                                }
                            }
                        }
                    }

                    // Multi-Select Submit Button
                    if (isMultiSelect && !state.isAnswerRevealed) {
                        EditorialPrimaryButton(
                            text = "Check Selected Answers (${state.selectedOptionIndices.size})",
                            useLimeAccent = true,
                            enabled = state.selectedOptionIndices.isNotEmpty(),
                            onClick = onSubmitMultiSelect,
                            modifier = Modifier.fillMaxWidth().testTag("quiz_submit_multi_button")
                        )
                    }

                    // Explanation Drawer after Answer
                    AnimatedVisibility(visible = state.isAnswerRevealed) {
                        val lastReview = state.reviews.lastOrNull()
                        val wasRight = lastReview?.isCorrect == true
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (wasRight) ext.correctContainer else ext.incorrectContainer
                            ),
                            border = BorderStroke(1.dp, if (wasRight) ext.correct else ext.incorrect),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = when {
                                        wasRight -> "Spot on! +XP earned"
                                        state.selectedOptionIndices.isEmpty() && state.selectedOptionIndex == null -> "Time's up!"
                                        else -> "Not quite!"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (wasRight) ext.correct else ext.incorrect,
                                    fontWeight = FontWeight.Bold
                                )
                                val correctText = question.correctShuffledIndices
                                    .mapNotNull { question.shuffledOptions.getOrNull(it) }
                                    .joinToString(", ")
                                Text(
                                    text = "Correct answer: $correctText",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (question.original.explanation.isNotBlank()) {
                                    Text(
                                        text = question.original.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (state.isAnswerRevealed) {
                val isSurvivalEnd = state.gameMode == GameMode.SURVIVAL &&
                    state.reviews.lastOrNull()?.isCorrect == false
                val isLast = state.currentIndex + 1 >= state.questions.size || isSurvivalEnd
                EditorialPrimaryButton(
                    text = if (isLast) "See Results" else "Next Question",
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    useLimeAccent = true,
                    onClick = onNextQuestion,
                    modifier = Modifier.fillMaxWidth().testTag("quiz_next_button")
                )
            } else {
                OutlinedButton(
                    onClick = onSkipQuestion,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quiz_skip_button")
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Skip Question")
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Leave Quiz?") },
            text = { Text("Your current run progress will be lost if you exit now.") },
            confirmButton = {
                Button(onClick = {
                    showExitConfirm = false
                    onExitQuiz()
                }) { Text("Leave") }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Keep Playing") }
            }
        )
    }

    if (showReportDialog && question != null) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Report Question") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tell our admins what is wrong with this question:")
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        placeholder = { Text("e.g., Incorrect answer key or typo") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportQuestion(question.original, reportReason)
                        reportReason = ""
                        showReportDialog = false
                    },
                    enabled = reportReason.trim().length >= 3
                ) { Text("Submit Report") }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun LifelineButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFicKleColors.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (enabled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, if (enabled) ext.inkText else ext.cardBorder),
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) ext.blueAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
