package com.jarvis.assistant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * JARVIS theme with premium dark mode and cyan/blue futuristic accents.
 */
object JarvisTheme {

    val ACCENT_CYAN = Color(0xFF00D4FF)
    val ACCENT_BLUE = Color(0xFF2A6FB4)
    val ACCENT_PURPLE = Color(0xFF9B59B6)
    val ACCENT_ORANGE = Color(0xFFFF7F3F)
    val BACKGROUND_DARK = Color(0xFF0D1117)
    val BACKGROUND_SURFACE = Color(0xFF1E2130)
    val BACKGROUND_CARD = Color(0xFF2A2E36)
    val TEXT_PRIMARY = Color(0xFFE5E5E5)
    val TEXT_SECONDARY = Color(0xFF8B949E)
    val TEXT_MUTED = Color(0xFF5C6370)

    val darkColorScheme = darkColorScheme(
        primary = ACCENT_CYAN,
        primaryContainer = ACCENT_BLUE,
        secondary = ACCENT_PURPLE,
        secondaryContainer = ACCENT_ORANGE,
        background = BACKGROUND_DARK,
        surface = BACKGROUND_SURFACE,
        error = ACCENT_ORANGE,
        onPrimary = Color.Black,
        onSecondary = Color.Black,
        onBackground = TEXT_PRIMARY,
        onSurface = TEXT_PRIMARY,
        onError = Color.Black,
    )

    val lightColorScheme = lightColorScheme(
        primary = ACCENT_CYAN,
        primaryContainer = ACCENT_BLUE,
        secondary = ACCENT_PURPLE,
        secondaryContainer = ACCENT_ORANGE,
        background = Color.White,
        surface = Color.LightGray,
        error = ACCENT_ORANGE,
        onPrimary = Color.Black,
        onSecondary = Color.Black,
        onBackground = Color.Black,
        onSurface = Color.Black,
        onError = Color.Black,
    )
}

@Composable
fun JarvisMaterialTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) JarvisTheme.darkColorScheme else JarvisTheme.lightColorScheme,
        content = content,
    )
}

enum class OrbSize { SMALL, MEDIUM, LARGE }
enum class OrbMode { MODE_A, MODE_B }
enum class OrbState { IDLE, LISTENING, PROCESSING, THINKING, SPEAKING, OFFLINE, ERROR }