package com.LvKNnT.thecodecup.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.LvKNnT.thecodecup.LocaleManager
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.data.model.Coffee
import com.LvKNnT.thecodecup.data.model.CoffeeCatalog
import com.LvKNnT.thecodecup.ui.components.CoffeePhoto
import com.LvKNnT.thecodecup.ui.components.EmptyState
import com.LvKNnT.thecodecup.ui.components.LoyaltyCardView
import com.LvKNnT.thecodecup.ui.theme.CoffeeAccent
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyMuted
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyText
import com.LvKNnT.thecodecup.viewmodel.AppViewModel
import java.util.Calendar

@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onCoffeeClick: (String) -> Unit,
    onCartClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val profile by viewModel.profile.collectAsState()
    val rewards by viewModel.rewards.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val preferences by viewModel.preferences.collectAsState()

    var query by rememberSaveable { mutableStateOf("") }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }

    val filteredCoffees = remember(query, favoritesOnly, preferences.favoriteCoffeeIds) {
        CoffeeCatalog.items.filter { coffee ->
            val matchesQuery = query.isBlank() ||
                coffee.name.contains(query, ignoreCase = true) ||
                coffee.description.contains(query, ignoreCase = true)
            val matchesFavorite = !favoritesOnly || coffee.id in preferences.favoriteCoffeeIds
            matchesQuery && matchesFavorite
        }
    }

    val cartCount = cart.sumOf { it.quantity }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(greetingResForNow()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoffeeNavyMuted
                )
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = CoffeeNavyText,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                LanguageToggleButton()
                BadgedBox(
                    badge = {
                        if (cartCount > 0) {
                            Badge(containerColor = CoffeeNavy) { Text("$cartCount") }
                        }
                    }
                ) {
                    RoundIconButton(onClick = onCartClick) {
                        Icon(painterResource(R.drawable.ic_buy), contentDescription = stringResource(R.string.cd_cart), tint = CoffeeAccent)
                    }
                }
                RoundIconButton(onClick = onProfileClick, modifier = Modifier.padding(start = 8.dp)) {
                    Icon(Icons.Filled.Person, contentDescription = stringResource(R.string.cd_profile), tint = CoffeeAccent)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear_search))
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            FilterChip(
                selected = favoritesOnly,
                onClick = { favoritesOnly = !favoritesOnly },
                label = {},
                leadingIcon = {
                    Icon(
                        if (favoritesOnly) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorites_only),
                        modifier = Modifier.size(18.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CoffeeNavy.copy(alpha = 0.12f),
                    selectedLeadingIconColor = CoffeeNavy
                ),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        LoyaltyCardView(
            stamps = rewards.stamps,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .background(CoffeeNavy, MaterialTheme.shapes.large)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = { GridItemSpan(2) }) {
                    Text(
                        text = stringResource(R.string.choose_your_coffee),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoffeeNavyMuted,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                if (filteredCoffees.isEmpty()) {
                    item(span = { GridItemSpan(2) }) {
                        EmptyState(
                            icon = Icons.Filled.SearchOff,
                            title = stringResource(R.string.no_coffee_found),
                            subtitle = stringResource(R.string.no_coffee_found_sub),
                            modifier = Modifier.padding(top = 24.dp)
                        )
                    }
                } else {
                    items(filteredCoffees) { coffee ->
                        CoffeeGridItem(
                            coffee = coffee,
                            isFavorite = coffee.id in preferences.favoriteCoffeeIds,
                            onClick = { onCoffeeClick(coffee.id) },
                            onFavoriteClick = { viewModel.toggleFavorite(coffee.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageToggleButton() {
    val context = LocalContext.current
    val isVi = LocalConfiguration.current.locales[0].language == LocaleManager.VI
    Box(
        modifier = Modifier
            .padding(end = 12.dp)
            .size(44.dp)
            // Clip before the clickable ripple/hover so it's bounded by this exact circle
            // instead of painting as a square that pokes out past the rounded corners.
            .clip(CircleShape)
            .background(CoffeeNavy.copy(alpha = 0.08f))
            .clickable {
                LocaleManager.setLanguage(context, if (isVi) LocaleManager.EN else LocaleManager.VI)
                (context as? Activity)?.recreate()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isVi) "VI" else "EN",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = CoffeeAccent
        )
    }
}

@Composable
private fun RoundIconButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .size(44.dp)
            // Clip so IconButton's own ripple/hover is bounded by this exact circle, and size the
            // IconButton to match the box exactly — IconButton defaults to 48dp, 4dp bigger than
            // this 44dp circle, which was letting its ripple spill out past the visible background.
            .clip(CircleShape)
            .background(CoffeeNavy.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick, modifier = Modifier.size(44.dp)) { content() }
    }
}

@Composable
private fun CoffeeGridItem(
    coffee: Coffee,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CoffeePhoto(coffee = coffee, size = 60.dp)
                Text(
                    text = coffee.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoffeeNavyText,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Text(
                    text = "$%.2f".format(coffee.basePrice),
                    style = MaterialTheme.typography.labelSmall,
                    color = CoffeeNavyText.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(32.dp)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (isFavorite) stringResource(R.string.remove_favorite) else stringResource(R.string.add_favorite),
                    tint = if (isFavorite) CoffeeNavy else Color(0xFFB7BCC2),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@androidx.annotation.StringRes
private fun greetingResForNow(): Int {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> R.string.greeting_morning
        hour < 17 -> R.string.greeting_afternoon
        else -> R.string.greeting_evening
    }
}
