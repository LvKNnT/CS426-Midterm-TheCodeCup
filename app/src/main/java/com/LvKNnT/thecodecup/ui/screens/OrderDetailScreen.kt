package com.LvKNnT.thecodecup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.data.model.CartItem
import com.LvKNnT.thecodecup.data.model.CoffeeCatalog
import com.LvKNnT.thecodecup.ui.components.CoffeePhoto
import com.LvKNnT.thecodecup.ui.theme.CoffeeAccent
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyText
import com.LvKNnT.thecodecup.ui.theme.CoffeeSuccess
import com.LvKNnT.thecodecup.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderId: String,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onReordered: () -> Unit
) {
    val orders by viewModel.orders.collectAsState()
    val order = orders.find { it.id == orderId }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy  ·  hh:mm a", Locale.getDefault()) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.order_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_left), contentDescription = stringResource(R.string.back))
                    }
                }
            )
        },
        bottomBar = {
            if (order != null) {
                Row(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Button(
                        onClick = {
                            viewModel.reorder(order)
                            onReordered()
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoffeeNavy),
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Icon(Icons.Filled.Replay, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("  " + stringResource(R.string.reorder))
                    }
                }
            }
        }
    ) { innerPadding ->
        if (order == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(stringResource(R.string.order_not_found), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(dateFormat.format(order.timestamp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Text(
                stringResource(R.string.items),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = CoffeeNavyText,
                modifier = Modifier.padding(top = 20.dp, bottom = 8.dp)
            )
            order.items.forEach { item -> OrderLineRow(item) }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            SummaryRow(stringResource(R.string.subtotal), "$%.2f".format(order.total))
            SummaryRow(
                stringResource(R.string.points_earned),
                stringResource(R.string.pts_earned_suffix, order.pointsEarned),
                valueColor = CoffeeSuccess
            )

            Text(
                stringResource(R.string.address),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 20.dp)
            )
            Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(R.drawable.ic_location),
                    contentDescription = null,
                    tint = CoffeeAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(order.address, style = MaterialTheme.typography.bodyMedium, color = CoffeeNavyText, modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun OrderLineRow(item: CartItem) {
    val coffee = CoffeeCatalog.find(item.coffeeId)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoffeePhoto(coffee = coffee, size = 44.dp)
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.coffeeName, style = MaterialTheme.typography.bodyLarge, color = CoffeeNavyText)
                if (item.redeemed) {
                    Text(
                        "  " + stringResource(R.string.free),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CoffeeSuccess
                    )
                }
            }
            Text(item.customizationSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            item.ice?.let {
                Text(it.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (item.note.isNotBlank()) {
                Text(
                    stringResource(R.string.note_prefix) + ": " + item.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = CoffeeAccent
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("$%.2f".format(item.totalPrice), style = MaterialTheme.typography.bodyLarge, color = CoffeeNavyText)
            Text(stringResource(R.string.qty_prefix) + " ${item.quantity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color = CoffeeNavyText) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}
