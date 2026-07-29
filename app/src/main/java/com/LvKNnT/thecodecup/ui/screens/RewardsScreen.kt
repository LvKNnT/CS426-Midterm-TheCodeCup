package com.LvKNnT.thecodecup.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.data.model.RewardHistoryEntry
import com.LvKNnT.thecodecup.ui.components.LoyaltyCardView
import com.LvKNnT.thecodecup.ui.theme.CoffeeError
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyLight
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyMuted
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyText
import com.LvKNnT.thecodecup.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsScreen(
    viewModel: AppViewModel,
    onRedeemClick: () -> Unit,
    onLoyaltyClick: () -> Unit,
    onMessage: (String) -> Unit = {}
) {
    val rewards by viewModel.rewards.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.rewards)) }) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                LoyaltyCardView(
                    stamps = rewards.stamps,
                    onClick = onLoyaltyClick
                )
            }
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(Brush.linearGradient(listOf(CoffeeNavy, CoffeeNavyLight)))
                        .padding(20.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_coffee_bean),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 20.dp, y = 20.dp)
                            .size(56.dp)
                    )
                    Column {
                        Text(stringResource(R.string.my_points), color = CoffeeNavyMuted)
                        Text(
                            "${rewards.totalPoints}",
                            color = CoffeeNavyMuted,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(28.dp))
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(Color.White.copy(alpha = 0.14f), MaterialTheme.shapes.extraLarge)
                            .clickable(onClick = onRedeemClick)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Redeem, contentDescription = null, tint = CoffeeNavyMuted, modifier = Modifier.size(16.dp))
                        Text(stringResource(R.string.redeem_drinks), color = CoffeeNavyMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(start = 6.dp))
                    }
                }
            }
            item {
                Text(
                    stringResource(R.string.history_rewards),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (rewards.history.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.rewards_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(rewards.history, key = { it.id }) { entry ->
                    RewardHistoryRow(entry)
                }
            }
        }
    }
}

@Composable
private fun RewardHistoryRow(entry: RewardHistoryEntry) {
    val dateFormat = remember { SimpleDateFormat("dd MMM | hh:mm a", Locale.getDefault()) }
    val expandable = entry.lines.size > 1
    var expanded by rememberSaveable(entry.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            .then(if (expandable) Modifier.clickable { expanded = !expanded } else Modifier)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val accent = if (entry.redeemed) CoffeeError else CoffeeNavy
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(accent.copy(alpha = 0.10f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (entry.redeemed) Icons.Filled.Redeem else Icons.Filled.LocalCafe,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = if (expandable) {
                            stringResource(R.string.order_summary_more, entry.coffeeName, entry.lines.size - 1)
                        } else {
                            entry.coffeeName
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = CoffeeNavyText
                    )
                    val subtitle = when {
                        entry.redeemed && entry.customization.isNotBlank() -> entry.customization
                        entry.redeemed -> stringResource(R.string.redeemed_label)
                        else -> dateFormat.format(entry.timestamp)
                    }
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (entry.redeemed) "-${entry.points} Pts" else stringResource(R.string.pts_earned_suffix, entry.points),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (entry.redeemed) CoffeeError else CoffeeNavyText
                )
                if (expandable) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        if (expandable && expanded) {
            Column(modifier = Modifier.padding(top = 10.dp, start = 50.dp)) {
                entry.lines.forEach { line ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (line.quantity > 1) "${line.coffeeName} ×${line.quantity}" else line.coffeeName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.pts_earned_suffix, line.points),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
