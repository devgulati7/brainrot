package com.antibrainrot.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Typography = AppTypography

private val RefinedColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = OnPrimaryBlue,
    primaryContainer = BlueContainer,
    onPrimaryContainer = PrimaryBlue,
    secondary = InkSecondary,
    onSecondary = SurfaceClean,
    secondaryContainer = SurfaceSubtle,
    onSecondaryContainer = InkPrimary,
    background = CanvasWarm,
    onBackground = InkPrimary,
    surface = SurfaceClean,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    outline = LineDivider,
    outlineVariant = LineDivider,
    error = RustMuted,
    onError = Color.White
)

@Composable
fun AntiBrainrotTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RefinedColorScheme,
        typography = Typography,
        content = content
    )
}
