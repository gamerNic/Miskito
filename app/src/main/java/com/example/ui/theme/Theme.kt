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

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = CrispWhite,
    primaryContainer = Color(0xFFD6E4F5),
    onPrimaryContainer = NavyDeep,
    secondary = TurquoisePrimary,
    onSecondary = CrispWhite,
    secondaryContainer = LagoonContainer,
    onSecondaryContainer = Color(0xFF00363A),
    tertiary = ReferenceBlue,
    onTertiary = CrispWhite,
    tertiaryContainer = ReferenceBgLight,
    onTertiaryContainer = NavyDeep,
    background = MistBackground,
    onBackground = InkPrimary,
    surface = CrispWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftSlateSurface,
    onSurfaceVariant = InkSecondary,
    outline = SubtleOutline,
    outlineVariant = Color(0xFFDAE8ED),
    error = ErrorCoral,
    onError = CrispWhite,
    errorContainer = ErrorBgLight,
    onErrorContainer = Color(0xFF6B1410)
)

private val DarkColorScheme = darkColorScheme(
    primary = TurquoiseLight,
    onPrimary = NavyDeep,
    primaryContainer = NavyMedium,
    onPrimaryContainer = Color(0xFFD6E8FA),
    secondary = TurquoiseVibrant,
    onSecondary = NavyDeep,
    secondaryContainer = LagoonContainerDark,
    onSecondaryContainer = Color(0xFFB5F2F2),
    tertiary = Color(0xFF7BB8F5),
    onTertiary = NavyDeep,
    tertiaryContainer = ReferenceBgDark,
    onTertiaryContainer = Color(0xFFD6EAFF),
    background = DarkAbyss,
    onBackground = DarkInk,
    surface = DarkNavySurface,
    onSurface = DarkInk,
    surfaceVariant = DarkElevated,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1A3552),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF420A08),
    errorContainer = ErrorBgDark,
    onErrorContainer = Color(0xFFFFDAD6)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MiskitoAiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
