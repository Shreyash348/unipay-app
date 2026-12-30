package com.example.unipay.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4FACFE),
    secondary = Color(0xFF00F2FE),
    tertiary = Color(0xFF34A853),
    background = Color(0xFF000428),
    surface = Color(0xFF001F3F),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF004E92),
    secondary = Color(0xFF00F2FE),
    tertiary = Color(0xFF188038),
    background = Color(0xFFF0F8FF),
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = Color(0xFF000428),
    onSurface = Color(0xFF000428)
)

object UniPayGradients {
    val MainGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF000428),
            Color(0xFF004E92)
        )
    )
    
    val ButtonGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF00F2FE),
            Color(0xFF4FACFE)
        )
    )
}

@Composable
fun UniPayTheme(
    darkTheme: Boolean = true, // Force dark theme for the modern look requested
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
