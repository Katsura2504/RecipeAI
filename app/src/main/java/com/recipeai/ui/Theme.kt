package com.recipeai.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val OrangeRed = Color(0xFFFF6B35)
private val DeepBrown = Color(0xFF3E1F00)
private val WarmCream = Color(0xFFFFF8F0)
private val GoldenYellow = Color(0xFFFFB347)

private val LightColorScheme = lightColorScheme(
    primary = OrangeRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCC),
    onPrimaryContainer = DeepBrown,
    secondary = GoldenYellow,
    onSecondary = DeepBrown,
    secondaryContainer = Color(0xFFFFEBCC),
    onSecondaryContainer = DeepBrown,
    background = WarmCream,
    surface = WarmCream,
    onBackground = Color(0xFF1A1A1A),
    onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFF5EDE6),
    error = Color(0xFFB00020)
)

@Composable
fun RecipeAITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        content = content
    )
}
