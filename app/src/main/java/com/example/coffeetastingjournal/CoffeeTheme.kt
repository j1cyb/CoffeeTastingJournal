package com.example.coffeetastingjournal

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CoffeeColors = lightColorScheme(
    primary = Color(0xFF6F4E37),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEBD9C8),
    onPrimaryContainer = Color(0xFF3B2416),
    secondary = Color(0xFF8D6E63),
    background = Color(0xFFFFF8F0),
    onBackground = Color(0xFF2B1B12),
    surface = Color(0xFFFFF8F0),
    onSurface = Color(0xFF2B1B12),
    surfaceVariant = Color(0xFFF3E5D8),
    error = Color(0xFFB3261E)
)

@Composable
fun CoffeeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CoffeeColors, content = content)
}