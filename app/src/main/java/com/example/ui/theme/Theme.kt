package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VixerDarkColorScheme = darkColorScheme(
    primary = CrimsonAccent,
    onPrimary = Color.White,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = TextPrimary,
    secondary = CyanHighlight,
    onSecondary = ObsidianBackground,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = AmberCoin,
    onTertiary = ObsidianBackground,
    background = ObsidianBackground,
    onBackground = TextPrimary,
    surface = ElevatedSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = DangerRed,
    onError = Color.White
)

private val VixerShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun VixerMovieTheme(
    largeText: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VixerDarkColorScheme,
        typography = buildVixerTypography(largeText = largeText),
        shapes = VixerShapes,
        content = content
    )
}
