package com.LvKNnT.thecodecup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.data.model.CoffeeCatalog
import com.LvKNnT.thecodecup.data.model.Order
import com.LvKNnT.thecodecup.data.model.OrderStatus
import com.LvKNnT.thecodecup.ui.components.CoffeePhoto
import com.LvKNnT.thecodecup.ui.components.EmptyState
import com.LvKNnT.thecodecup.ui.components.SwipeToRevealRow
import com.LvKNnT.thecodecup.ui.theme.CoffeeAccent
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyMuted
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyText
import com.LvKNnT.thecodecup.ui.theme.CoffeeSuccess
import com.LvKNnT.thecodecup.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyOrdersScreen(
    viewModel: AppViewModel,
    onMessage: (String) -> Unit = {},
    onOrderClick: (String) -> Unit = {}
) {
    val orders by viewModel.orders.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current

    val ongoing = orders.filter { it.status == OrderStatus.ONGOING }.sortedByDescending { it.timestamp }
    val history = orders.filter { it.status == OrderStatus.HISTORY }.sortedByDescending { it.timestamp }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.my_orders)) }) }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = CoffeeNavyText,
                indicator = { tabPositions ->
                    Box(
                        modifier = Modifier
                            .tabIndicatorOffset(tabPositions[selectedTab])
                            .padding(horizontal = 28.dp)
                            .height(3.dp)
                            .background(CoffeeNavy, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    )
                },
                divider = {}
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(stringResource(R.string.tab_ongoing), style = MaterialTheme.typography.bodyLarge) },
                    selectedContentColor = CoffeeNavyText,
                    unselectedContentColor = CoffeeNavyMuted
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(stringResource(R.string.tab_history), style = MaterialTheme.typography.bodyLarge) },
                    selectedContentColor = CoffeeNavyText,
                    unselectedContentColor = CoffeeNavyMuted
                )
            }

            val listToShow = if (selectedTab == 0) ongoing else history

            if (listToShow.isEmpty()) {
                EmptyState(
                    icon = if (selectedTab == 0) Icons.Filled.ReceiptLong else Icons.Filled.History,
                    title = if (selectedTab == 0) stringResource(R.string.no_ongoing) else stringResource(R.string.no_history),
                    subtitle = if (selectedTab == 0) stringResource(R.string.no_ongoing_sub) else stringResource(R.string.no_history_sub)
                )
            } else {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(listToShow, key = { it.id }) { order ->
                        val receivedMessage = stringResource(R.string.order_received, order.pointsEarned)
                        val addedMessage = stringResource(R.string.added_to_cart)
                        OrderRow(
                            order = order,
                            onClick = { onOrderClick(order.id) },
                            onComplete = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.completeOrder(order.id)
                                onMessage(receivedMessage)
                            },
                            onReorder = {
                                viewModel.reorder(order)
                                onMessage(addedMessage)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderRow(
    order: Order,
    onClick: () -> Unit,
    onComplete: () -> Unit,
    onReorder: () -> Unit
) {
    val isOngoing = order.status == OrderStatus.ONGOING
    if (isOngoing) {
        // Swipe the ongoing card left to reveal a green confirm button, then tap it to mark received.
        SwipeToRevealRow(
            onAction = onComplete,
            background = CoffeeSuccess.copy(alpha = 0.18f),
            icon = {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = stringResource(R.string.mark_received),
                    tint = CoffeeSuccess
                )
            }
        ) {
            OrderCard(order = order, onClick = onClick, onReorder = onReorder)
        }
    } else {
        OrderCard(order = order, onClick = onClick, onReorder = onReorder)
    }
}

@Composable
private fun OrderCard(
    order: Order,
    onClick: () -> Unit,
    onReorder: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM | hh:mm a", Locale.getDefault()) }
    val firstItem = order.items.firstOrNull()
    val coffee = firstItem?.let { CoffeeCatalog.find(it.coffeeId) }
    val isOngoing = order.status == OrderStatus.ONGOING

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    dateFormat.format(order.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusBadge(isOngoing = isOngoing)
            }
            Row(modifier = Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                CoffeePhoto(coffee = coffee, size = 32.dp)
                Text(
                    text = if (order.items.size > 1) {
                        stringResource(R.string.order_summary_more, firstItem?.coffeeName ?: "", order.items.size - 1)
                    } else {
                        firstItem?.coffeeName ?: ""
                    },
                    modifier = Modifier.padding(start = 10.dp).weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = CoffeeNavyText
                )
                Text("$%.2f".format(order.total), style = MaterialTheme.typography.bodyLarge, color = CoffeeNavyText)
            }
            Row(modifier = Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(R.drawable.ic_location),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 6.dp).size(16.dp)
                )
                Text(
                    order.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
            // Ongoing → swipe the card left to reveal the confirm button; History → a Reorder action.
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isOngoing) {
                    Text(
                        stringResource(R.string.swipe_to_confirm),
                        style = MaterialTheme.typography.labelSmall,
                        color = CoffeeSuccess,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    TextButton(onClick = onReorder) {
                        Icon(Icons.Filled.Replay, contentDescription = null, tint = CoffeeAccent, modifier = Modifier.size(18.dp))
                        Text("  " + stringResource(R.string.reorder), color = CoffeeAccent)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(isOngoing: Boolean) {
    val color = if (isOngoing) CoffeeNavy else CoffeeSuccess
    Text(
        text = if (isOngoing) stringResource(R.string.status_ongoing) else stringResource(R.string.status_completed),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
