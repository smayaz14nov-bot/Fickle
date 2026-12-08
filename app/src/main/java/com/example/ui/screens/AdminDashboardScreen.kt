package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CategoryConfig
import com.example.model.CustomQuizDoc
import com.example.model.Difficulty
import com.example.model.LeaderboardEntry
import com.example.model.QuizQuestion
import com.example.model.ReportedQuestion
import com.example.model.UserProfile
import com.example.ui.components.FicKleBrandFooter
import com.example.ui.components.FicKleBrandLogo
import com.example.ui.theme.LocalFicKleColors
import java.util.UUID

@Composable
fun AdminDashboardScreen(
    users: List<UserProfile>,
    quizzes: List<CustomQuizDoc>,
    categories: List<CategoryConfig>,
    reports: List<ReportedQuestion>,
    leaderboard: List<LeaderboardEntry>,
    onCreateQuiz: (String, String, String, Difficulty, List<QuizQuestion>) -> Unit,
    onDeleteQuiz: (String) -> Unit,
    onUpsertCategory: (String?, String, String, String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onResolveReport: (String, String) -> Unit,
    onResetLeaderboard: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalFicKleColors.current
    val tabs = listOf("Overview", "Quizzes", "Categories", "Reports", "Users & Ranks")
    var selectedTab by remember { mutableIntStateOf(0) }

    var quizTitle by remember { mutableStateOf("") }
    var quizDesc by remember { mutableStateOf("") }
    var quizDiff by remember { mutableStateOf(Difficulty.Medium) }
    var qPrompt by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var qExplanation by remember { mutableStateOf("") }
    val draftQuestions = remember { mutableStateListOf<QuizQuestion>() }

    var catName by remember { mutableStateOf("") }
    var catDesc by remember { mutableStateOf("") }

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
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("ADMIN STUDIO", style = MaterialTheme.typography.labelSmall, color = ext.coralAccent)
                            Text("Moderation & Catalog", style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                    FicKleBrandLogo(
                        height = 24.dp,
                        contentDescription = "FicKle",
                        onClick = onBack,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        edgePadding = 0.dp,
                        containerColor = Color.Transparent
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(title) })
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminMetricCard("Users", "${users.size}", Modifier.weight(1f))
                                AdminMetricCard("Published", "${quizzes.size}", Modifier.weight(1f))
                                AdminMetricCard("Open Reports", "${reports.count { it.status == "OPEN" }}", Modifier.weight(1f))
                            }
                        }
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Platform Activity", style = MaterialTheme.typography.titleLarge)
                                    val totalPlayed = users.sumOf { it.totalQuizzes }
                                    val totalXp = users.sumOf { it.xp }
                                    Text("Total quizzes completed by players: $totalPlayed")
                                    Text("Total XP distributed: $totalXp XP")
                                    Text("Active leaderboard entries: ${leaderboard.size}")
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Create Official Quiz", style = MaterialTheme.typography.titleLarge)
                                    OutlinedTextField(value = quizTitle, onValueChange = { quizTitle = it }, label = { Text("Quiz Title") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = quizDesc, onValueChange = { quizDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Difficulty.entries.forEach { d ->
                                            FilterChip(selected = quizDiff == d, onClick = { quizDiff = d }, label = { Text(d.label) })
                                        }
                                    }
                                    Text("Add Question (${draftQuestions.size} added)", style = MaterialTheme.typography.titleMedium)
                                    OutlinedTextField(value = qPrompt, onValueChange = { qPrompt = it }, label = { Text("Question Prompt") }, modifier = Modifier.fillMaxWidth())
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, modifier = Modifier.weight(1f))
                                        OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.weight(1f))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, modifier = Modifier.weight(1f))
                                        OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, modifier = Modifier.weight(1f))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Correct:", style = MaterialTheme.typography.labelLarge)
                                        listOf("A", "B", "C", "D").forEachIndexed { i, lbl ->
                                            FilterChip(selected = correctIdx == i, onClick = { correctIdx = i }, label = { Text(lbl) })
                                        }
                                    }
                                    OutlinedTextField(value = qExplanation, onValueChange = { qExplanation = it }, label = { Text("Explanation") }, modifier = Modifier.fillMaxWidth())

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                if (qPrompt.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && optC.isNotBlank() && optD.isNotBlank()) {
                                                    draftQuestions.add(
                                                        QuizQuestion(
                                                            id = "adm_${UUID.randomUUID().toString().take(8)}",
                                                            prompt = qPrompt.trim(),
                                                            options = listOf(optA.trim(), optB.trim(), optC.trim(), optD.trim()),
                                                            correctIndex = correctIdx,
                                                            correctIndices = listOf(correctIdx),
                                                            explanation = qExplanation.trim().ifBlank { "Verified by admin." },
                                                            hint = "Think carefully.",
                                                            categoryId = "general_knowledge",
                                                            difficulty = quizDiff.label
                                                        )
                                                    )
                                                    qPrompt = ""; optA = ""; optB = ""; optC = ""; optD = ""; qExplanation = ""
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null)
                                            Text("Add Question")
                                        }
                                        Button(
                                            enabled = quizTitle.trim().length >= 2 && draftQuestions.isNotEmpty(),
                                            onClick = {
                                                onCreateQuiz(quizTitle, quizDesc, "general_knowledge", quizDiff, draftQuestions.toList())
                                                quizTitle = ""; quizDesc = ""; draftQuestions.clear()
                                            }
                                        ) { Text("Publish Quiz") }
                                    }
                                }
                            }
                        }

                        items(quizzes, key = { it.id }) { q ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(q.title, style = MaterialTheme.typography.titleMedium)
                                        Text("${q.difficulty} • ${q.questionCount} Qs • ${if (q.official) "Official" else "User"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onDeleteQuiz(q.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete quiz", tint = ext.incorrect)
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Add Custom Category", style = MaterialTheme.typography.titleLarge)
                                    OutlinedTextField(value = catName, onValueChange = { catName = it }, label = { Text("Category Name") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = catDesc, onValueChange = { catDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                                    Button(
                                        enabled = catName.trim().length >= 2 && catDesc.trim().length >= 2,
                                        onClick = {
                                            onUpsertCategory(null, catName, catDesc, "star", "#7386B8")
                                            catName = ""; catDesc = ""
                                        }
                                    ) { Text("Save Category") }
                                }
                            }
                        }
                        items(categories, key = { it.id }) { cat ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cat.name, style = MaterialTheme.typography.titleMedium)
                                        Text(cat.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete category", tint = ext.incorrect)
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        if (reports.isEmpty()) {
                            item {
                                Text("No reported questions to review.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            items(reports, key = { it.id }) { rep ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, ext.cardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${rep.quizTitle} • ${rep.status}", style = MaterialTheme.typography.labelSmall, color = ext.coralAccent)
                                        Text(rep.questionPrompt, style = MaterialTheme.typography.titleMedium)
                                        Text("Reason: ${rep.reason} (by ${rep.reporterName})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (rep.status == "OPEN") {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(onClick = { onResolveReport(rep.id, "RESOLVED") }) {
                                                    Icon(Icons.Default.Check, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Resolve")
                                                }
                                                OutlinedButton(onClick = { onResolveReport(rep.id, "DISMISSED") }) {
                                                    Icon(Icons.Default.Close, contentDescription = null)
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Dismiss")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    4 -> {
                        items(users, key = { it.userId }) { u ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, ext.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.username, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Lv.${u.level} • ${u.xp} XP • ${u.totalQuizzes} quizzes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    OutlinedButton(onClick = { onResetLeaderboard(u.userId) }) {
                                        Text("Reset Rank")
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    FicKleBrandFooter(onLogoClick = onBack)
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    val ext = LocalFicKleColors.current
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = ext.blueAccent, fontWeight = FontWeight.Bold)
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
