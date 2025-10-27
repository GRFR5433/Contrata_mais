package com.example.contrata.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Cores principais
val Blue = Color(0xFF0D47A1)
val White = Color(0xFFFFFFFF)
val Orange = Color(0xFFFF9800)
val LightBlue = Color(0xFFE3F2FD)
val MediumBlue = Color(0xFF90CAF9)
val Gray = Color(0xFF757575)
val Red = Color(0xFFD32F2F)

// Light theme
private val LightColors = lightColorScheme(
    primary = Blue,
    onPrimary = White,
    secondary = Orange,
    onSecondary = White,
    background = LightBlue,
    onBackground = Blue,
    surface = White,
    onSurface = Blue,
    error = Red,
    onError = White
)

@Composable
fun ContrataTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography(),
        content = content
    )
}
