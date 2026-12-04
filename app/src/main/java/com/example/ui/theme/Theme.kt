package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RoyalIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7E0FA),
    onPrimaryContainer = DeepIndigo,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEBC2),
    onSecondaryContainer = Color(0xFF3E2600),
    tertiary = LudoRed,
    onTertiary = Color.White,
    background = WarmParchment,
    onBackground = TextDark,
    surface = WarmCreamSurface,
    onSurface = TextDark,
    surfaceVariant = WarmElevatedSurface,
    onSurfaceVariant = TextMuted,
    outline = WarmBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = DeepIndigo,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = TextLight,
    secondary = Color(0xFFFFCC5C),
    onSecondary = DeepIndigo,
    secondaryContainer = Color(0xFF4A3400),
    onSecondaryContainer = Color(0xFFFFEBC2),
    tertiary = LudoRed,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = TextLight,
    surface = DarkSurface,
    onSurface = TextLight,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextMutedLight,
    outline = DarkBorder
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LudoBanglaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
