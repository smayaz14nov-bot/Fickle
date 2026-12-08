package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChallengeRoom
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.model.QuizCategory
import com.example.ui.components.EditorialPrimaryButton
import com.example.ui.components.FicKleBrandFooter
import com.example.ui.components.FicKleBrandLogo
import com.example.ui.components.QuizConfigDialog
import com.example.ui.theme.LocalFicKleColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayHubScreen(
    categories: List<QuizCategory>,
    openRooms: List<ChallengeRoom>,
    onStartMode: (GameMode, String, Difficulty, Int) -> Unit,
    onCreateRoom: (GameMode, String, Difficulty, Int, (ChallengeRoom) -> Unit) -> Unit,
    onJoinRoom: (String, (ChallengeRoom) -> Unit) -> Unit,
    onStartRoomQuiz: (ChallengeRoom) -> Unit,
    onOpenAiGenerator: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalFicKleColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var configMode by remember { mutableStateOf<GameMode?>(null) }
    var multiplayerMode by remember { mutableStateOf<GameMode?>(null) }
    var selectedCategory by remember { mutableStateOf(categories.firstOrNull()?.id ?: "general_knowledge") }
    var selectedDifficulty by remember { mutableStateOf(Difficulty.Medium) }
    var joinCodeInput by remember { mutableStateOf("") }
    var createdRoom by remember { mutableStateOf<ChallengeRoom?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("play_arena_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text("GAME MODES & BATTLES", style = MaterialTheme.typography.labelSmall, color = ext.coralAccent)
                            Text("Play Arena", style = MaterialTheme.typography.headlineLarge)
                        }
                    }
                    FicKleBrandLogo(
                        height = 24.dp,
                        contentDescription = "FicKle",
                        onClick = onBack
                    )
                }
            }

            // AI-Powered Quiz Studio Callout
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenAiGenerator)
                        .testTag("play_ai_generator_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ai_banner),
                            contentDescription = "AI Quiz Studio",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ext.blueAccent, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("AI QUIZ GENERATOR", style = MaterialTheme.typography.labelSmall, color = ext.blueAccent)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Generate Any Quiz with AI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Topic, language, audience & format", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.PlayArrow, contentDescription = "Open AI Studio")
                    }
                }
            }

            // All 7 Game Modes
            item {
                Text("All 7 Game Modes", style = MaterialTheme.typography.headlineMedium)
            }

            items(GameMode.entries, key = { it.name }) { mode ->
                val (icon, tint) = when (mode) {
                    GameMode.QUICK_PLAY -> Icons.Default.Bolt to ext.inkText
                    GameMode.DAILY_CHALLENGE -> Icons.Default.CalendarToday to ext.blueAccent
                    GameMode.TIME_ATTACK -> Icons.Default.Timer to ext.coralAccent
                    GameMode.SURVIVAL -> Icons.Default.Shield to ext.incorrect
                    GameMode.FRIEND_CHALLENGE -> Icons.Default.Groups to ext.blueAccent
                    GameMode.TOPIC_BATTLE -> Icons.Default.MilitaryTech to ext.correct
                    GameMode.BLITZ -> Icons.Default.FlashOn to ext.coralAccent
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            when (mode) {
                                GameMode.FRIEND_CHALLENGE, GameMode.TOPIC_BATTLE -> multiplayerMode = mode
                                GameMode.DAILY_CHALLENGE -> onStartMode(mode, "all", Difficulty.Medium, 10)
                                else -> configMode = mode
                            }
                        }
                        .testTag("mode_${mode.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (mode == GameMode.QUICK_PLAY) ext.limeAccent else tint.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = mode.title, tint = tint, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(mode.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Icon(Icons.Default.PlayArrow, contentDescription = "Launch ${mode.title}", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // Live Open Challenge Rooms
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Open Challenge Rooms", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = joinCodeInput,
                        onValueChange = { joinCodeInput = it.uppercase().take(10) },
                        placeholder = { Text("Enter Room Code (e.g. FK9X2A)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("join_room_code_input")
                    )
                    Button(
                        onClick = {
                            if (joinCodeInput.isNotBlank()) {
                                onJoinRoom(joinCodeInput) { room ->
                                    onStartRoomQuiz(room)
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.height(52.dp).testTag("join_room_button")
                    ) {
                        Text("Join")
                    }
                }
            }

            if (openRooms.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No open rooms yet. Start a Friend Challenge or Topic Battle above to get a shareable room code.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(openRooms, key = { it.id }) { room ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${room.hostName}'s ${GameMode.safeValueOf(room.mode).title}", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Code: ${room.id} • ${room.difficulty} • ${room.questions.size} Qs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.blueAccent
                                )
                            }
                            Button(
                                onClick = {
                                    onJoinRoom(room.id) { joined -> onStartRoomQuiz(joined) }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ext.limeAccent, contentColor = ext.inkText)
                            ) {
                                Text("Battle")
                            }
                        }
                    }
                }
            }

            item { FicKleBrandFooter(onLogoClick = onBack) }
        }
    }

    configMode?.let { mode ->
        QuizConfigDialog(
            title = mode.title,
            subtitle = mode.subtitle,
            initialCount = mode.defaultCount,
            onDismiss = { configMode = null },
            onStart = { diff, count ->
                configMode = null
                onStartMode(mode, "all", diff, count)
            }
        )
    }

    multiplayerMode?.let { mode ->
        AlertDialog(
            onDismissRequest = { multiplayerMode = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Create ${mode.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pick Topic & Difficulty", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.take(6).forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat.id,
                                onClick = { selectedCategory = cat.id },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Difficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = selectedDifficulty == diff,
                                onClick = { selectedDifficulty = diff },
                                label = { Text(diff.label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val m = mode
                        multiplayerMode = null
                        onCreateRoom(m, selectedCategory, selectedDifficulty, 10) { room ->
                            createdRoom = room
                        }
                    }
                ) {
                    Text("Create Room")
                }
            },
            dismissButton = {
                TextButton(onClick = { multiplayerMode = null }) { Text("Cancel") }
            }
        )
    }

    createdRoom?.let { room ->
        val shareText = "Join my FicKle ${GameMode.safeValueOf(room.mode).title}! Use room code: ${room.id}"
        AlertDialog(
            onDismissRequest = { createdRoom = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Room Ready: ${room.id}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Share this unique room code with a friend so they can battle the exact same questions:")
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = room.id,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ext.blueAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Row {
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString(room.id))
                                    onShowMessage("Copied room code ${room.id}")
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy code")
                                }
                                IconButton(onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Invite Friend to FicKle"))
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "Share link")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                EditorialPrimaryButton(
                    text = "Start Now",
                    useLimeAccent = true,
                    onClick = {
                        val r = room
                        createdRoom = null
                        onStartRoomQuiz(r)
                    }
                )
            },
            dismissButton = {
                OutlinedButton(onClick = { createdRoom = null }) { Text("Later") }
            }
        )
    }
}
