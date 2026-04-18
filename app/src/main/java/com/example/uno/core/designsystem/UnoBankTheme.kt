package com.example.uno.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Ink900,
    onPrimary = White,
    secondary = Mint500,
    onSecondary = White,
    tertiary = Gold500,
    onTertiary = Ink900,
    background = Cloud50,
    onBackground = Ink900,
    surface = White,
    onSurface = Ink900,
    surfaceVariant = Cloud100,
    onSurfaceVariant = Slate500,
    error = Coral500,
    onError = White,
)

private val DarkColors = darkColorScheme(
    primary = White,
    onPrimary = Ink900,
    secondary = Mint500,
    onSecondary = Ink900,
    tertiary = Gold500,
    onTertiary = Ink900,
    background = Ink900,
    onBackground = White,
    surface = Ink700,
    onSurface = White,
    surfaceVariant = Ink500,
    onSurfaceVariant = Cloud100,
    error = Coral500,
    onError = White,
)

@Composable
fun UnoBankTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = BankTypography,
        content = content,
    )
}
