package com.LvKNnT.thecodecup.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.data.model.Coffee
import com.LvKNnT.thecodecup.data.model.CoffeeCatalog
import com.LvKNnT.thecodecup.ui.components.CoffeePhoto
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyMuted
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyText
import com.LvKNnT.thecodecup.ui.theme.CoffeeSuccess
import com.LvKNnT.thecodecup.viewmodel.AppViewModel

private const val MAX_STAMPS = 8

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoyaltyDetailScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onCustomize: (String) -> Unit
) {
    val rewards by viewModel.rewards.collectAsState()
    val isFull = rewards.stamps >= MAX_STAMPS
    var selected by remember { mutableStateOf<Coffee?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.loyalty_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_left), contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CoffeeNavy, MaterialTheme.shapes.medium)
                        .padding(20.dp)
                ) {
                    Text(stringResource(R.string.loyalty_card), color = CoffeeNavyMuted, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        stringResource(R.string.loyalty_subtitle),
                        color = CoffeeNavyMuted.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    // 4x2 stamp grid.
                    Column(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        repeat(2) { rowIndex ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                repeat(4) { colIndex ->
                                    val index = rowIndex * 4 + colIndex
                                    Image(
                                        painter = painterResource(
                                            if (index < rewards.stamps) R.drawable.ic_stamp_filled else R.drawable.ic_stamp_unfilled
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatTile(
                        value = "${rewards.stamps}",
                        label = stringResource(R.string.earned_label),
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    StatTile(
                        value = "${(MAX_STAMPS - rewards.stamps).coerceAtLeast(0)}",
                        label = stringResource(R.string.to_go_label),
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                    StatTile(
                        value = "${rewards.totalPoints}",
                        label = stringResource(R.string.loyalty_total_points),
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }

            if (isFull) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CoffeeSuccess.copy(alpha = 0.12f), MaterialTheme.shapes.medium)
                            .padding(16.dp)
                    ) {
                        Text(
                            stringResource(R.string.loyalty_congrats_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CoffeeSuccess
                        )
                        Text(
                            stringResource(R.string.loyalty_congrats_sub),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoffeeNavyText,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                item {
                    Text(
                        stringResource(R.string.choose_free_coffee),
                        style = MaterialTheme.typography.titleMedium,
                        color = CoffeeNavyText
                    )
                }
                items(CoffeeCatalog.items, key = { it.id }) { coffee ->
                    CoffeePickRow(
                        coffee = coffee,
                        selected = selected?.id == coffee.id,
                        onClick = { selected = coffee }
                    )
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { selected?.let { onCustomize(it.id) } },
                        enabled = selected != null,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoffeeNavy),
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Text(stringResource(R.string.redeem_free_coffee))
                    }
                }
            } else {
                item {
                    Text(
                        stringResource(R.string.loyalty_keep_going, MAX_STAMPS - rewards.stamps),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = CoffeeNavyText,
            maxLines = 1
        )
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun CoffeePickRow(coffee: Coffee, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (selected) CoffeeNavy.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.shapes.medium
            )
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) CoffeeNavy else Color.Transparent,
                shape = MaterialTheme.shapes.medium
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoffeePhoto(coffee = coffee, size = 44.dp)
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(coffee.name, style = MaterialTheme.typography.bodyLarge, color = CoffeeNavyText)
            Text(coffee.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(if (selected) CoffeeNavy else Color.Transparent, CircleShape)
                .border(2.dp, if (selected) CoffeeNavy else CoffeeNavyMuted, CircleShape)
        )
    }
}
