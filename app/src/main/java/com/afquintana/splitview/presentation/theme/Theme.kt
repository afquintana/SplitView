package com.afquintana.splitview.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = SplitViewBlue,
    secondary = SplitViewGreen,
    tertiary = SplitViewAmber,
    background = SplitViewSurfaceLight,
    surface = Color.White,
    onPrimary = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = SplitViewBlue,
    secondary = SplitViewGreen,
    tertiary = SplitViewAmber,
    background = SplitViewSurfaceDark,
    surface = Color(0xFF16202A),
    onPrimary = Color.White,
)

@Composable
fun SplitViewTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = SplitViewTypography,
        content = content,
    )
}
