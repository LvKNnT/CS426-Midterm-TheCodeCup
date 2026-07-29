package com.LvKNnT.thecodecup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RemoveShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.LvKNnT.thecodecup.data.model.CartItem
import com.LvKNnT.thecodecup.data.model.Coffee
import com.LvKNnT.thecodecup.data.model.CoffeeCatalog
import com.LvKNnT.thecodecup.ui.components.CoffeePhoto
import com.LvKNnT.thecodecup.ui.components.EmptyState
import com.LvKNnT.thecodecup.ui.components.SwipeToRevealRow
import com.LvKNnT.thecodecup.ui.theme.CoffeeCaption
import com.LvKNnT.thecodecup.ui.theme.CoffeeError
import com.LvKNnT.thecodecup.ui.theme.CoffeeAccent
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyText
import com.LvKNnT.thecodecup.ui.theme.CoffeeSuccess
import com.LvKNnT.thecodecup.ui.theme.CoffeeSwipeDeleteBg
import com.LvKNnT.thecodecup.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onMessage: (String) -> Unit = {},
    onCheckout: () -> Unit
) {
    val cartItems by viewModel.cart.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val total = cartItems.sumOf { it.totalPrice }
    val pointsToEarn = (total * viewModel.pointsPerDollar).toInt()
    var showCheckoutSheet by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.my_cart)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_left), contentDescription = stringResource(R.string.back))
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(stringResource(R.string.total_price), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "$%.2f".format(total),
                        style = MaterialTheme.typography.titleLarge,
                        color = CoffeeNavyText
                    )
                    if (pointsToEarn > 0) {
                        Text(
                            stringResource(R.string.points_to_earn, pointsToEarn),
                            style = MaterialTheme.typography.labelSmall,
                            color = CoffeeSuccess
                        )
                    }
                }
                Button(
                    onClick = { showCheckoutSheet = true },
                    enabled = cartItems.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = CoffeeNavy),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Icon(painterResource(R.drawable.ic_buy), contentDescription = null, tint = Color.White)
                    Text(" " + stringResource(R.string.checkout), modifier = Modifier.padding(start = 4.dp))
                }
            }
        }
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.RemoveShoppingCart,
                title = stringResource(R.string.cart_empty_title),
                subtitle = stringResource(R.string.cart_empty_sub),
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems, key = { it.id }) { item ->
                    val removedMessage = stringResource(R.string.removed_from_cart, item.coffeeName)
                    SwipeToRevealRow(
                        onAction = {
                            viewModel.removeCartItem(item.id)
                            onMessage(removedMessage)
                        },
                        background = CoffeeSwipeDeleteBg,
                        icon = {
                            Icon(painterResource(R.drawable.ic_delete), contentDescription = stringResource(R.string.remove), tint = CoffeeError)
                        }
                    ) {
                        CartRow(
                            item = item,
                            coffee = CoffeeCatalog.find(item.coffeeId),
                            onIncrease = { viewModel.updateCartItemQuantity(item.id, item.quantity + 1) },
                            onDecrease = { viewModel.updateCartItemQuantity(item.id, item.quantity - 1) }
                        )
                    }
                }
            }
        }
    }

    if (showCheckoutSheet) {
        CheckoutSheet(
            savedAddress = profile.address,
            onDismiss = { showCheckoutSheet = false },
            onConfirm = { address ->
                showCheckoutSheet = false
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.checkout(address)
                onCheckout()
            }
        )
    }
}

@Composable
private fun CartRow(
    item: CartItem,
    coffee: Coffee?,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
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
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
            ) {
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
                Text(
                    item.customizationSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = CoffeeCaption
                )
                if (item.note.isNotBlank()) {
                    Text(
                        stringResource(R.string.note_prefix) + ": " + item.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = CoffeeAccent
                    )
                }
                // Free items are fixed at quantity 1 — no stepper.
                if (!item.redeemed) {
                    QtyStepper(quantity = item.quantity, onIncrease = onIncrease, onDecrease = onDecrease)
                }
            }
            Text(
                if (item.redeemed) stringResource(R.string.free) else "$%.2f".format(item.totalPrice),
                style = MaterialTheme.typography.bodyLarge,
                color = if (item.redeemed) CoffeeSuccess else CoffeeNavyText
            )
        }
    }
}

@Composable
private fun QtyStepper(quantity: Int, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 6.dp)
    ) {
        StepButton(Icons.Filled.Remove, stringResource(R.string.decrease_qty), onDecrease, enabled = quantity > 1)
        Text(
            "$quantity",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = CoffeeNavyText,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        StepButton(Icons.Filled.Add, stringResource(R.string.increase_qty), onIncrease, enabled = true)
    }
}

@Composable
private fun StepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .background(CoffeeNavy.copy(alpha = if (enabled) 0.10f else 0.04f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(28.dp)) {
            Icon(
                icon,
                contentDescription = contentDescription,
                tint = if (enabled) CoffeeNavy else CoffeeNavy.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CheckoutSheet(
    savedAddress: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var useSaved by remember { mutableStateOf(true) }
    var otherAddress by remember { mutableStateOf("") }
    val canPlace = useSaved || otherAddress.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        // Override the theme's extraLarge (a 50% stadium pill used for CTA buttons), which the
        // sheet uses as its default shape and would otherwise clip the content into a giant arc.
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp).padding(top = 8.dp, bottom = 32.dp)) {
            Text(stringResource(R.string.checkout_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.delivery_to),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
            AddressOption(
                selected = useSaved,
                title = stringResource(R.string.use_saved_address),
                subtitle = savedAddress,
                onClick = { useSaved = true }
            )
            AddressOption(
                selected = !useSaved,
                title = stringResource(R.string.use_other_address),
                subtitle = null,
                onClick = { useSaved = false }
            )
            if (!useSaved) {
                OutlinedTextField(
                    value = otherAddress,
                    onValueChange = { otherAddress = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    placeholder = { Text(stringResource(R.string.address_hint)) }
                )
            }
            Button(
                onClick = { onConfirm(if (useSaved) savedAddress else otherAddress) },
                enabled = canPlace,
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoffeeNavy),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text(stringResource(R.string.place_order))
            }
        }
    }
}

@Composable
private fun AddressOption(selected: Boolean, title: String, subtitle: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Column(modifier = Modifier.padding(start = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = CoffeeNavyText)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
