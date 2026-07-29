package com.LvKNnT.thecodecup.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Brand palette for The Code Cup — matched to the Figma "Ordinary Coffee House" design system.
// The design uses only two navy shades + white/light-gray; there is no separate accent hue.
val CoffeeInk = Color(0xFF001833)        // raw headings/body ink (Figma "Bardil/Black/1"), light theme only
val CoffeeNavy = Color(0xFF324A59)       // card/button/loyalty-card/bottom-nav-pill fill
val CoffeeNavyDark = Color(0xFF243746)   // darker navy, unfilled loyalty-stamp dots
val CoffeeNavyLight = Color(0xFF3E5A70)  // lighter navy, dark-theme primary + gradients
val CoffeeNavyMuted = Color(0xFFD8D8D8)  // secondary text ON navy backgrounds

val CoffeeCardWhite = Color.White
val CoffeeSurfaceTint = Color(0xFFF7F8FB) // tinted tiles: product grid, cart rows, stat cards
val CoffeeCream = Color(0xFFF7F3EE)       // Onboarding background only (no Figma equivalent)

val CoffeeTextPrimary = CoffeeInk
val CoffeeTextSecondary = CoffeeInk.copy(alpha = 0.55f)
val CoffeeDivider = Color(0xFFF4F5F7)
val CoffeeSwipeDeleteBg = Color(0xFFFFE5E5)

val CoffeeError = Color(0xFFC0392B)
val CoffeeSuccess = Color(0xFF3E8E5A)

// Theme-aware text colors: resolve to the active color scheme so dark mode stays legible. Used as
// drop-in replacements for the old hardcoded navy ink — same look in light, white/gray in dark.
val CoffeeNavyText: Color
    @Composable @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.onSurface

val CoffeeCaption: Color
    @Composable @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.onSurfaceVariant

val CoffeeAccentDark = Color(0xFF9FC0D8) // light steel-blue accent for icons/emphasis in dark mode

/** Navy accent for icons/emphasis drawn on surfaces — lightened in dark mode so it stays visible. */
val CoffeeAccent: Color
    @Composable @ReadOnlyComposable
    get() = if (MaterialTheme.colorScheme.onSurface.luminance() > 0.5f) CoffeeAccentDark else CoffeeNavy

// Coffee-type tint colors, used for placeholder cup art per product
val CoffeeTintAmericano = Color(0xFF6F4E37)
val CoffeeTintCappuccino = Color(0xFFC8A27A)
val CoffeeTintMocha = Color(0xFF7B4B32)
val CoffeeTintFlatWhite = Color(0xFFD9C3A6)
val CoffeeTintLatte = Color(0xFFB98E5D)
val CoffeeTintGreenTea = Color(0xFF7C9473)

val DarkSurface = Color(0xFF10181F)
val DarkSurfaceVariant = Color(0xFF1C2A35)
