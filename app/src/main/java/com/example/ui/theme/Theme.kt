package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = RewardGold,
    onPrimary = ObsidianBg,
    primaryContainer = RoyalPurpleDeep,
    onPrimaryContainer = CrispWhite,
    secondary = RoyalPurple,
    onSecondary = CrispWhite,
    secondaryContainer = PlumSurfaceElevated,
    onSecondaryContainer = SoftLavenderText,
    tertiary = RewardGoldBright,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = CrispWhite,
    surface = PlumSurface,
    onSurface = CrispWhite,
    surfaceVariant = PlumSurfaceElevated,
    onSurfaceVariant = SoftLavenderText,
    surfaceContainerLow = PlumSurface,
    surfaceContainer = PlumSurfaceElevated,
    surfaceContainerHigh = PlumSurfaceHigh,
    outline = PlumOutline,
    outlineVariant = PlumOutlineSubtle,
    error = DangerRose,
    onError = CrispWhite
)

private val LightColorScheme = lightColorScheme(
    primary = RoyalPurple,
    onPrimary = PureWhite,
    primaryContainer = RewardGoldBright,
    onPrimaryContainer = InkDark,
    secondary = RewardGoldDeep,
    onSecondary = InkDark,
    secondaryContainer = LavenderSurface,
    onSecondaryContainer = RoyalPurpleDeep,
    tertiary = RewardGold,
    onTertiary = InkDark,
    background = AlabasterBg,
    onBackground = InkDark,
    surface = PureWhite,
    onSurface = InkDark,
    surfaceVariant = LavenderSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = AlabasterBg,
    surfaceContainer = LavenderSurface,
    surfaceContainerHigh = LavenderSurfaceHigh,
    outline = LavenderOutline,
    outlineVariant = LavenderSurface,
    error = DangerRose,
    onError = PureWhite
)

val CashRewardsShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CashRewardsTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CashRewardsTypography,
        shapes = CashRewardsShapes,
        content = content
    )
}
