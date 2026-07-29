package com.LvKNnT.thecodecup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.data.model.CoffeeCatalog
import com.LvKNnT.thecodecup.ui.components.CoffeePhoto
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyText
import com.LvKNnT.thecodecup.ui.theme.CoffeeSuccess

/** Celebration shown after a points redemption — the drink is already logged to rewards history. */
@Composable
fun CongratulationScreen(coffeeId: String, onDone: () -> Unit) {
    val coffee = CoffeeCatalog.find(coffeeId)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(140.dp)
                .background(CoffeeSuccess.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (coffee != null) {
                CoffeePhoto(coffee = coffee, size = 96.dp)
            } else {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CoffeeSuccess, modifier = Modifier.size(72.dp))
            }
        }

        Icon(
            Icons.Filled.EmojiEvents,
            contentDescription = null,
            tint = CoffeeSuccess,
            modifier = Modifier.padding(top = 20.dp).size(28.dp)
        )
        Text(
            text = stringResource(R.string.congrats_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = CoffeeNavyText,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = stringResource(R.string.congrats_redeemed, coffee?.name ?: ""),
            style = MaterialTheme.typography.bodyLarge,
            color = CoffeeNavyText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = stringResource(R.string.congrats_collected),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )

        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoffeeNavy),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Text(stringResource(R.string.congrats_done), color = Color.White)
        }
    }
}
