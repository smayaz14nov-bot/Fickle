package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CustomQuizDoc
import com.example.model.Difficulty
import com.example.model.QuizCategory
import com.example.model.QuizPack
import com.example.ui.theme.LocalFicKleColors
import com.example.ui.theme.WarmIvory

enum class MainTab(val route: String, val label: String) {
    HOME("home", "Home"),
    EXPLORE("explore", "Explore"),
    CREATE("create", "Create"),
    LEADERBOARD("leaderboard", "Ranks"),
    PROFILE("profile", "Profile")
}

fun categoryIconForKey(key: String): ImageVector = when (key) {
    "public" -> Icons.Default.Public
    "science" -> Icons.Default.Science
    "history_edu" -> Icons.Default.HistoryEdu
    "explore" -> Icons.Default.Explore
    "sports" -> Icons.Default.Sports
    "movie" -> Icons.Default.Movie
    "sports_cricket" -> Icons.Default.SportsCricket
    "sports_soccer" -> Icons.Default.SportsSoccer
    "calculate" -> Icons.Default.Calculate
    "psychology" -> Icons.Default.Psychology
    "code" -> Icons.Default.Code
    "lightbulb" -> Icons.Default.Lightbulb
    "trending_up" -> Icons.Default.TrendingUp
    "newspaper" -> Icons.Default.Newspaper
    "military_tech" -> Icons.Default.MilitaryTech
    "bolt" -> Icons.Default.Bolt
    "verified" -> Icons.Default.Verified
    "local_fire_department" -> Icons.Default.LocalFireDepartment
    "emoji_events" -> Icons.Default.EmojiEvents
    "auto_awesome" -> Icons.Default.AutoAwesome
    "shield" -> Icons.Default.Shield
    else -> Icons.Default.Star
}

@Composable
fun UserAvatar(
    photoUrl: String?,
    username: String,
    size: Dp = 44.dp,
    borderColor: Color = MaterialTheme.colorScheme.outline
) {
    val ext = LocalFicKleColors.current
    val initials = username.trim().take(2).uppercase().ifBlank { "FK" }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(ext.limeAccent.copy(alpha = 0.28f))
            .border(1.5.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "$username avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private const val FICKLE_LOGO_ASPECT_RATIO = 1086f / 335f

@Composable
fun FicKleBrandLogo(
    modifier: Modifier = Modifier,
    height: Dp = 32.dp,
    contentDescription: String = "FicKle Logo",
    onClick: (() -> Unit)? = null
) {
    val ext = LocalFicKleColors.current
    val clickableModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    } else {
        modifier
    }

    if (ext.isDark) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = WarmIvory,
            border = BorderStroke(1.dp, ext.limeAccent),
            modifier = clickableModifier
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_fickle_logo),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .height(height)
                    .aspectRatio(FICKLE_LOGO_ASPECT_RATIO)
            )
        }
    } else {
        Box(
            modifier = clickableModifier,
            contentAlignment = Alignment.CenterStart
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_fickle_logo),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(height)
                    .aspectRatio(FICKLE_LOGO_ASPECT_RATIO)
            )
        }
    }
}

@Composable
fun FicKleBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    contentDescription: String = "FicKle",
    onClick: (() -> Unit)? = null
) {
    val clickableModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
    } else {
        modifier
    }

    Image(
        painter = painterResource(id = R.drawable.ic_fickle_mark),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = clickableModifier.size(size)
    )
}

@Composable
fun FicKleTopBrandBar(
    currentTab: MainTab,
    onLogoClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: @Composable () -> Unit = {}
) {
    val ext = LocalFicKleColors.current
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FicKleBrandLogo(
                    height = 30.dp,
                    contentDescription = "FicKle Home",
                    onClick = onLogoClick,
                    modifier = Modifier.testTag("nav_brand_home")
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.cardBorder)
                    ) {
                        Text(
                            text = currentTab.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    trailingContent()
                }
            }
            HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
        }
    }
}

