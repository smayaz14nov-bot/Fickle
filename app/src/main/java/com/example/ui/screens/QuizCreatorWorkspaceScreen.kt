package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ImageEncodingHelper
import com.example.model.CreatorQuestionFormat
import com.example.model.CustomQuizDoc
import com.example.model.Difficulty
import com.example.model.QuizCategory
import com.example.model.QuizQuestion
import com.example.model.QuizStatus
import com.example.model.QuizVisibility
import com.example.ui.components.FicKleBrandLogo
import com.example.ui.components.QuizShareDialog
import com.example.ui.theme.LocalFicKleColors
import com.example.viewmodel.AutosaveStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

data class CreatorInitialSeed(
    val existingQuizId: String? = null,
    val existingShareCode: String? = null,
    val title: String = "",
    val description: String = "",
    val coverImageUrl: String = "",
    val categoryId: String = "general_knowledge",
    val difficulty: Difficulty = Difficulty.Medium,
    val tagsText: String = "",
    val estimatedDurationMin: Int = 5,
    val visibility: QuizVisibility = QuizVisibility.PUBLIC,
    val status: QuizStatus = QuizStatus.DRAFT,
    val language: String = "English",
    val targetAudience: String = "General",
    val questions: List<QuizQuestion> = listOf(defaultBlankQuestion(1))
)

fun defaultBlankQuestion(index: Int): QuizQuestion = QuizQuestion(
    id = "q_${UUID.randomUUID().toString().take(8)}",
    prompt = "",
    options = listOf("", "", "", ""),
    correctIndex = 0,
    correctIndices = listOf(0),
    questionType = CreatorQuestionFormat.SINGLE_CHOICE.name,
    timerSec = 20,
    points = 100,
    explanation = "",
    hint = ""
)

private enum class CompactStudioPane(val label: String) {
    OUTLINE("1. Outline & Details"),
    EDITOR("2. Question Editor"),
    SETTINGS("3. Question Settings")
}

