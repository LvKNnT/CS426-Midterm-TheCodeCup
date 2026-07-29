package com.LvKNnT.thecodecup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.data.model.CoffeeCatalog
import com.LvKNnT.thecodecup.data.model.RedeemableCatalog
import com.LvKNnT.thecodecup.data.model.RedeemableReward
import com.LvKNnT.thecodecup.ui.components.CoffeePhoto
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyText
import com.LvKNnT.thecodecup.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RedeemScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onCustomize: (String) -> Unit
) {
    val rewards by viewModel.rewards.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.redeem)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_left), contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CoffeeNavy.copy(alpha = 0.08f), MaterialTheme.shapes.medium)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.available_points), style = MaterialTheme.typography.bodyLarge, color = CoffeeNavyText)
                    Text("${rewards.totalPoints}", style = MaterialTheme.typography.bodyLarge, color = CoffeeNavyText)
                }
            }
            items(RedeemableCatalog.items, key = { it.coffeeId }) { reward ->
                RedeemRow(
                    reward = reward,
                    currentPoints = rewards.totalPoints,
                    onRedeem = { onCustomize(reward.coffeeId) }
                )
            }
        }
    }
}

@Composable
private fun RedeemRow(reward: RedeemableReward, currentPoints: Int, onRedeem: () -> Unit) {
    val coffee = CoffeeCatalog.find(reward.coffeeId) ?: return
    val affordable = currentPoints >= reward.pointsCost

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoffeePhoto(coffee = coffee, size = 48.dp)
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
            ) {
                Text(coffee.name, style = MaterialTheme.typography.bodyLarge, color = CoffeeNavyText)
                Text(
                    stringResource(R.string.valid_until_redeemed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onRedeem,
                enabled = affordable,
                colors = ButtonDefaults.buttonColors(containerColor = CoffeeNavy),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text(stringResource(R.string.pts_cost, reward.pointsCost))
            }
        }
    }
}
