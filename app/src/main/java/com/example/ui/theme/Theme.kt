package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val UmpetinDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = CrimsonDeep,
    onPrimaryContainer = Color(0xFFFEE2E2),
    secondary = CrimsonBright,
    onSecondary = Color.White,
    secondaryContainer = ObsidianSurfaceHigh,
    onSecondaryContainer = TextPrimary,
    tertiary = AmberWarning,
    onTertiary = Color(0xFF1A1200),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = Color(0xFF2E3444),
    outline = ObsidianBorderStrong,
    outlineVariant = ObsidianBorder,
    error = ErrorRose,
    onError = Color(0xFF31000B),
    errorContainer = CrimsonMuted,
    onErrorContainer = Color(0xFFFFDADF),
)

private val UmpetinShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun UmpetinTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = UmpetinDarkColorScheme,
        typography = UmpetinTypography,
        shapes = UmpetinShapes,
        content = content,
    )
}
