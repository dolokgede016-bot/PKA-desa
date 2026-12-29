package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = CivicEmerald,
    onPrimary = Color.White,
    primaryContainer = CivicEmeraldContainer,
    onPrimaryContainer = OnCivicEmeraldContainer,
    secondary = HeritageGold,
    onSecondary = Color.White,
    secondaryContainer = HeritageGoldContainer,
    onSecondaryContainer = OnHeritageGoldContainer,
    tertiary = RiverBlue,
    onTertiary = Color.White,
    tertiaryContainer = RiverBlueContainer,
    onTertiaryContainer = OnRiverBlueContainer,
    background = ParchmentBg,
    onBackground = InkPrimary,
    surface = ParchmentBg,
    onSurface = InkPrimary,
    surfaceVariant = SoftTintSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFF8FAF8),
    surfaceContainer = SoftTintSurface,
    surfaceContainerHigh = Color(0xFFE5EBE6),
    outline = HairlineOutline,
    outlineVariant = HairlineSubtle,
    error = StatusDanger,
    onError = Color.White,
    errorContainer = StatusDangerBg,
    onErrorContainer = Color(0xFF5A0B06)
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF02261A),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFB4F0D6),
    secondary = HeritageGoldSoft,
    onSecondary = Color(0xFF3E2600),
    secondaryContainer = Color(0xFF5C3B04),
    onSecondaryContainer = HeritageGoldContainer,
    tertiary = Color(0xFF7EC8EE),
    onTertiary = Color(0xFF042638),
    tertiaryContainer = Color(0xFF10415B),
    onTertiaryContainer = RiverBlueContainer,
    background = DarkForestBg,
    onBackground = DarkInk,
    surface = DarkForestBg,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = DarkSurface,
    surfaceContainerLow = Color(0xFF17221E),
    surfaceContainer = DarkSurfaceHigh,
    surfaceContainerHigh = Color(0xFF23322C),
    outline = DarkOutline,
    outlineVariant = Color(0xFF23312B),
    error = Color(0xFFF97066),
    onError = Color(0xFF470C07),
    errorContainer = Color(0xFF601410),
    onErrorContainer = Color(0xFFFEE4E2)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun SimPkaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
