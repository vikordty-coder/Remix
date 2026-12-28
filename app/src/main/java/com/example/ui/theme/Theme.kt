package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmerald,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldPrimary,
    secondary = AmberAccent,
    onSecondary = OnAmber,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = AmberAccent,
    tertiary = SkyTertiary,
    onTertiary = StudioBg,
    tertiaryContainer = SkyContainer,
    onTertiaryContainer = SkyTertiary,
    error = CoralAlert,
    onError = InkPrimary,
    errorContainer = CoralContainer,
    onErrorContainer = CoralAlert,
    background = StudioBg,
    onBackground = InkPrimary,
    surface = StudioSurface,
    onSurface = InkPrimary,
    surfaceVariant = StudioSurfaceHigh,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = StudioBg,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceHigh,
    surfaceContainerHigh = StudioSurfaceHighest,
    surfaceContainerHighest = StudioSurfaceHighest,
    outline = StudioBorder,
    outlineVariant = StudioBorder.copy(alpha = 0.6f)
)

val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ToonSawahTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioColorScheme,
        typography = StudioTypography,
        shapes = StudioShapes,
        content = content
    )
}
