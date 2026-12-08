package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CreatorQuestionFormat
import com.example.model.Difficulty
import com.example.model.QuizQuestion
import com.example.ui.components.EditorialPrimaryButton
import com.example.ui.components.FicKleBrandFooter
import com.example.ui.components.FicKleBrandLogo
import com.example.ui.theme.LocalFicKleColors
import com.example.viewmodel.AiGeneratorUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiGeneratorScreen(
    aiState: AiGeneratorUiState,
    onGenerate: (
        topic: String,
        difficulty: Difficulty,
        count: Int,
        format: CreatorQuestionFormat,
        language: String,
        targetAudience: String
    ) -> Unit,
    onReset: () -> Unit,
    onSaveQuiz: (asDraft: Boolean) -> Unit,
    onEditInWorkspace: (AiGeneratorUiState.Ready) -> Unit,
    onPlayGenerated: (String, Difficulty, List<QuizQuestion>) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var topic by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf(Difficulty.Medium) }
    var questionCount by remember { mutableIntStateOf(10) }
    var questionFormat by remember { mutableStateOf(CreatorQuestionFormat.SINGLE_CHOICE) }
    var language by remember { mutableStateOf("English") }
    var targetAudience by remember { mutableStateOf("General Learners") }
    val ext = LocalFicKleColors.current

    val sampleTopics = listOf("Space Exploration", "World Architecture", "Behavioral Economics", "Modern Physics", "Ancient Rome")
    val counts = listOf(5, 10, 15, 20)
    val languages = listOf("English", "Spanish", "French", "German", "Hindi")
    val audiences = listOf("General Learners", "High School", "University", "Professionals", "Kids")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("ai_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("AI QUIZ GENERATOR", style = MaterialTheme.typography.labelSmall, color = ext.blueAccent)
                            Text("Craft & Edit with AI", style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                    FicKleBrandLogo(
                        height = 24.dp,
                        contentDescription = "FicKle",
                        onClick = onBack,
                        modifier = Modifier.padding(end = 6.dp).testTag("ai_studio_brand_logo")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text("Quiz Parameters", style = MaterialTheme.typography.headlineMedium)
                            OutlinedTextField(
                                value = topic,
                                onValueChange = { topic = it },
                                label = { Text("Topic (e.g. Brutalist Architecture, Quantum Computing)") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("ai_topic_input")
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                sampleTopics.forEach { suggestion ->
                                    FilterChip(
                                        selected = topic.equals(suggestion, ignoreCase = true),
                                        onClick = { topic = suggestion },
                                        label = { Text(suggestion) }
                                    )
                                }
                            }

                            Text("Difficulty", style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Difficulty.entries.forEach { diff ->
                                    FilterChip(
                                        selected = difficulty == diff,
                                        onClick = { difficulty = diff },
                                        label = { Text(diff.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ext.limeAccent,
                                            selectedLabelColor = ext.inkText
                                        )
                                    )
                                }
                            }

                            Text("Number of Questions", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                counts.forEach { cnt ->
                                    FilterChip(
                                        selected = questionCount == cnt,
                                        onClick = { questionCount = cnt },
                                        label = { Text("$cnt") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ext.inkText,
                                            selectedLabelColor = ext.limeAccent
                                        )
                                    )
                                }
                            }

                            Text("Question Format", style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CreatorQuestionFormat.entries.forEach { fmt ->
                                    FilterChip(
                                        selected = questionFormat == fmt,
                                        onClick = { questionFormat = fmt },
                                        label = { Text(fmt.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ext.inkText,
                                            selectedLabelColor = ext.limeAccent
                                        ),
                                        modifier = Modifier.testTag("ai_format_${fmt.name.lowercase()}")
                                    )
                                }
                            }

                            Text("Language", style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                languages.forEach { lang ->
                                    FilterChip(
                                        selected = language.equals(lang, ignoreCase = true),
                                        onClick = { language = lang },
                                        label = { Text(lang) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = language,
                                onValueChange = { language = it },
                                label = { Text("Custom Language") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("ai_language_input")
                            )

                            Text("Target Audience", style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                audiences.forEach { aud ->
                                    FilterChip(
                                        selected = targetAudience.equals(aud, ignoreCase = true),
                                        onClick = { targetAudience = aud },
                                        label = { Text(aud) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = targetAudience,
                                onValueChange = { targetAudience = it },
                                label = { Text("Target Audience") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("ai_audience_input")
                            )

                            EditorialPrimaryButton(
                                text = if (aiState is AiGeneratorUiState.Loading) "Crafting Questions..." else "Generate Quiz",
                                icon = Icons.Default.AutoAwesome,
                                useLimeAccent = true,
                                enabled = topic.trim().length >= 2 && aiState !is AiGeneratorUiState.Loading,
                                onClick = {
                                    onGenerate(topic, difficulty, questionCount, questionFormat, language, targetAudience)
                                },
                                modifier = Modifier.fillMaxWidth().testTag("ai_generate_button")
                            )
                        }
                    }
                }

                when (aiState) {
                    is AiGeneratorUiState.Loading -> {
                        item {
                            val pulseTransition = rememberInfiniteTransition(label = "aiLoadingPulse")
                            val pulseScale by pulseTransition.animateFloat(
                                initialValue = 0.96f,
                                targetValue = 1.03f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "aiLogoScale"
                            )
                            val pulseAlpha by pulseTransition.animateFloat(
                                initialValue = 0.78f,
                                targetValue = 1.0f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "aiLogoAlpha"
                            )
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.blueAccent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    FicKleBrandLogo(
                                        height = 38.dp,
                                        contentDescription = "FicKle AI Generating",
                                        modifier = Modifier.scale(pulseScale).alpha(pulseAlpha)
                                    )
                                    LinearProgressIndicator(
                                        color = ext.limeAccent,
                                        trackColor = ext.inkText,
                                        modifier = Modifier.width(180.dp).height(6.dp).clip(CircleShape)
                                    )
                                    Text("Drafting verified questions, answer keys & explanations...", style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }

                    is AiGeneratorUiState.Error -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = ext.incorrectContainer),
                                border = BorderStroke(1.dp, ext.incorrect),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Generation Error", style = MaterialTheme.typography.titleMedium, color = ext.incorrect)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(aiState.message, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(onClick = {
                                        onGenerate(topic, difficulty, questionCount, questionFormat, language, targetAudience)
                                    }) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Try Again")
                                    }
                                }
                            }
                        }
                    }

                    is AiGeneratorUiState.Ready -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.5.dp, ext.correct),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(aiState.title, style = MaterialTheme.typography.headlineMedium)
                                            Text(
                                                "${aiState.questions.size} questions • ${aiState.format.label} • ${aiState.language} • ${aiState.targetAudience}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.correct
                                            )
                                            if (aiState.description.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(aiState.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        IconButton(onClick = onReset) {
                                            Icon(Icons.Default.Refresh, contentDescription = "Reset")
                                        }
                                    }

                                    // Edit in Studio Workspace (user can edit every question before publishing)
                                    EditorialPrimaryButton(
                                        text = "Edit Every Question in Studio",
                                        icon = Icons.Default.Edit,
                                        useLimeAccent = true,
                                        onClick = { onEditInWorkspace(aiState) },
                                        modifier = Modifier.fillMaxWidth().testTag("ai_edit_in_workspace_button")
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onPlayGenerated(aiState.title, aiState.difficulty, aiState.questions) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("ai_play_now_button")
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Play Now")
                                        }
                                        Button(
                                            onClick = { onSaveQuiz(true) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("ai_save_button")
                                        ) {
                                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Save Draft")
                                        }
                                    }
                                }
                            }
                        }

                        itemsIndexed(aiState.questions) { idx, q ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Q${idx + 1}. ${q.prompt}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    val correctLabels = q.effectiveCorrectIndices.mapNotNull { q.options.getOrNull(it) }.joinToString(" • ")
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = ext.correctContainer
                                    ) {
                                        Text(
                                            text = "Correct: $correctLabels",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ext.correct,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    AiGeneratorUiState.Idle -> Unit
                }

                item {
                    FicKleBrandFooter(onLogoClick = onBack)
                }
            }
        }
    }
}
