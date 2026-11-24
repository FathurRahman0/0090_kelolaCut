package com.example.kelolacut.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = White,

    secondary = WalnutBrown,
    onSecondary = White,

    tertiary = WoodBeige,
    onTertiary = TextPrimary,

    background = WarmCream,
    onBackground = TextPrimary,

    surface = White,
    onSurface = TextPrimary,

    error = ErrorRed,
    onError = White
)

private val DarkColorScheme = darkColorScheme(
    primary = WoodBeige,
    onPrimary = DarkGreen,

    secondary = LightBeige,
    onSecondary = TextPrimary,

    tertiary = WalnutBrown,
    onTertiary = White,

    background = DarkGreen,
    onBackground = WarmCream,

    surface = ForestGreen,
    onSurface = WarmCream,

    error = ErrorRed,
    onError = White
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
