package com.example.kelolacut.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = White,
    primaryContainer = SoftGreen,
    onPrimaryContainer = ForestGreen,
    inversePrimary = WoodBeige,
    secondary = WalnutBrown,
    onSecondary = White,
    secondaryContainer = SoftTan,
    onSecondaryContainer = ForestGreen,
    tertiary = WoodBeige,
    onTertiary = TextPrimary,
    tertiaryContainer = SoftPeach,
    onTertiaryContainer = WalnutBrown,
    background = WarmCream,
    onBackground = TextPrimary,
    surface = White,
    onSurface = TextPrimary,
    surfaceVariant = SoftTan,
    onSurfaceVariant = TextSecondary,
    surfaceTint = Color.Transparent,
    inverseSurface = DarkGreen,
    inverseOnSurface = WarmCream,
    error = ErrorRed,
    onError = White,
    errorContainer = SoftRed,
    onErrorContainer = ErrorRed,
    outline = BorderBeige,
    outlineVariant = LightBeige,
    scrim = Color(0x66000000),
    surfaceBright = White,
    surfaceDim = LightBeige,
    surfaceContainerLowest = White,
    surfaceContainerLow = WarmCream,
    surfaceContainer = White,
    surfaceContainerHigh = White,
    surfaceContainerHighest = SoftTan
)

private val DarkColorScheme = darkColorScheme(
    primary = WoodBeige,
    onPrimary = DarkGreen,
    primaryContainer = ForestGreen,
    onPrimaryContainer = WarmCream,
    secondary = LightBeige,
    onSecondary = TextPrimary,
    secondaryContainer = WalnutBrown,
    onSecondaryContainer = White,
    tertiary = WalnutBrown,
    onTertiary = White,
    tertiaryContainer = DarkGreen,
    onTertiaryContainer = WoodBeige,
    background = DarkGreen,
    onBackground = WarmCream,
    surface = ForestGreen,
    onSurface = WarmCream,
    surfaceVariant = DarkGreen,
    onSurfaceVariant = LightBeige,
    surfaceTint = Color.Transparent,
    error = ErrorRed,
    onError = White,
    errorContainer = SoftRed,
    onErrorContainer = ErrorRed,
    outline = WoodBeige,
    outlineVariant = ForestGreen,
    surfaceContainerLowest = DarkGreen,
    surfaceContainerLow = DarkGreen,
    surfaceContainer = ForestGreen,
    surfaceContainerHigh = ForestGreen,
    surfaceContainerHighest = WalnutBrown
)

@Composable
fun KelolaCutTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