@Composable
fun FicKleLoadingView(
    message: String = "Loading your FicKle studio...",
    modifier: Modifier = Modifier
) {
    val ext = LocalFicKleColors.current
    val transition = rememberInfiniteTransition(label = "fickleLoadingTransition")
    val pulseScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoScale"
    )
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            FicKleBrandLogo(
                height = 54.dp,
                contentDescription = "FicKle Loading",
                modifier = Modifier
                    .scale(pulseScale)
                    .alpha(pulseAlpha)
                    .testTag("loading_brand_logo")
            )
            androidx.compose.material3.LinearProgressIndicator(
                color = ext.limeAccent,
                trackColor = ext.inkText,
                modifier = Modifier
                    .width(180.dp)
                    .height(6.dp)
                    .clip(CircleShape)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun FicKleBrandFooter(
    modifier: Modifier = Modifier,
    onLogoClick: (() -> Unit)? = null
) {
    val ext = LocalFicKleColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
        Spacer(modifier = Modifier.height(4.dp))
        FicKleBrandLogo(
            height = 24.dp,
            contentDescription = "FicKle",
            onClick = onLogoClick,
            modifier = Modifier
                .wrapContentWidth()
                .testTag("brand_logo_footer")
        )
        Text(
            text = "Think Fast. Guess Smart.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EditorialPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    useLimeAccent: Boolean = false
) {
    val ext = LocalFicKleColors.current
    val containerColor = if (!enabled) {
        MaterialTheme.colorScheme.surfaceVariant
    } else if (useLimeAccent) {
        ext.limeAccent
    } else {
        MaterialTheme.colorScheme.primary
    }
    val contentColor = if (!enabled) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else if (useLimeAccent) {
        ext.inkText
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = if (useLimeAccent && enabled) BorderStroke(1.dp, ext.inkText) else null,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier.height(50.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FicKleBottomNavBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val ext = LocalFicKleColors.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = currentTab == tab
                if (tab == MainTab.CREATE) {
                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(10.dp),
                        color = ext.limeAccent,
                        border = BorderStroke(if (selected) 2.dp else 1.25.dp, ext.inkText),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("nav_create")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Create Quiz",
                                tint = ext.inkText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Create",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.inkText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    val icon = when (tab) {
                        MainTab.HOME -> if (selected) Icons.Default.Home else Icons.Outlined.Home
                        MainTab.EXPLORE -> if (selected) Icons.Default.Explore else Icons.Outlined.Explore
                        MainTab.LEADERBOARD -> if (selected) Icons.Default.Leaderboard else Icons.Outlined.Leaderboard
                        MainTab.PROFILE -> if (selected) Icons.Default.Person else Icons.Outlined.Person
                        MainTab.CREATE -> Icons.Default.Add
                    }
                    val tint by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "navTint"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectTab(tab) }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("nav_${tab.route}")
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = tint,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .height(2.dp)
                                    .background(ext.coralAccent, CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FicKleNavRail(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val ext = LocalFicKleColors.current
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        MainTab.entries.forEach { tab ->
            val selected = currentTab == tab
            val icon = when (tab) {
                MainTab.HOME -> Icons.Default.Home
                MainTab.EXPLORE -> Icons.Default.Explore
                MainTab.CREATE -> Icons.Default.Add
                MainTab.LEADERBOARD -> Icons.Default.Leaderboard
                MainTab.PROFILE -> Icons.Default.Person
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    if (tab == MainTab.CREATE) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ext.limeAccent,
                            border = BorderStroke(1.dp, ext.inkText)
                        ) {
                            Icon(
                                icon,
                                contentDescription = tab.label,
                                tint = ext.inkText,
                                modifier = Modifier.padding(6.dp).size(20.dp)
                            )
                        }
                    } else {
                        Icon(icon, contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("rail_${tab.route}")
            )
        }
    }
}

@Composable
fun CategoryCard(
    category: QuizCategory,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFicKleColors.current
    val accent = Color(category.accentColorHex)
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("category_${category.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIconForKey(category.iconKey),
                        contentDescription = category.name,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite ${category.name}",
                        tint = if (isFavorite) ext.coralAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = category.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = ext.cardBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${category.quizCount} Quizzes",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun QuizPackCard(
    pack: QuizPack,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalFicKleColors.current
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = modifier
            .width(248.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("quiz_pack_${pack.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = pack.difficulty.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "${pack.questionCount} QS",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.blueAccent
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = pack.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = pack.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ext.limeAccent,
                    border = BorderStroke(1.dp, ext.inkText)
                ) {
                    Text(
                        text = "Start Quiz",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.inkText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizConfigDialog(
    title: String,
    subtitle: String,
    initialDifficulty: Difficulty = Difficulty.Medium,
    initialCount: Int = 10,
    onDismiss: () -> Unit,
    onStart: (Difficulty, Int) -> Unit
) {
    val ext = LocalFicKleColors.current
    var selectedDiff by remember { mutableStateOf(initialDifficulty) }
    var selectedCount by remember { mutableIntStateOf(initialCount) }
    val counts = listOf(5, 10, 15, 20)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column {
                Text(text = title, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Difficulty", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Difficulty.entries.forEach { diff ->
                        FilterChip(
                            selected = selectedDiff == diff,
                            onClick = { selectedDiff = diff },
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
                            selected = selectedCount == cnt,
                            onClick = { selectedCount = cnt },
                            label = { Text("$cnt") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ext.limeAccent,
                                selectedLabelColor = ext.inkText
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onStart(selectedDiff, selectedCount) },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("confirm_start_quiz")
            ) {
                Text("Start Quiz")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun QuizShareDialog(
    quiz: CustomQuizDoc,
    onDismiss: () -> Unit,
    onCopied: (String) -> Unit
) {
    val ext = LocalFicKleColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val code = quiz.shareCode.ifBlank { quiz.id }
    val shareLink = quiz.shareLink

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column {
                Text("Share Quiz", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${quiz.title} • ${quiz.resolvedVisibility.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, ext.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "SHARE CODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = code,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = shareLink,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.blueAccent
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(shareLink))
                            onCopied("Quiz link copied to clipboard!")
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("copy_quiz_link_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Link")
                    }
                    Button(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Try my FicKle quiz \"${quiz.title}\"!\nCode: $code\nLink: $shareLink"
                                )
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share FicKle Quiz"))
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ext.limeAccent,
                            contentColor = ext.inkText
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}
