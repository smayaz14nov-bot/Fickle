package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Unpublished
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.CustomQuizDoc
import com.example.model.QuizAnalyticsSummary
import com.example.model.QuizCategory
import com.example.model.QuizStatus
import com.example.model.QuizVisibility
import com.example.ui.components.FicKleBrandFooter
import com.example.ui.components.QuizShareDialog
import com.example.ui.theme.LocalFicKleColors
import com.example.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateHubScreen(
    myQuizzesState: UiState<List<CustomQuizDoc>>,
    analyticsMap: Map<String, QuizAnalyticsSummary>,
    categories: List<QuizCategory>,
    onCreateManual: () -> Unit,
    onOpenAiGenerator: () -> Unit,
    onEditQuiz: (CustomQuizDoc) -> Unit,
    onPlayOrPreviewQuiz: (CustomQuizDoc) -> Unit,
    onOpenAnalytics: (CustomQuizDoc) -> Unit,
    onChangeStatus: (CustomQuizDoc, QuizStatus, QuizVisibility) -> Unit,
    onDeleteQuiz: (CustomQuizDoc) -> Unit,
    onOpenByLinkOrCode: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val ext = LocalFicKleColors.current
    var selectedStatus by remember { mutableStateOf(QuizStatus.PUBLISHED) }
    var shareLinkInput by remember { mutableStateOf("") }
    var shareTargetQuiz by remember { mutableStateOf<CustomQuizDoc?>(null) }
    var deleteConfirmQuiz by remember { mutableStateOf<CustomQuizDoc?>(null) }

    val allMyQuizzes = (myQuizzesState as? UiState.Success)?.data ?: emptyList()
    val publishedList = remember(allMyQuizzes) { allMyQuizzes.filter { it.resolvedStatus == QuizStatus.PUBLISHED } }
    val draftList = remember(allMyQuizzes) { allMyQuizzes.filter { it.resolvedStatus == QuizStatus.DRAFT } }
    val archivedList = remember(allMyQuizzes) { allMyQuizzes.filter { it.resolvedStatus == QuizStatus.ARCHIVED } }

    val totalAttempts = remember(analyticsMap) { analyticsMap.values.sumOf { it.totalAttempts } }
    val totalParticipants = remember(analyticsMap) { analyticsMap.values.sumOf { it.uniqueParticipants } }
    val avgScoreAcrossAll = remember(analyticsMap) {
        val withAttempts = analyticsMap.values.filter { it.totalAttempts > 0 }
        if (withAttempts.isEmpty()) 0 else withAttempts.map { it.averageScorePercent }.average().toInt()
    }

    val shownList = when (selectedStatus) {
        QuizStatus.PUBLISHED -> publishedList
        QuizStatus.DRAFT -> draftList
        QuizStatus.ARCHIVED -> archivedList
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize()
                .testTag("create_hub_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Editorial Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "QUIZ CREATOR STUDIO",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.coralAccent
                    )
                    Text(
                        text = "Design, Publish & Measure",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Build structured quizzes from scratch or let AI draft them, then refine every question in the studio.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Two Creation Method Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        onClick = onCreateManual,
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = ext.limeAccent),
                        border = BorderStroke(1.5.dp, ext.inkText),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("create_manual_button")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ext.inkText
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Create Manually",
                                    tint = ext.limeAccent,
                                    modifier = Modifier.padding(8.dp).size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Create Manually",
                                style = MaterialTheme.typography.titleLarge,
                                color = ext.inkText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Full 3-pane studio with MCQ, Multi-Select, True/False & Image questions.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.inkText.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Card(
                        onClick = onOpenAiGenerator,
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("create_ai_button")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ext.blueAccent.copy(alpha = 0.16f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Generate Using AI",
                                    tint = ext.blueAccent,
                                    modifier = Modifier.padding(8.dp).size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Generate with AI",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Set topic, language, audience & format, then edit everything before publishing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Open Shared Quiz by Code or Link
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = null,
                                tint = ext.blueAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Open Shared Quiz by Link or Code",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = shareLinkInput,
                                onValueChange = { shareLinkInput = it },
                                placeholder = { Text("Paste link or code (e.g. FK8A12BC)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("open_share_link_input")
                            )
                            Button(
                                onClick = {
                                    if (shareLinkInput.isNotBlank()) {
                                        onOpenByLinkOrCode(shareLinkInput)
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.height(52.dp).testTag("open_share_link_button")
                            ) {
                                Text("Open")
                            }
                        }
                    }
                }
            }

            // My Quizzes Overview Metrics
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "My Quizzes",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Drafts, published packs, archives & live creator stats",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CreatorMetricTile(
                            label = "Attempts",
                            value = "$totalAttempts",
                            modifier = Modifier.weight(1f)
                        )
                        CreatorMetricTile(
                            label = "Participants",
                            value = "$totalParticipants",
                            modifier = Modifier.weight(1f)
                        )
                        CreatorMetricTile(
                            label = "Avg Score",
                            value = if (totalAttempts == 0) "—" else "$avgScoreAcrossAll%",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Status Filter Tabs (Published / Drafts / Archived)
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        Triple(QuizStatus.PUBLISHED, "Published (${publishedList.size})", "tab_my_published"),
                        Triple(QuizStatus.DRAFT, "Drafts (${draftList.size})", "tab_my_drafts"),
                        Triple(QuizStatus.ARCHIVED, "Archived (${archivedList.size})", "tab_my_archived")
                    )
                    tabs.forEach { (status, label, tag) ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            label = { Text(label, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.inkText,
                                selectedLabelColor = ext.limeAccent
                            ),
                            modifier = Modifier.testTag(tag)
                        )
                    }
                }
            }

            // List Content
            when (myQuizzesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, ext.cardBorder)
                        ) {
                            Text(
                                text = myQuizzesState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    if (shownList.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = when (selectedStatus) {
                                            QuizStatus.PUBLISHED -> "No published quizzes yet"
                                            QuizStatus.DRAFT -> "No saved drafts"
                                            QuizStatus.ARCHIVED -> "No archived quizzes"
                                        },
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        text = "Tap Create Manually or Generate with AI to build your first quiz.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(shownList, key = { it.id }) { quiz ->
                            val stats = analyticsMap[quiz.id]
                            val catName = categories.firstOrNull { it.id == quiz.categoryId }?.name ?: "General"
                            MyQuizItemCard(
                                quiz = quiz,
                                categoryName = catName,
                                stats = stats,
                                onEdit = { onEditQuiz(quiz) },
                                onPlay = { onPlayOrPreviewQuiz(quiz) },
                                onAnalytics = { onOpenAnalytics(quiz) },
                                onShare = { shareTargetQuiz = quiz },
                                onChangeStatus = { newStatus, newVis ->
                                    onChangeStatus(quiz, newStatus, newVis)
                                },
                                onRequestDelete = { deleteConfirmQuiz = quiz }
                            )
                        }
                    }
                }
            }

            item { FicKleBrandFooter() }
        }
    }

    shareTargetQuiz?.let { quiz ->
        QuizShareDialog(
            quiz = quiz,
            onDismiss = { shareTargetQuiz = null },
            onCopied = { msg -> onShowMessage(msg) }
        )
    }

    deleteConfirmQuiz?.let { quiz ->
        AlertDialog(
            onDismissRequest = { deleteConfirmQuiz = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Delete Quiz?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    "\"${quiz.title}\" and its share link will be permanently deleted.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteQuiz(quiz)
                        deleteConfirmQuiz = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.incorrect, contentColor = Color.White)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmQuiz = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CreatorMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalFicKleColors.current
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MyQuizItemCard(
    quiz: CustomQuizDoc,
    categoryName: String,
    stats: QuizAnalyticsSummary?,
    onEdit: () -> Unit,
    onPlay: () -> Unit,
    onAnalytics: () -> Unit,
    onShare: () -> Unit,
    onChangeStatus: (QuizStatus, QuizVisibility) -> Unit,
    onRequestDelete: () -> Unit
) {
    val ext = LocalFicKleColors.current
    val status = quiz.resolvedStatus
    val visibility = quiz.resolvedVisibility

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("my_quiz_card_${quiz.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (!quiz.coverImageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = quiz.coverImageUrl,
                        contentDescription = quiz.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when (status) {
                                QuizStatus.PUBLISHED -> ext.limeAccent
                                QuizStatus.DRAFT -> ext.blueAccent.copy(alpha = 0.16f)
                                QuizStatus.ARCHIVED -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = status.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (status == QuizStatus.PUBLISHED) ext.inkText else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable {
                                val toggled = if (visibility == QuizVisibility.PUBLIC) QuizVisibility.PRIVATE else QuizVisibility.PUBLIC
                                onChangeStatus(status, toggled)
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = if (visibility == QuizVisibility.PUBLIC) Icons.Default.Public else Icons.Default.Lock,
                                    contentDescription = visibility.label,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = visibility.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    Text(
                        text = quiz.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$categoryName • ${quiz.difficulty} • ${quiz.questionCount} Qs • ${quiz.estimatedDurationMin}m",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRequestDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Quiz",
                        tint = ext.coralAccent
                    )
                }
            }

            if (quiz.description.isNotBlank()) {
                Text(
                    text = quiz.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Stats Strip
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val attempts = stats?.totalAttempts ?: 0
                    val participants = stats?.uniqueParticipants ?: 0
                    val avg = if (attempts == 0) "—" else "${stats?.averageScorePercent ?: 0}%"
                    Text("Attempts: $attempts", style = MaterialTheme.typography.labelMedium)
                    Text("Participants: $participants", style = MaterialTheme.typography.labelMedium)
                    Text("Avg Score: $avg", style = MaterialTheme.typography.labelMedium, color = ext.blueAccent)
                }
            }

            HorizontalDivider(color = ext.cardBorder)

            // Action Buttons
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("edit_quiz_${quiz.id}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }

                OutlinedButton(
                    onClick = onPlay,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("play_created_${quiz.id}")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play")
                }

                OutlinedButton(
                    onClick = onAnalytics,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("analytics_quiz_${quiz.id}")
                ) {
                    Icon(Icons.Default.BarChart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Analytics")
                }

                if (status == QuizStatus.PUBLISHED) {
                    Button(
                        onClick = onShare,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ext.limeAccent,
                            contentColor = ext.inkText
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("share_quiz_${quiz.id}")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share")
                    }
                    OutlinedButton(
                        onClick = { onChangeStatus(QuizStatus.DRAFT, visibility) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Unpublished, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Unpublish")
                    }
                } else {
                    Button(
                        onClick = { onChangeStatus(QuizStatus.PUBLISHED, visibility) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("publish_quiz_${quiz.id}")
                    ) {
                        Icon(Icons.Default.Publish, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Publish")
                    }
                }

                if (status != QuizStatus.ARCHIVED) {
                    TextButton(
                        onClick = { onChangeStatus(QuizStatus.ARCHIVED, visibility) }
                    ) {
                        Icon(Icons.Default.Archive, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Archive")
                    }
                }
            }
        }
    }
}
