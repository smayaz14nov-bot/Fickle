package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SampleQuestionBank
import com.example.model.GameMode
import com.example.model.LeaderboardEntry
import com.example.model.QuizAttempt
import com.example.model.QuizPack
import com.example.model.UserProfile
import com.example.model.WeeklyChallenge
import com.example.ui.components.EditorialPrimaryButton
import com.example.ui.components.FicKleBrandFooter
import com.example.ui.components.QuizPackCard
import com.example.ui.components.UserAvatar
import com.example.ui.theme.LocalFicKleColors

@Composable
fun HomeScreen(
    profile: UserProfile,
    history: List<QuizAttempt>,
    leaderboard: List<LeaderboardEntry>,
    weeklyChallenges: List<WeeklyChallenge>,
    continuePlayingInfo: Triple<String, String, String>?,
    isAdmin: Boolean,
    onStartQuickPlay: () -> Unit,
    onStartDailyChallenge: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onPlayPack: (QuizPack) -> Unit,
    onResumeQuiz: (String, String, String) -> Unit,
    onOpenPlayArena: () -> Unit,
    onOpenCreateTab: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val ext = LocalFicKleColors.current
    var showNotifications by remember { mutableStateOf(false) }
    val today = remember { SampleQuestionBank.todayDateKey() }
    val rewardClaimedToday = profile.lastDailyRewardDate == today
    val dailyChallengeDoneToday = profile.lastDailyChallengeDate == today

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Editorial Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        UserAvatar(photoUrl = profile.photoUrl, username = profile.username, size = 46.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "WELCOME BACK",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.coralAccent
                            )
                            Text(
                                text = profile.username,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isAdmin) {
                            IconButton(
                                onClick = onOpenAdmin,
                                modifier = Modifier.testTag("home_admin_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Admin Studio",
                                    tint = ext.blueAccent
                                )
                            }
                        }
                        Box {
                            IconButton(
                                onClick = { showNotifications = true },
                                modifier = Modifier.testTag("notifications_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications & Weekly Challenges",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            if (!rewardClaimedToday || !dailyChallengeDoneToday) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .padding(top = 8.dp, end = 8.dp)
                                        .clip(CircleShape)
                                        .background(ext.coralAccent)
                                )
                            }
                        }
                    }
                }
            }

            // Crisp Editorial Metrics Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeStatTile(
                        label = "Streak",
                        value = "${profile.currentStreak}d",
                        icon = Icons.Default.LocalFireDepartment,
                        tint = ext.coralAccent,
                        modifier = Modifier.weight(1f)
                    )
                    HomeStatTile(
                        label = "Total XP",
                        value = "${profile.xp}",
                        icon = Icons.Default.Bolt,
                        tint = ext.blueAccent,
                        modifier = Modifier.weight(1f)
                    )
                    HomeStatTile(
                        label = "Level",
                        value = "Lv.${profile.level}",
                        icon = Icons.Default.Star,
                        tint = ext.inkText,
                        highlightLime = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Editorial Hero Banner
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.fillMaxWidth().height(148.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_banner),
                                contentDescription = "FicKle Arena Hero Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ext.limeAccent,
                                border = BorderStroke(1.dp, ext.inkText),
                                modifier = Modifier.padding(14.dp).align(Alignment.TopStart)
                            ) {
                                Text(
                                    text = "THINK FAST. GUESS SMART.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.inkText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Ready to challenge your brain?",
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                EditorialPrimaryButton(
                                    text = "START QUIZ",
                                    icon = Icons.Default.PlayArrow,
                                    useLimeAccent = true,
                                    onClick = onStartQuickPlay,
                                    modifier = Modifier.weight(1f).testTag("hero_start_quiz_button")
                                )
                                OutlinedButton(
                                    onClick = onOpenPlayArena,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(50.dp).testTag("hero_all_modes_button")
                                ) {
                                    Icon(Icons.Default.SportsEsports, contentDescription = "All 7 Modes", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("7 Modes")
                                }
                                IconButton(
                                    onClick = onOpenAiStudio,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .testTag("hero_ai_studio_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Quiz Studio", tint = ext.blueAccent)
                                }
                            }
                        }
                    }
                }
            }

            // Studio Banner Callout
            item {
                Surface(
                    onClick = onOpenCreateTab,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth().testTag("home_create_studio_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("QUIZ CREATOR STUDIO", style = MaterialTheme.typography.labelSmall, color = ext.blueAccent)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Build & publish your own quiz or generate one with AI",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ext.limeAccent,
                            border = BorderStroke(1.dp, ext.inkText)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Create Studio",
                                tint = ext.inkText,
                                modifier = Modifier.padding(8.dp).size(18.dp)
                            )
                        }
                    }
                }
            }

            // Daily Challenge + Daily Login Gift
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier
                            .weight(1.3f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onStartDailyChallenge)
                            .testTag("daily_challenge_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = ext.blueAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Daily Challenge",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (dailyChallengeDoneToday) "Completed today! Replay anytime" else "10 fresh questions • Extend your streak",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (rewardClaimedToday) MaterialTheme.colorScheme.surface else ext.limeAccent
                        ),
                        border = BorderStroke(1.dp, if (rewardClaimedToday) ext.cardBorder else ext.inkText),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !rewardClaimedToday, onClick = onClaimDailyReward)
                            .testTag("daily_reward_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CardGiftcard,
                                    contentDescription = null,
                                    tint = if (rewardClaimedToday) MaterialTheme.colorScheme.onSurfaceVariant else ext.inkText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (rewardClaimedToday) "Claimed" else "Daily Gift",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (rewardClaimedToday) MaterialTheme.colorScheme.onSurface else ext.inkText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (rewardClaimedToday) "Come back tomorrow" else "+${100 + (profile.currentStreak.coerceAtMost(7) * 20)} XP ready",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (rewardClaimedToday) MaterialTheme.colorScheme.onSurfaceVariant else ext.inkText
                            )
                        }
                    }
                }
            }

            // Continue Playing
            if (continuePlayingInfo != null) {
                val (qId, qTitle, catId) = continuePlayingInfo
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.coralAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onResumeQuiz(qId, qTitle, catId) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("CONTINUE PLAYING", style = MaterialTheme.typography.labelSmall, color = ext.coralAccent)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(qTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.PlayArrow, contentDescription = "Resume", tint = ext.coralAccent)
                        }
                    }
                }
            }

            // Featured Quizzes
            item {
                SectionHeader(title = "Featured Quizzes", subtitle = "Handpicked editorial packs")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(SampleQuestionBank.featuredQuizzes, key = { it.id }) { pack ->
                        QuizPackCard(pack = pack, onClick = { onPlayPack(pack) })
                    }
                }
            }

            // Trending Now
            item {
                SectionHeader(title = "Trending Now", subtitle = "Most played across FicKle")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(SampleQuestionBank.trendingQuizzes, key = { it.id }) { pack ->
                        QuizPackCard(pack = pack, onClick = { onPlayPack(pack) })
                    }
                }
            }

            // Weekly Leaderboard Preview
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(title = "Weekly Leaderboard", subtitle = "Top thinkers this week")
                    TextButton(onClick = onOpenLeaderboard) {
                        Text("See All")
                        Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val topWeekly = leaderboard.sortedByDescending { it.weeklyXp }.take(3)
                        if (topWeekly.isEmpty()) {
                            Text(
                                text = "Complete a quiz to claim #1 on this week's leaderboard!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            topWeekly.forEachIndexed { idx, entry ->
                                val rankColor = when (idx) {
                                    0 -> ext.gold
                                    1 -> ext.silver
                                    else -> ext.bronze
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "#${idx + 1}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = rankColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.width(32.dp)
                                        )
                                        UserAvatar(photoUrl = entry.photoUrl, username = entry.username, size = 34.dp, borderColor = rankColor)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(entry.username, style = MaterialTheme.typography.titleMedium)
                                            Text("Lv.${entry.level}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Text(
                                        text = "${entry.weeklyXp} XP",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ext.blueAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (idx < topWeekly.lastIndex) {
                                    HorizontalDivider(color = ext.cardBorder)
                                }
                            }
                        }
                    }
                }
            }

            // Recently Played
            item {
                SectionHeader(title = "Recently Played", subtitle = "Your latest arena runs")
                Spacer(modifier = Modifier.height(8.dp))
                if (history.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No quizzes played yet. Tap START QUIZ above to begin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        history.take(4).forEach { attempt ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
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
                                        Text(attempt.quizTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = "${GameMode.safeValueOf(attempt.gameMode).title} • ${attempt.correctCount}/${attempt.totalQuestions} correct",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = ext.correctContainer
                                    ) {
                                        Text(
                                            text = "+${attempt.xpEarned} XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.correct,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                FicKleBrandFooter()
            }
        }
    }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Notifications & Weekly Challenges") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (!rewardClaimedToday) {
                        Text("• Your Daily Login Gift is ready to claim!", color = ext.coralAccent, fontWeight = FontWeight.SemiBold)
                    }
                    if (!dailyChallengeDoneToday) {
                        Text("• Today's Daily Challenge is open — extend your streak.", color = ext.blueAccent)
                    }
                    weeklyChallenges.forEach { ch ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(ch.title, style = MaterialTheme.typography.titleMedium)
                                Text("+${ch.rewardXp} XP", style = MaterialTheme.typography.labelSmall, color = ext.blueAccent)
                            }
                            Text(ch.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { ch.currentCount.toFloat() / ch.targetCount.coerceAtLeast(1) },
                                color = ext.correct,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun HomeStatTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    highlightLime: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ext = LocalFicKleColors.current
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlightLime) ext.limeAccent else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, if (highlightLime) ext.inkText else ext.cardBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    value,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (highlightLime) ext.inkText else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlightLime) ext.inkText.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
