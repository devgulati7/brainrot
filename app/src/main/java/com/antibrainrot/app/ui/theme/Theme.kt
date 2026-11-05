package com.antibrainrot.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Typography = Typography()

private val EditorialColorScheme = lightColorScheme(
    primary = EvergreenPrimary,
    onPrimary = OnEvergreen,
    primaryContainer = SageBackground,
    onPrimaryContainer = EvergreenPrimary,
    secondary = GraySecondary,
    onSecondary = IvorySurface,
    secondaryContainer = IvorySurfaceMuted,
    onSecondaryContainer = InkPrimary,
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = IvorySurface,
    onSurface = InkPrimary,
    surfaceVariant = IvorySurfaceMuted,
    onSurfaceVariant = GraySecondary,
    outline = IvoryBorder,
    outlineVariant = IvoryDivider,
    error = MutedRust,
    onError = Color.White
)

@Composable
fun AntiBrainrotTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EditorialColorScheme,
        typography = Typography,
        content = content
    )
}
