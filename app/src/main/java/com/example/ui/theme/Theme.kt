package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4FC3F7),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF01579B),
    onPrimaryContainer = Color(0xFFB3E5FC),
    secondary = GoldAccent,
    onSecondary = Color(0xFF3F3000),
    secondaryContainer = Color(0xFF5A4600),
    onSecondaryContainer = GoldLight,
    tertiary = Color(0xFF81D4FA),
    onTertiary = Color(0xFF00344D),
    background = IslamicNightBg,
    onBackground = TextPrimaryDark,
    surface = IslamicNightSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = IslamicNightSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = Color(0xFF2B5B84)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = GoldDark,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = Color(0xFF0277BD),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightOutline
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Default to luminous Bleu Ciel (Sky Blue) interface
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
