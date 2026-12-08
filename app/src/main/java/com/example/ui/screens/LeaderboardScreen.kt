package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.LeaderboardEntry
import com.example.model.UserProfile
import com.example.ui.components.FicKleBrandFooter
import com.example.ui.components.UserAvatar
import com.example.ui.theme.LocalFicKleColors

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntry>,
    profile: UserProfile,
    onAddFriend: (String) -> Unit
) {
    val ext = LocalFicKleColors.current
    val tabs = listOf("Global", "Weekly", "Monthly", "Friends")
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddFriendDialog by remember { mutableStateOf(false) }
    var friendUidInput by remember { mutableStateOf("") }

    val ranked = remember(entries, selectedTab, profile.friendUids) {
        when (selectedTab) {
            1 -> entries.sortedByDescending { it.weeklyXp }
            2 -> entries.sortedByDescending { it.monthlyXp }
            3 -> entries.filter { it.userId == profile.userId || it.userId in profile.friendUids }
                .sortedByDescending { it.xp }
            else -> entries.sortedByDescending { it.xp }
        }
    }

    fun xpForTab(entry: LeaderboardEntry): Long = when (selectedTab) {
        1 -> entry.weeklyXp
        2 -> entry.monthlyXp
        else -> entry.xp
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("RANKINGS", style = MaterialTheme.typography.labelSmall, color = ext.coralAccent)
                        Text("Leaderboard", style = MaterialTheme.typography.displayMedium)
                    }
                    IconButton(
                        onClick = { showAddFriendDialog = true },
                        modifier = Modifier.testTag("add_friend_button")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add Friend", tint = ext.blueAccent)
                    }
                }
            }

            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }
            }

            if (ranked.isNotEmpty()) {
                item {
                    val top3 = ranked.take(3)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val podiumOrder = when (top3.size) {
                            3 -> listOf(1 to top3[1], 0 to top3[0], 2 to top3[2])
                            2 -> listOf(0 to top3[0], 1 to top3[1])
                            else -> listOf(0 to top3[0])
                        }
                        podiumOrder.forEach { (rankIdx, entry) ->
                            val badgeColor = when (rankIdx) {
                                0 -> ext.gold
                                1 -> ext.silver
                                else -> ext.bronze
                            }
                            PodiumCard(
                                rank = rankIdx + 1,
                                entry = entry,
                                xpValue = xpForTab(entry),
                                accentColor = badgeColor,
                                isFirst = rankIdx == 0,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (ranked.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (selectedTab == 3) "No friends added yet. Tap Add Friend above to track a friend's User ID." else "No leaderboard records yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(ranked, key = { _, e -> e.userId }) { index, entry ->
                    val isMe = entry.userId == profile.userId
                    val rankColor = when (index) {
                        0 -> ext.gold
                        1 -> ext.silver
                        2 -> ext.bronze
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMe) ext.limeAccent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, if (isMe) ext.inkText else ext.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "#${index + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = rankColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(36.dp)
                                )
                                UserAvatar(
                                    photoUrl = entry.photoUrl,
                                    username = entry.username,
                                    size = 40.dp,
                                    borderColor = rankColor
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isMe) "${entry.username} (You)" else entry.username,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Lv.${entry.level} • ${entry.currentStreak}d streak",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "${xpForTab(entry)} XP",
                                style = MaterialTheme.typography.titleMedium,
                                color = ext.blueAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item { FicKleBrandFooter() }
        }
    }

    if (showAddFriendDialog) {
        AlertDialog(
            onDismissRequest = { showAddFriendDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Add Friend to Leaderboard") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your User ID: ${profile.userId}", style = MaterialTheme.typography.labelSmall, color = ext.blueAccent)
                    OutlinedTextField(
                        value = friendUidInput,
                        onValueChange = { friendUidInput = it },
                        label = { Text("Friend's User ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddFriend(friendUidInput)
                    friendUidInput = ""
                    showAddFriendDialog = false
                }) { Text("Add Friend") }
            },
            dismissButton = {
                TextButton(onClick = { showAddFriendDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PodiumCard(
    rank: Int,
    entry: LeaderboardEntry,
    xpValue: Long,
    accentColor: Color,
    isFirst: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalFicKleColors.current
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFirst) ext.limeAccent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.5.dp, if (isFirst) ext.inkText else ext.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = if (isFirst) 18.dp else 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.EmojiEvents, contentDescription = "Rank $rank", tint = accentColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            UserAvatar(
                photoUrl = entry.photoUrl,
                username = entry.username,
                size = if (isFirst) 54.dp else 44.dp,
                borderColor = accentColor
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = entry.username,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = "#$rank • $xpValue XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}
