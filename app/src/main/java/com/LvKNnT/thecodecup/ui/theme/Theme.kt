package com.LvKNnT.thecodecup.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CoffeeNavyLight,
    onPrimary = Color.White,
    secondary = CoffeeNavyLight,
    onSecondary = Color.White,
    tertiary = CoffeeNavyLight,
    background = DarkSurface,
    onBackground = Color.White,
    surface = DarkSurfaceVariant,
    onSurface = Color.White,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFC7CDD3),
    error = CoffeeError
)

// background/surface stay white (Figma's page bg + top bars/bottom-nav are all plain white);
// surfaceVariant carries the tinted #F7F8FB tiles (product grid, cart rows, stat cards).
private val LightColorScheme = lightColorScheme(
    primary = CoffeeNavy,
    onPrimary = Color.White,
    secondary = CoffeeNavy,
    onSecondary = Color.White,
    tertiary = CoffeeNavy,
    background = Color.White,
    onBackground = CoffeeTextPrimary,
    surface = CoffeeCardWhite,
    onSurface = CoffeeTextPrimary,
    surfaceVariant = CoffeeSurfaceTint,
    onSurfaceVariant = CoffeeTextSecondary,
    outline = CoffeeDivider,
    error = CoffeeError
)

@Composable
fun TheCodeCupTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = CoffeeShapes,
        content = content
    )
}
