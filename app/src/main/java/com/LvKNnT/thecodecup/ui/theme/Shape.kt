package com.LvKNnT.thecodecup.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Radii matched to the Figma design system's measured corner values.
val CoffeeShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),      // small badges/pills
    small = RoundedCornerShape(12.dp),           // header stat cards, loyalty card
    medium = RoundedCornerShape(16.dp),          // product tiles, cart rows, list cards
    large = RoundedCornerShape(20.dp),           // bottom-nav pill, larger panels
    extraLarge = RoundedCornerShape(percent = 50) // full stadium pill — primary CTA buttons
)
