
package com.example.projectapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = HealthGreen,
    onPrimary = CardWhite,

    secondary = HealthGreenLight,
    onSecondary = TextDark,

    tertiary = SoftBlue,
    onTertiary = TextDark,

    background = AppBackground,
    onBackground = TextDark,

    surface = CardWhite,
    onSurface = TextDark,

    error = DangerRed,
    onError = CardWhite,

    surfaceVariant = SoftMint,
    onSurfaceVariant = TextSecondary
)

private val DarkColorScheme = darkColorScheme(
    primary = HealthGreenLight,
    onPrimary = DarkBackground,

    secondary = HealthGreen,
    onSecondary = CardWhite,

    tertiary = SoftBlue,
    onTertiary = DarkBackground,

    background = DarkBackground,
    onBackground = DarkText,

    surface = DarkSurface,
    onSurface = DarkText,

    error = DangerRed,
    onError = CardWhite
)

@Composable
fun ProjectAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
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
