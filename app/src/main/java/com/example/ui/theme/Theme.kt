package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class FicKleExtendedColors(
    val cardBorder: Color,
    val correct: Color,
    val correctContainer: Color,
    val incorrect: Color,
    val incorrectContainer: Color,
    val gold: Color,
    val silver: Color,
    val bronze: Color,
    val streak: Color,
    val limeAccent: Color,
    val coralAccent: Color,
    val blueAccent: Color,
    val inkText: Color,
    val isDark: Boolean
)

val LocalFicKleColors = staticCompositionLocalOf {
    FicKleExtendedColors(
        cardBorder = HairlineStone,
        correct = CorrectGreenLight,
        correctContainer = CorrectContainerLight,
        incorrect = IncorrectCoralLight,
        incorrectContainer = IncorrectContainerLight,
        gold = GoldPodium,
        silver = SilverPodium,
        bronze = BronzePodium,
        streak = DeepCoral,
        limeAccent = AcidLime,
        coralAccent = MutedCoral,
        blueAccent = MutedBlue,
        inkText = InkBlack,
        isDark = false
    )
}

private val LightEditorialColorScheme = lightColorScheme(
    primary = InkBlack,
    onPrimary = WarmIvory,
    primaryContainer = AcidLime,
    onPrimaryContainer = InkBlack,
    secondary = MutedBlue,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFE3E8F4),
    onSecondaryContainer = InkBlack,
    tertiary = MutedCoral,
    onTertiary = PureWhite,
    tertiaryContainer = Color(0xFFFAE6DF),
    onTertiaryContainer = InkBlack,
    background = WarmIvory,
    onBackground = InkBlack,
    surface = PureWhite,
    onSurface = InkBlack,
    surfaceVariant = WarmSand,
    onSurfaceVariant = MutedCharcoal,
    outline = HairlineStone,
    error = IncorrectCoralLight,
    onError = PureWhite
)

private val DarkEditorialColorScheme = darkColorScheme(
    primary = AcidLime,
    onPrimary = InkBlack,
    primaryContainer = Color(0xFF313B1E),
    onPrimaryContainer = AcidLime,
    secondary = MutedBlue,
    onSecondary = InkBlack,
    secondaryContainer = Color(0xFF283044),
    onSecondaryContainer = Color(0xFFD8E0F5),
    tertiary = MutedCoral,
    onTertiary = InkBlack,
    tertiaryContainer = Color(0xFF452820),
    onTertiaryContainer = Color(0xFFFAD8CD),
    background = DarkInkBackground,
    onBackground = WarmIvory,
    surface = DarkInkSurface,
    onSurface = WarmIvory,
    surfaceVariant = DarkInkElevated,
    onSurfaceVariant = DarkSecondaryText,
    outline = DarkHairline,
    error = IncorrectCoralDark,
    onError = InkBlack
)

val FicKleShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun FicKleTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkEditorialColorScheme else LightEditorialColorScheme
    val extendedColors = if (darkTheme) {
        FicKleExtendedColors(
            cardBorder = DarkHairline,
            correct = CorrectGreenDark,
            correctContainer = CorrectContainerDark,
            incorrect = IncorrectCoralDark,
            incorrectContainer = IncorrectContainerDark,
            gold = Color(0xFFE0B44A),
            silver = Color(0xFFAAB4C4),
            bronze = Color(0xFFD0855D),
            streak = MutedCoral,
            limeAccent = AcidLime,
            coralAccent = MutedCoral,
            blueAccent = MutedBlue,
            inkText = InkBlack,
            isDark = true
        )
    } else {
        FicKleExtendedColors(
            cardBorder = HairlineStone,
            correct = CorrectGreenLight,
            correctContainer = CorrectContainerLight,
            incorrect = IncorrectCoralLight,
            incorrectContainer = IncorrectContainerLight,
            gold = GoldPodium,
            silver = SilverPodium,
            bronze = BronzePodium,
            streak = DeepCoral,
            limeAccent = AcidLime,
            coralAccent = MutedCoral,
            blueAccent = MutedBlue,
            inkText = InkBlack,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalFicKleColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FicKleTypography,
            shapes = FicKleShapes,
            content = content
        )
    }
}
