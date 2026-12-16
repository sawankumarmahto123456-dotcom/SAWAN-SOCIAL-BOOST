package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SawanDarkColorScheme = darkColorScheme(
    primary = RoyalPurple,
    onPrimary = IceWhite,
    primaryContainer = DeepPurpleContainer,
    onPrimaryContainer = SoftLavender,
    secondary = LuxuryGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = BrightGold,
    tertiary = CyanAccent,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = IceWhite,
    surface = DeepNavy,
    onSurface = IceWhite,
    surfaceVariant = CardNavy,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepNavy,
    surfaceContainer = CardNavy,
    surfaceContainerHigh = ElevatedNavy,
    outline = BorderNavy,
    outlineVariant = BorderNavy,
    error = CrimsonAlert,
    onError = IceWhite
)

val SawanShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SawanSocialBoostTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SawanDarkColorScheme,
        typography = SawanTypography,
        shapes = SawanShapes,
        content = content
    )
}
