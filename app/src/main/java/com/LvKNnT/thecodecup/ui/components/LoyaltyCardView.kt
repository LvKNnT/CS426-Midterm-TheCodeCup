package com.LvKNnT.thecodecup.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyMuted

@Composable
fun LoyaltyCardView(
    stamps: Int,
    modifier: Modifier = Modifier,
    maxStamps: Int = 8,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CoffeeNavy, MaterialTheme.shapes.small)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.loyalty_card), color = CoffeeNavyMuted, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Normal)
            Text(stringResource(R.string.loyalty_progress, stamps, maxStamps), color = CoffeeNavyMuted, fontWeight = FontWeight.Bold)
        }
        // All stamps share one white panel — matching Figma exactly (not per-stamp circles).
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .background(Color.White, MaterialTheme.shapes.small)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            repeat(maxStamps) { index ->
                val filled = index < stamps
                Image(
                    painter = painterResource(if (filled) R.drawable.ic_stamp_filled else R.drawable.ic_stamp_unfilled),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        if (onClick != null) {
            Text(
                text = if (stamps >= maxStamps) stringResource(R.string.loyalty_ready_hint) else stringResource(R.string.loyalty_view_hint),
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}