@Composable
fun QuizCreatorWorkspaceScreen(
    initialSeed: CreatorInitialSeed,
    categories: List<QuizCategory>,
    autosaveStatus: AutosaveStatus,
    onSaveOrPublish: (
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
        silentAutosave: Boolean,
        onResult: (Result<Pair<String, String>>) -> Unit
    ) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val ext = LocalFicKleColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentQuizId by remember { mutableStateOf(initialSeed.existingQuizId) }
    var currentShareCode by remember { mutableStateOf(initialSeed.existingShareCode) }
    var currentStatus by remember { mutableStateOf(initialSeed.status) }

    var title by remember { mutableStateOf(initialSeed.title) }
    var description by remember { mutableStateOf(initialSeed.description) }
    var coverImageUrl by remember { mutableStateOf(initialSeed.coverImageUrl) }
    var categoryId by remember { mutableStateOf(initialSeed.categoryId) }
    var difficulty by remember { mutableStateOf(initialSeed.difficulty) }
    var tagsText by remember { mutableStateOf(initialSeed.tagsText) }
    var estimatedDurationMin by remember { mutableIntStateOf(initialSeed.estimatedDurationMin) }
    var visibility by remember { mutableStateOf(initialSeed.visibility) }
    var language by remember { mutableStateOf(initialSeed.language) }
    var targetAudience by remember { mutableStateOf(initialSeed.targetAudience) }

    var questions by remember {
        mutableStateOf(
            initialSeed.questions.ifEmpty { listOf(defaultBlankQuestion(1)) }
        )
    }
    var selectedQuestionIndex by remember { mutableIntStateOf(0) }
    var isPreviewMode by remember { mutableStateOf(false) }
    var compactPane by remember { mutableStateOf(CompactStudioPane.OUTLINE) }
    var shareSuccessQuiz by remember { mutableStateOf<CustomQuizDoc?>(null) }

    // Safe selected question clamp
    val safeSelectedIdx = selectedQuestionIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
    val activeQuestion = questions.getOrNull(safeSelectedIdx) ?: defaultBlankQuestion(1)

    // Photo pickers (zero-permission Android Photo Picker)
    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = ImageEncodingHelper.encodePickerUriToDataUri(context, uri)
                if (encoded != null) {
                    coverImageUrl = encoded
                } else {
                    onShowMessage("Could not process selected cover image.")
                }
            }
        }
    }

    val questionImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = ImageEncodingHelper.encodePickerUriToDataUri(context, uri)
                if (encoded != null) {
                    questions = questions.mapIndexed { idx, q ->
                        if (idx == safeSelectedIdx) q.copy(imageUri = encoded) else q
                    }
                } else {
                    onShowMessage("Could not process selected question image.")
                }
            }
        }
    }

    fun parsedTags(): List<String> =
        tagsText.split(",").map { it.trim() }.filter { it.isNotBlank() }.distinct().take(12)

    fun updateActiveQuestion(transform: (QuizQuestion) -> QuizQuestion) {
        questions = questions.mapIndexed { idx, q ->
            if (idx == safeSelectedIdx) transform(q) else q
        }
    }

    fun addQuestion() {
        val next = defaultBlankQuestion(questions.size + 1)
        questions = questions + next
        selectedQuestionIndex = questions.lastIndex
        compactPane = CompactStudioPane.EDITOR
    }

    fun duplicateActiveQuestion() {
        val copy = activeQuestion.copy(
            id = "q_${UUID.randomUUID().toString().take(8)}",
            prompt = if (activeQuestion.prompt.isNotBlank()) "${activeQuestion.prompt} (Copy)" else ""
        )
        val mutable = questions.toMutableList()
        mutable.add(safeSelectedIdx + 1, copy)
        questions = mutable
        selectedQuestionIndex = safeSelectedIdx + 1
    }

    fun deleteActiveQuestion() {
        if (questions.size <= 1) {
            onShowMessage("A quiz must keep at least 1 question.")
            return
        }
        val mutable = questions.toMutableList()
        mutable.removeAt(safeSelectedIdx)
        questions = mutable
        selectedQuestionIndex = safeSelectedIdx.coerceAtMost(mutable.lastIndex)
    }

    fun moveActiveQuestion(delta: Int) {
        val targetIdx = safeSelectedIdx + delta
        if (targetIdx !in questions.indices) return
        val mutable = questions.toMutableList()
        val moved = mutable.removeAt(safeSelectedIdx)
        mutable.add(targetIdx, moved)
        questions = mutable
        selectedQuestionIndex = targetIdx
    }

    fun validateForPublish(): String? {
        if (title.trim().length < 2) return "Enter a quiz title (at least 2 characters)."
        if (questions.isEmpty()) return "Add at least 1 question."
        questions.forEachIndexed { idx, q ->
            if (q.prompt.trim().length < 3) return "Question #${idx + 1} needs question text."
            val nonBlankOpts = q.options.filter { it.isNotBlank() }
            if (q.formatEnum == CreatorQuestionFormat.TRUE_FALSE) {
                if (q.options.size < 2) return "Question #${idx + 1} needs True and False options."
            } else if (nonBlankOpts.size < 2) {
                return "Question #${idx + 1} needs at least 2 answer options."
            }
            if (q.effectiveCorrectIndices.isEmpty()) {
                return "Question #${idx + 1} needs a selected correct answer."
            }
        }
        return null
    }

    // Debounced Autosave while editing drafts
    LaunchedEffect(title, description, coverImageUrl, categoryId, difficulty, tagsText, estimatedDurationMin, visibility, language, targetAudience, questions) {
        val hasValidPrompt = questions.any { it.prompt.isNotBlank() && it.options.any { opt -> opt.isNotBlank() } }
        if (title.trim().length >= 2 && hasValidPrompt) {
            delay(1800L)
            onSaveOrPublish(
                currentQuizId,
                currentShareCode,
                title,
                description,
                coverImageUrl.takeIf { it.isNotBlank() },
                categoryId,
                difficulty,
                parsedTags(),
                estimatedDurationMin,
                currentStatus,
                visibility,
                language,
                targetAudience,
                questions,
                true
            ) { result ->
                result.onSuccess { (qId, code) ->
                    currentQuizId = qId
                    currentShareCode = code
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Studio Header Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FicKleBrandLogo(
                        height = 20.dp,
                        contentDescription = "FicKle Studio",
                        onClick = onBack,
                        modifier = Modifier.testTag("studio_brand_logo")
                    )
                    Text(
                        text = "QUIZ CREATOR STUDIO",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.coralAccent
                    )
                }
                HorizontalDivider(color = ext.cardBorder, modifier = Modifier.padding(vertical = 6.dp))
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
                            Text(
                                text = title.ifBlank { "Untitled Quiz" },
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${questions.size} Questions • ${autosaveStatus.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { isPreviewMode = !isPreviewMode },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("studio_preview_toggle")
                        ) {
                            Icon(
                                imageVector = if (isPreviewMode) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Preview",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPreviewMode) "Edit" else "Preview")
                        }

                        OutlinedButton(
                            onClick = {
                                currentStatus = QuizStatus.DRAFT
                                onSaveOrPublish(
                                    currentQuizId,
                                    currentShareCode,
                                    title,
                                    description,
                                    coverImageUrl.takeIf { it.isNotBlank() },
                                    categoryId,
                                    difficulty,
                                    parsedTags(),
                                    estimatedDurationMin,
                                    QuizStatus.DRAFT,
                                    visibility,
                                    language,
                                    targetAudience,
                                    questions,
                                    false
                                ) { result ->
                                    result.onSuccess { (qId, code) ->
                                        currentQuizId = qId
                                        currentShareCode = code
                                    }
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("studio_save_draft")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Draft")
                        }

                        Button(
                            onClick = {
                                val err = validateForPublish()
                                if (err != null) {
                                    onShowMessage(err)
                                    return@Button
                                }
                                currentStatus = QuizStatus.PUBLISHED
                                onSaveOrPublish(
                                    currentQuizId,
                                    currentShareCode,
                                    title,
                                    description,
                                    coverImageUrl.takeIf { it.isNotBlank() },
                                    categoryId,
                                    difficulty,
                                    parsedTags(),
                                    estimatedDurationMin,
                                    QuizStatus.PUBLISHED,
                                    visibility,
                                    language,
                                    targetAudience,
                                    questions,
                                    false
                                ) { result ->
                                    result.onSuccess { (qId, code) ->
                                        currentQuizId = qId
                                        currentShareCode = code
                                        shareSuccessQuiz = CustomQuizDoc(
                                            id = qId,
                                            title = title,
                                            description = description,
                                            categoryId = categoryId,
                                            difficulty = difficulty.label,
                                            status = QuizStatus.PUBLISHED.name,
                                            visibility = visibility.name,
                                            shareCode = code,
                                            questionCount = questions.size.toLong()
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.limeAccent,
                                contentColor = ext.inkText
                            ),
                            border = BorderStroke(1.dp, ext.inkText),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("studio_publish_button")
                        ) {
                            Icon(Icons.Default.Publish, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Publish")
                        }
                    }
                }
            }
        }

        if (isPreviewMode) {
            LivePreviewPane(
                title = title.ifBlank { "Untitled Quiz" },
                description = description,
                questions = questions,
                onExitPreview = { isPreviewMode = false }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideWorkspace = maxWidth >= 840.dp
                if (isWideWorkspace) {
                    // 3-Column Desktop/Tablet Studio Layout
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .width(280.dp)
                                .fillMaxHeight()
                                .border(1.dp, ext.cardBorder)
                                .background(MaterialTheme.colorScheme.surface)
                        ) {
                            LeftSidebarPane(
                                title = title,
                                onTitleChange = { title = it },
                                description = description,
                                onDescriptionChange = { description = it },
                                coverImageUrl = coverImageUrl,
                                onPickCoverImage = {
                                    coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                onClearCoverImage = { coverImageUrl = "" },
                                categories = categories,
                                categoryId = categoryId,
                                onCategoryChange = { categoryId = it },
                                difficulty = difficulty,
                                onDifficultyChange = { difficulty = it },
                                tagsText = tagsText,
                                onTagsChange = { tagsText = it },
                                estimatedDurationMin = estimatedDurationMin,
                                onDurationChange = { estimatedDurationMin = it },
                                visibility = visibility,
                                onVisibilityChange = { visibility = it },
                                language = language,
                                onLanguageChange = { language = it },
                                targetAudience = targetAudience,
                                onTargetAudienceChange = { targetAudience = it },
                                questions = questions,
                                selectedIndex = safeSelectedIdx,
                                onSelectQuestion = { selectedQuestionIndex = it },
                                onAddQuestion = ::addQuestion
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            MainQuestionEditorPane(
                                questionNumber = safeSelectedIdx + 1,
                                question = activeQuestion,
                                onUpdateQuestion = ::updateActiveQuestion
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(270.dp)
                                .fillMaxHeight()
                                .border(1.dp, ext.cardBorder)
                                .background(MaterialTheme.colorScheme.surface)
                        ) {
                            RightQuestionSettingsPane(
                                question = activeQuestion,
                                questionCount = questions.size,
                                canMoveUp = safeSelectedIdx > 0,
                                canMoveDown = safeSelectedIdx < questions.lastIndex,
                                onUpdateQuestion = ::updateActiveQuestion,
                                onPickQuestionImage = {
                                    questionImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                onDuplicate = ::duplicateActiveQuestion,
                                onMoveUp = { moveActiveQuestion(-1) },
                                onMoveDown = { moveActiveQuestion(1) },
                                onDelete = ::deleteActiveQuestion
                            )
                        }
                    }
                } else {
                    // Compact Mobile Studio with 3 Section Tabs
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CompactStudioPane.entries.forEach { pane ->
                                val selected = compactPane == pane
                                Surface(
                                    onClick = { compactPane = pane },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) ext.inkText else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.weight(1f).testTag("studio_pane_${pane.name.lowercase()}")
                                ) {
                                    Text(
                                        text = pane.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) ext.limeAccent else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = ext.cardBorder)

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (compactPane) {
                                CompactStudioPane.OUTLINE -> LeftSidebarPane(
                                    title = title,
                                    onTitleChange = { title = it },
                                    description = description,
                                    onDescriptionChange = { description = it },
                                    coverImageUrl = coverImageUrl,
                                    onPickCoverImage = {
                                        coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onClearCoverImage = { coverImageUrl = "" },
                                    categories = categories,
                                    categoryId = categoryId,
                                    onCategoryChange = { categoryId = it },
                                    difficulty = difficulty,
                                    onDifficultyChange = { difficulty = it },
                                    tagsText = tagsText,
                                    onTagsChange = { tagsText = it },
                                    estimatedDurationMin = estimatedDurationMin,
                                    onDurationChange = { estimatedDurationMin = it },
                                    visibility = visibility,
                                    onVisibilityChange = { visibility = it },
                                    language = language,
                                    onLanguageChange = { language = it },
                                    targetAudience = targetAudience,
                                    onTargetAudienceChange = { targetAudience = it },
                                    questions = questions,
                                    selectedIndex = safeSelectedIdx,
                                    onSelectQuestion = {
                                        selectedQuestionIndex = it
                                        compactPane = CompactStudioPane.EDITOR
                                    },
                                    onAddQuestion = ::addQuestion
                                )

                                CompactStudioPane.EDITOR -> MainQuestionEditorPane(
                                    questionNumber = safeSelectedIdx + 1,
                                    question = activeQuestion,
                                    onUpdateQuestion = ::updateActiveQuestion
                                )

                                CompactStudioPane.SETTINGS -> RightQuestionSettingsPane(
                                    question = activeQuestion,
                                    questionCount = questions.size,
                                    canMoveUp = safeSelectedIdx > 0,
                                    canMoveDown = safeSelectedIdx < questions.lastIndex,
                                    onUpdateQuestion = ::updateActiveQuestion,
                                    onPickQuestionImage = {
                                        questionImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onDuplicate = ::duplicateActiveQuestion,
                                    onMoveUp = { moveActiveQuestion(-1) },
                                    onMoveDown = { moveActiveQuestion(1) },
                                    onDelete = ::deleteActiveQuestion
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    shareSuccessQuiz?.let { quiz ->
        QuizShareDialog(
            quiz = quiz,
            onDismiss = { shareSuccessQuiz = null },
            onCopied = { msg -> onShowMessage(msg) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeftSidebarPane(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    coverImageUrl: String,
    onPickCoverImage: () -> Unit,
    onClearCoverImage: () -> Unit,
    categories: List<QuizCategory>,
    categoryId: String,
    onCategoryChange: (String) -> Unit,
    difficulty: Difficulty,
    onDifficultyChange: (Difficulty) -> Unit,
    tagsText: String,
    onTagsChange: (String) -> Unit,
    estimatedDurationMin: Int,
    onDurationChange: (Int) -> Unit,
    visibility: QuizVisibility,
    onVisibilityChange: (QuizVisibility) -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit,
    targetAudience: String,
    onTargetAudienceChange: (String) -> Unit,
    questions: List<QuizQuestion>,
    selectedIndex: Int,
    onSelectQuestion: (Int) -> Unit,
    onAddQuestion: () -> Unit
) {
    val ext = LocalFicKleColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("QUIZ DETAILS", style = MaterialTheme.typography.labelSmall, color = ext.coralAccent)

        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Quiz Title *") },
            placeholder = { Text("e.g. Architecture of Ancient Rome") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("creator_title_input")
        )

        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = { Text("Description") },
            placeholder = { Text("What will players learn or test?") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth().testTag("creator_description_input")
        )

        // Cover Image Picker
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Cover Image", style = MaterialTheme.typography.labelMedium)
            if (coverImageUrl.isNotBlank()) {
                AsyncImage(
                    model = coverImageUrl,
                    contentDescription = "Cover preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onPickCoverImage, shape = RoundedCornerShape(8.dp)) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (coverImageUrl.isBlank()) "Upload Cover" else "Change Cover")
                }
                if (coverImageUrl.isNotBlank()) {
                    TextButton(onClick = onClearCoverImage) { Text("Remove") }
                }
            }
        }

        // Question List
        HorizontalDivider(color = ext.cardBorder)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("QUESTIONS (${questions.size})", style = MaterialTheme.typography.labelSmall, color = ext.blueAccent)
            Button(
                onClick = onAddQuestion,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ext.limeAccent, contentColor = ext.inkText),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("add_question_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Question")
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            questions.forEachIndexed { idx, q ->
                val isSelected = idx == selectedIndex
                Surface(
                    onClick = { onSelectQuestion(idx) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) ext.limeAccent.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) ext.inkText else ext.cardBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("question_list_item_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Q${idx + 1} • ${q.formatEnum.shortLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.blueAccent
                            )
                            Text(
                                text = q.prompt.ifBlank { "Tap to edit question..." },
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${q.points}pt",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quiz Settings
        HorizontalDivider(color = ext.cardBorder)
        Text("QUIZ SETTINGS", style = MaterialTheme.typography.labelSmall, color = ext.coralAccent)

        Text("Category", style = MaterialTheme.typography.labelMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.take(14).forEach { cat ->
                FilterChip(
                    selected = categoryId == cat.id,
                    onClick = { onCategoryChange(cat.id) },
                    label = { Text(cat.name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ext.inkText,
                        selectedLabelColor = ext.limeAccent
                    )
                )
            }
        }

        Text("Difficulty", style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Difficulty.entries.forEach { diff ->
                FilterChip(
                    selected = difficulty == diff,
                    onClick = { onDifficultyChange(diff) },
                    label = { Text(diff.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ext.limeAccent,
                        selectedLabelColor = ext.inkText
                    )
                )
            }
        }

        Text("Visibility", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuizVisibility.entries.forEach { vis ->
                FilterChip(
                    selected = visibility == vis,
                    onClick = { onVisibilityChange(vis) },
                    label = { Text(vis.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ext.inkText,
                        selectedLabelColor = ext.limeAccent
                    )
                )
            }
        }

        OutlinedTextField(
            value = tagsText,
            onValueChange = onTagsChange,
            label = { Text("Tags (comma separated)") },
            placeholder = { Text("history, architecture, trivia") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = language,
                onValueChange = onLanguageChange,
                label = { Text("Language") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = targetAudience,
                onValueChange = onTargetAudienceChange,
                label = { Text("Audience") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Text("Estimated Duration: $estimatedDurationMin min", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(3, 5, 10, 15, 20).forEach { min ->
                FilterChip(
                    selected = estimatedDurationMin == min,
                    onClick = { onDurationChange(min) },
                    label = { Text("${min}m") }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MainQuestionEditorPane(
    questionNumber: Int,
    question: QuizQuestion,
    onUpdateQuestion: ((QuizQuestion) -> QuizQuestion) -> Unit
) {
    val ext = LocalFicKleColors.current
    val format = question.formatEnum

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "QUESTION #$questionNumber EDITOR",
            style = MaterialTheme.typography.labelSmall,
            color = ext.blueAccent
        )

        // Format selector
        Text("Question Format", style = MaterialTheme.typography.labelMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CreatorQuestionFormat.entries.forEach { fmt ->
                FilterChip(
                    selected = format == fmt,
                    onClick = {
                        onUpdateQuestion { q ->
                            val nextOpts = when (fmt) {
                                CreatorQuestionFormat.TRUE_FALSE -> listOf("True", "False")
                                else -> if (q.options.size == 4) q.options else listOf("", "", "", "")
                            }
                            val nextCorrect = q.correctIndices.filter { it in nextOpts.indices }.ifEmpty { listOf(0) }
                            q.copy(
                                questionType = fmt.name,
                                options = nextOpts,
                                correctIndex = nextCorrect.first(),
                                correctIndices = nextCorrect
                            )
                        }
                    },
                    label = { Text(fmt.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ext.inkText,
                        selectedLabelColor = ext.limeAccent
                    ),
                    modifier = Modifier.testTag("format_${fmt.name.lowercase()}")
                )
            }
        }

        // Question Prompt
        OutlinedTextField(
            value = question.prompt,
            onValueChange = { text -> onUpdateQuestion { it.copy(prompt = text) } },
            label = { Text("Question Prompt *") },
            placeholder = { Text("Write a clear, engaging question...") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth().testTag("question_prompt_input")
        )

        if (!question.imageUri.isNullOrBlank()) {
            AsyncImage(
                model = question.imageUri,
                contentDescription = "Question visual",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        }

        // Answer Options + Correct Answer Selector
        Text(
            text = if (format == CreatorQuestionFormat.MULTIPLE_SELECT) {
                "Answer Options (check all correct answers)"
            } else {
                "Answer Options (select the correct answer)"
            },
            style = MaterialTheme.typography.titleMedium
        )

        val currentCorrectSet = question.effectiveCorrectIndices
        val displayOptions = if (format == CreatorQuestionFormat.TRUE_FALSE) {
            listOf("True", "False")
        } else {
            val padded = question.options.toMutableList()
            while (padded.size < 4) padded.add("")
            padded.take(4)
        }

        displayOptions.forEachIndexed { idx, optText ->
            val isCorrect = idx in currentCorrectSet
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCorrect) ext.correctContainer else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (isCorrect) ext.correct else ext.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (format == CreatorQuestionFormat.MULTIPLE_SELECT) {
                        Checkbox(
                            checked = isCorrect,
                            onCheckedChange = { checked ->
                                onUpdateQuestion { q ->
                                    val nextSet = if (checked) {
                                        (q.effectiveCorrectIndices + idx).sorted()
                                    } else {
                                        val reduced = q.effectiveCorrectIndices - idx
                                        if (reduced.isEmpty()) q.effectiveCorrectIndices.toList() else reduced.sorted()
                                    }
                                    q.copy(
                                        correctIndex = nextSet.first(),
                                        correctIndices = nextSet
                                    )
                                }
                            },
                            modifier = Modifier.testTag("option_correct_$idx")
                        )
                    } else {
                        RadioButton(
                            selected = isCorrect,
                            onClick = {
                                onUpdateQuestion { q ->
                                    q.copy(correctIndex = idx, correctIndices = listOf(idx))
                                }
                            },
                            modifier = Modifier.testTag("option_correct_$idx")
                        )
                    }

                    if (format == CreatorQuestionFormat.TRUE_FALSE) {
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f).padding(start = 6.dp)
                        )
                    } else {
                        OutlinedTextField(
                            value = optText,
                            onValueChange = { newText ->
                                onUpdateQuestion { q ->
                                    val updatedOpts = displayOptions.toMutableList()
                                    updatedOpts[idx] = newText
                                    q.copy(options = updatedOpts)
                                }
                            },
                            placeholder = { Text("Option ${('A' + idx)}") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("option_input_$idx")
                        )
                    }
                }
            }
        }

        // Explanation & Hint
        OutlinedTextField(
            value = question.explanation,
            onValueChange = { text -> onUpdateQuestion { it.copy(explanation = text) } },
            label = { Text("Answer Explanation") },
            placeholder = { Text("Explain why the correct answer is right (shown after answering)") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth().testTag("question_explanation_input")
        )

        OutlinedTextField(
            value = question.hint,
            onValueChange = { text -> onUpdateQuestion { it.copy(hint = text) } },
            label = { Text("Optional Lifeline Hint") },
            placeholder = { Text("Clue shown if a player activates the Hint lifeline") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RightQuestionSettingsPane(
    question: QuizQuestion,
    questionCount: Int,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onUpdateQuestion: ((QuizQuestion) -> QuizQuestion) -> Unit,
    onPickQuestionImage: () -> Unit,
    onDuplicate: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalFicKleColors.current
    val timer = question.timerSec ?: 20

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("QUESTION SETTINGS", style = MaterialTheme.typography.labelSmall, color = ext.coralAccent)

        // Timer
        Text("Per-Question Timer: ${timer}s", style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(10, 15, 20, 30, 45, 60).forEach { sec ->
                FilterChip(
                    selected = timer == sec,
                    onClick = { onUpdateQuestion { it.copy(timerSec = sec) } },
                    label = { Text("${sec}s") }
                )
            }
        }

        // Points Allocation
        Text("Points Allocation: ${question.points} pts", style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(50, 100, 150, 200, 300).forEach { pts ->
                FilterChip(
                    selected = question.points == pts,
                    onClick = { onUpdateQuestion { it.copy(points = pts) } },
                    label = { Text("$pts") }
                )
            }
        }

        // Per-question Difficulty
        Text("Question Difficulty", style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Difficulty.entries.forEach { diff ->
                FilterChip(
                    selected = question.difficulty == diff.label,
                    onClick = { onUpdateQuestion { it.copy(difficulty = diff.label) } },
                    label = { Text(diff.label) }
                )
            }
        }

        // Image Upload / URL
        HorizontalDivider(color = ext.cardBorder)
        Text("QUESTION MEDIA", style = MaterialTheme.typography.labelSmall, color = ext.blueAccent)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onPickQuestionImage,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("upload_question_image_button")
            ) {
                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (question.imageUri.isNullOrBlank()) "Upload Image" else "Replace")
            }
            if (!question.imageUri.isNullOrBlank()) {
                TextButton(onClick = { onUpdateQuestion { it.copy(imageUri = null) } }) {
                    Text("Remove")
                }
            }
        }

        // Question Ordering & Actions
        HorizontalDivider(color = ext.cardBorder)
        Text("ACTIONS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        OutlinedButton(
            onClick = onDuplicate,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("duplicate_question_button")
        ) {
            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Duplicate Question")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onMoveUp,
                enabled = canMoveUp,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).testTag("move_question_up_button")
            ) {
                Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Up")
            }
            OutlinedButton(
                onClick = onMoveDown,
                enabled = canMoveDown,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).testTag("move_question_down_button")
            ) {
                Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Down")
            }
        }

        OutlinedButton(
            onClick = onDelete,
            enabled = questionCount > 1,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("delete_question_button")
        ) {
            Icon(Icons.Default.Delete, contentDescription = null, tint = ext.coralAccent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Delete Question", color = ext.coralAccent)
        }
    }
}

@Composable
private fun LivePreviewPane(
    title: String,
    description: String,
    questions: List<QuizQuestion>,
    onExitPreview: () -> Unit
) {
    val ext = LocalFicKleColors.current
    var previewIndex by remember { mutableIntStateOf(0) }
    val q = questions.getOrNull(previewIndex) ?: return
    var selectedIndices by remember(previewIndex) { mutableStateOf(emptySet<Int>()) }
    var checked by remember(previewIndex) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ext.limeAccent,
            border = BorderStroke(1.dp, ext.inkText)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("LIVE PREVIEW MODE", style = MaterialTheme.typography.labelSmall, color = ext.inkText)
                    Text(title, style = MaterialTheme.typography.titleMedium, color = ext.inkText)
                }
                TextButton(onClick = onExitPreview) {
                    Text("Back to Editor", color = ext.inkText, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (description.isNotBlank()) {
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ext.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Question ${previewIndex + 1} of ${questions.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.blueAccent
                    )
                    Text(
                        text = "${q.timerSec ?: 20}s • ${q.points} pts • ${q.formatEnum.shortLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = q.prompt.ifBlank { "(No question text yet)" },
                    style = MaterialTheme.typography.headlineMedium
                )

                if (!q.imageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = q.imageUri,
                        contentDescription = "Preview image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(10.dp))
                    )
                }

                val correctSet = q.effectiveCorrectIndices
                q.options.forEachIndexed { idx, opt ->
                    val isSelected = idx in selectedIndices
                    val isRight = idx in correctSet
                    val bg = when {
                        !checked && isSelected -> ext.limeAccent.copy(alpha = 0.35f)
                        checked && isRight -> ext.correctContainer
                        checked && isSelected && !isRight -> ext.incorrectContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    Surface(
                        onClick = {
                            if (!checked) {
                                if (q.formatEnum == CreatorQuestionFormat.MULTIPLE_SELECT) {
                                    selectedIndices = if (idx in selectedIndices) selectedIndices - idx else selectedIndices + idx
                                } else {
                                    selectedIndices = setOf(idx)
                                    checked = true
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = bg,
                        border = BorderStroke(1.dp, if (isSelected) ext.inkText else ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(opt.ifBlank { "Option ${('A' + idx)}" }, style = MaterialTheme.typography.bodyLarge)
                            if (checked && isRight) {
                                Icon(Icons.Default.Check, contentDescription = "Correct", tint = ext.correct)
                            }
                        }
                    }
                }

                if (q.formatEnum == CreatorQuestionFormat.MULTIPLE_SELECT && !checked) {
                    Button(
                        onClick = { checked = true },
                        enabled = selectedIndices.isNotEmpty(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.inkText, contentColor = ext.limeAccent)
                    ) {
                        Text("Check Answer")
                    }
                }

                if (checked && q.explanation.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "Explanation: ${q.explanation}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = { if (previewIndex > 0) previewIndex-- },
                enabled = previewIndex > 0,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Previous")
            }
            Button(
                onClick = {
                    if (previewIndex < questions.lastIndex) previewIndex++ else onExitPreview()
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(if (previewIndex < questions.lastIndex) "Next Question" else "Finish Preview")
            }
        }
    }
}
