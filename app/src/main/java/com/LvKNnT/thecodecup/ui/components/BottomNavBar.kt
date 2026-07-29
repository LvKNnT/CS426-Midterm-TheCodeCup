package com.LvKNnT.thecodecup.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.navigation.Routes
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy

private data class BottomNavItem(
    val route: String,
    @androidx.annotation.StringRes val labelRes: Int,
    val icon: @Composable (tint: Color) -> Unit
)

private val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, R.string.nav_home) { tint ->
        Icon(painterResource(R.drawable.ic_home_bold), contentDescription = null, tint = tint)
    },
    BottomNavItem(Routes.REWARDS, R.string.nav_rewards) { tint ->
        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = tint)
    },
    BottomNavItem(Routes.MY_ORDERS, R.string.nav_orders) { tint ->
        Icon(Icons.Filled.Receipt, contentDescription = null, tint = tint)
    }
)

@Composable
fun CodeCupBottomBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = NavigationBarDefaults.Elevation
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = { item.icon(if (selected) CoffeeNavy else MaterialTheme.colorScheme.onSurfaceVariant) },
                label = { androidx.compose.material3.Text(stringResource(item.labelRes)) },
                alwaysShowLabel = false,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CoffeeNavy,
                    selectedTextColor = CoffeeNavy,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = CoffeeNavy.copy(alpha = 0.12f)
                )
            )
        }
    }
}
