package com.yesmin.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val YesminPurple = Color(0xFF9B6BFF)
val YesminBlue = Color(0xFF4D7CFF)
val YesminCyan = Color(0xFF22D3EE)
val YesminBg = Color(0xFF0A0B14)
val YesminSurface = Color(0xFF14162A)

private val DarkScheme = darkColorScheme(
    primary = YesminCyan,
    secondary = YesminPurple,
    tertiary = YesminBlue,
    background = YesminBg,
    surface = YesminSurface,
    onBackground = Color(0xFFE8EAF6),
    onSurface = Color(0xFFE8EAF6)
)

@Composable
fun YesminTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkScheme, content = content)
}
