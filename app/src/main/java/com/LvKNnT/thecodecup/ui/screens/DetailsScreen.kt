package com.LvKNnT.thecodecup.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.LvKNnT.thecodecup.data.model.CoffeeCatalog
import com.LvKNnT.thecodecup.data.model.CupSize
import com.LvKNnT.thecodecup.data.model.IceLevel
import com.LvKNnT.thecodecup.data.model.PrepStyle
import com.LvKNnT.thecodecup.data.model.ShotType
import com.LvKNnT.thecodecup.ui.components.CoffeePhoto
import com.LvKNnT.thecodecup.ui.components.IceGlyph
import com.LvKNnT.thecodecup.ui.components.IconOptionRow
import com.LvKNnT.thecodecup.ui.components.SizeGlyph
import com.LvKNnT.thecodecup.ui.components.StyleGlyph
import com.LvKNnT.thecodecup.ui.theme.CoffeeDivider
import com.LvKNnT.thecodecup.ui.theme.CoffeeAccent
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyMuted
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyText
import com.LvKNnT.thecodecup.ui.theme.CoffeeSuccess
import com.LvKNnT.thecodecup.viewmodel.AppViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    coffeeId: String,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onAddedToCart: () -> Unit,
    redeem: Boolean = false,
    pointsRedeem: Boolean = false,
    onRedeemedPoints: (String) -> Unit = {}
) {
    val coffee = CoffeeCatalog.find(coffeeId) ?: return
    // Both redemption modes yield a $0 drink and lock quantity to 1; only the destination differs
    // (redeem = free loyalty coffee → cart, pointsRedeem = spend points → rewards history + congrats).
    val isFree = redeem || pointsRedeem

    var shot by rememberSaveable { mutableStateOf(ShotType.SINGLE) }
    var style by rememberSaveable { mutableStateOf(PrepStyle.HOT) }
    var size by rememberSaveable { mutableStateOf(CupSize.SMALL) }
    var ice by rememberSaveable { mutableStateOf<IceLevel?>(null) }
    var quantity by rememberSaveable { mutableIntStateOf(1) }
    var note by rememberSaveable { mutableStateOf("") }
    var showCartPreview by rememberSaveable { mutableStateOf(false) }

    val unitPrice = if (isFree) 0.0 else coffee.basePrice + shot.priceDelta + size.priceDelta
    val totalPrice = if (isFree) 0.0 else unitPrice * quantity

    val cartItems by viewModel.cart.collectAsState()
    val haptics = LocalHapticFeedback.current

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.details_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_left), contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { showCartPreview = true }) {
                        Icon(painterResource(R.drawable.ic_buy), contentDescription = stringResource(R.string.cart_preview))
                    }
                }
            )
        },
        bottomBar = {
            androidx.compose.material3.Surface(
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(stringResource(R.string.total_amount), style = MaterialTheme.typography.bodyLarge, color = CoffeeNavyText)
                        Text(
                            if (isFree) stringResource(R.string.free) else "$%.2f".format(totalPrice),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isFree) CoffeeSuccess else CoffeeNavyText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            val item = CartItem(
                                id = UUID.randomUUID().toString(),
                                coffeeId = coffee.id,
                                coffeeName = coffee.name,
                                basePrice = coffee.basePrice,
                                shot = shot,
                                style = style,
                                size = size,
                                ice = ice,
                                quantity = if (isFree) 1 else quantity,
                                note = note.trim(),
                                redeemed = isFree
                            )
                            when {
                                pointsRedeem -> {
                                    val customization = buildString {
                                        append(item.customizationSummary)
                                        ice?.let { append(" · "); append(it.label) }
                                        if (note.isNotBlank()) { append(" · "); append(note.trim()) }
                                    }
                                    if (viewModel.redeemRewardCustom(coffee.id, customization)) onRedeemedPoints(coffee.id)
                                }
                                redeem -> if (viewModel.claimFreeCoffee(item)) onAddedToCart()
                                else -> { viewModel.addToCart(item); onAddedToCart() }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoffeeNavy),
                        shape = MaterialTheme.shapes.extraLarge,
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text(
                            stringResource(
                                when {
                                    pointsRedeem -> R.string.redeem
                                    redeem -> R.string.claim_free_coffee
                                    else -> R.string.add_to_cart
                                }
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                CoffeePhoto(coffee = coffee, size = 170.dp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(coffee.name, style = MaterialTheme.typography.titleMedium, color = CoffeeNavyText)
                    Text(coffee.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (!isFree) {
                    QuantityStepper(
                        quantity = quantity,
                        onIncrease = { quantity++ },
                        onDecrease = { if (quantity > 1) quantity-- }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            OptionRow(stringResource(R.string.opt_shot), ShotType.entries, shot, { it.label }) { shot = it }
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = CoffeeDivider)
            IconOptionRow(stringResource(R.string.opt_select), PrepStyle.entries, style, {
                style = it
                // Ice doesn't apply to hot drinks — clear any prior selection so switching back
                // to Iced later starts from "no preference" rather than a stale, hidden choice.
                if (it == PrepStyle.HOT) ice = null
            }) { option, isSelected, _ ->
                StyleGlyph(style = option, isSelected = isSelected)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = CoffeeDivider)
            IconOptionRow(stringResource(R.string.opt_size), CupSize.entries, size, { size = it }) { option, isSelected, _ ->
                SizeGlyph(cupSize = option, isSelected = isSelected)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = CoffeeDivider)
            IconOptionRow(
                label = stringResource(R.string.opt_ice),
                options = IceLevel.entries,
                selected = ice,
                onSelect = { ice = if (ice == it) null else it },
                enabled = style == PrepStyle.ICED
            ) { option, isSelected, _ ->
                IceGlyph(level = option, isSelected = isSelected)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = CoffeeDivider)
            Text(stringResource(R.string.note_label), style = MaterialTheme.typography.bodyMedium, color = CoffeeNavyText)
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                placeholder = { Text(stringResource(R.string.note_hint)) },
                shape = MaterialTheme.shapes.medium,
                minLines = 2,
                maxLines = 3
            )
            Spacer(Modifier.height(20.dp))
        }
    }

    if (showCartPreview) {
        ModalBottomSheet(
            onDismissRequest = { showCartPreview = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(stringResource(R.string.your_cart), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (cartItems.isEmpty()) {
                    Text(stringResource(R.string.cart_empty_inline), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn(modifier = Modifier.height(280.dp)) {
                        items(cartItems, key = { it.id }) { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(item.coffeeName, fontWeight = FontWeight.Medium)
                                    Text(
                                        "${item.customizationSummary} · x${item.quantity}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text("$%.2f".format(item.totalPrice))
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.total), fontWeight = FontWeight.Bold)
                        Text("$%.2f".format(cartItems.sumOf { it.totalPrice }), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuantityStepper(quantity: Int, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50))
            .padding(horizontal = 4.dp)
    ) {
        StepperButton(icon = Icons.Filled.Remove, contentDescription = stringResource(R.string.decrease_qty), onClick = onDecrease)
        Text(
            "$quantity",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        StepperButton(icon = Icons.Filled.Add, contentDescription = stringResource(R.string.increase_qty), onClick = onIncrease)
    }
}

@Composable
private fun StepperButton(icon: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String, onClick: () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(32.dp)
            .background(MaterialTheme.colorScheme.surface, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick, modifier = Modifier.size(32.dp)) {
            Icon(icon, contentDescription = contentDescription, tint = CoffeeAccent, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun <T> OptionRow(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = CoffeeNavyText)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    label = { Text(optionLabel(option), style = MaterialTheme.typography.labelMedium) },
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CoffeeNavy,
                        selectedLabelColor = Color.White
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = option == selected,
                        borderColor = CoffeeNavyMuted.copy(alpha = 0.6f),
                        selectedBorderColor = CoffeeNavy
                    )
                )
            }
        }
    }
}
