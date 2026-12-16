package com.example.poteryano.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = PurplePrimary,
    onPrimary = WhiteSurface,
    secondary = PurpleSecondary,
    onSecondary = WhiteSurface,
    background = PurpleLightBg,
    onBackground = TextDark,
    surface = WhiteSurface,
    onSurface = TextDark,
    secondaryContainer = PurpleChipBg,
    onSecondaryContainer = PurplePrimary
)

private val DarkColors = darkColorScheme(
    primary = PurpleDarkPrimary,
    onPrimary = DarkBg,
    secondary = PurpleSecondary,
    background = DarkBg,
    onBackground = WhiteSurface,
    surface = DarkSurface,
    onSurface = WhiteSurface
)

@Composable
fun PoteryanoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}