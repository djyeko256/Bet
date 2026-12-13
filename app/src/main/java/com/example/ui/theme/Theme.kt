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

private val StadiumDarkColorScheme = darkColorScheme(
    primary = TurfEmerald,
    onPrimary = StadiumNight,
    primaryContainer = TurfEmeraldContainer,
    onPrimaryContainer = TurfEmerald,
    secondary = ChampionshipGold,
    onSecondary = StadiumNight,
    secondaryContainer = ChampionshipGoldContainer,
    onSecondaryContainer = ChampionshipGold,
    tertiary = SkyOddsBlue,
    onTertiary = StadiumNight,
    tertiaryContainer = SkyOddsBlueContainer,
    onTertiaryContainer = SkyOddsBlue,
    background = StadiumNight,
    onBackground = FrostWhite,
    surface = StadiumSurface,
    onSurface = FrostWhite,
    surfaceVariant = StadiumSurfaceElevated,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLow = StadiumSurface,
    surfaceContainer = StadiumSurfaceElevated,
    surfaceContainerHigh = StadiumSurfaceHigh,
    outline = StadiumOutline,
    outlineVariant = StadiumOutline.copy(alpha = 0.5f),
    error = LiveCrimson,
    onError = Color.White,
    errorContainer = LiveCrimsonContainer,
    onErrorContainer = LiveCrimson
)

private val PitchLightColorScheme = lightColorScheme(
    primary = PitchDayPrimary,
    onPrimary = Color.White,
    primaryContainer = PitchDayPrimaryContainer,
    onPrimaryContainer = PitchDayPrimary,
    secondary = PitchDaySecondary,
    onSecondary = Color.White,
    secondaryContainer = PitchDaySecondaryContainer,
    onSecondaryContainer = PitchDaySecondary,
    tertiary = SkyOddsBlue,
    onTertiary = StadiumNight,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0369A1),
    background = PitchDayBackground,
    onBackground = PitchDayText,
    surface = PitchDaySurface,
    onSurface = PitchDayText,
    surfaceVariant = PitchDaySurfaceVariant,
    onSurfaceVariant = PitchDayMuted,
    surfaceContainerLow = PitchDaySurface,
    surfaceContainer = PitchDaySurfaceVariant,
    surfaceContainerHigh = Color(0xFFDCE7E0),
    outline = PitchDayOutline,
    outlineVariant = PitchDayOutline.copy(alpha = 0.6f),
    error = LiveCrimson,
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E8),
    onErrorContainer = Color(0xFFBE123C)
)

val PitchEdgeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PitchEdgeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StadiumDarkColorScheme else PitchLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = PitchEdgeShapes,
        content = content
    )
}
