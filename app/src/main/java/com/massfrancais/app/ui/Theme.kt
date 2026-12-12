package com.massfrancais.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BluePrimary = Color(0xFF1E4FD8)
val BlueDark = Color(0xFF12337F)
val RedAccent = Color(0xFFE53935)
val GoldStar = Color(0xFFF5B301)
val CorrectGreen = Color(0xFF2E7D32)
val WrongRed = Color(0xFFC62828)

private val LightColors = lightColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    secondary = RedAccent,
    onSecondary = Color.White,
    tertiary = GoldStar,
    background = Color(0xFFF7F8FC),
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9DB4F5),
    onPrimary = Color(0xFF0A1A44),
    secondary = Color(0xFFFF8A80),
    onSecondary = Color(0xFF3B0A07),
    tertiary = GoldStar
)

@Composable
fun MassFrancaisTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
