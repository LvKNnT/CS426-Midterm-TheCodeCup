package com.LvKNnT.thecodecup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.LvKNnT.thecodecup.data.model.Coffee

/** Vector placeholder art for a coffee product, tinted per drink — used when no real photo exists. */
@Composable
fun CoffeeArt(tint: Color, modifier: Modifier = Modifier, size: Dp = 64.dp) {
    Box(
        modifier = modifier
            .size(size)
            .background(tint.copy(alpha = 0.18f), RoundedCornerShape(size / 4)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.LocalCafe,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.55f)
        )
    }
}

/** The real Figma product photo when one exists for this coffee, else the tinted [CoffeeArt] vector fallback. */
@Composable
fun CoffeePhoto(coffee: Coffee?, modifier: Modifier = Modifier, size: Dp = 64.dp) {
    val photoRes = coffee?.photoRes
    if (photoRes != null) {
        AsyncImage(
            model = photoRes,
            contentDescription = coffee.name,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .background(coffee.tint.copy(alpha = 0.12f), CircleShape)
                .clip(CircleShape)
        )
    } else {
        CoffeeArt(tint = coffee?.tint ?: Color.Gray, modifier = modifier, size = size)
    }
}
