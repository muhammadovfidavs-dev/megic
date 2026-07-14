package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val OneUi8ColorScheme = darkColorScheme(
    primary = OneUiBlue,
    secondary = OneUiIndigo,
    tertiary = OneUiLavender,
    background = OneUiBackground,
    surface = OneUiSurface,
    surfaceVariant = OneUiSurfaceVariant,
    onPrimary = OneUiWhite,
    onSecondary = OneUiWhite,
    onTertiary = OneUiWhite,
    onBackground = OneUiWhite,
    onSurface = OneUiWhite,
    onSurfaceVariant = OneUiWhite.copy(alpha = 0.8f)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OneUi8ColorScheme,
        typography = Typography,
        content = content
    )
}
