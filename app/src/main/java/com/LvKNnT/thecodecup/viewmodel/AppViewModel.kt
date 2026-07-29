package com.LvKNnT.thecodecup.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.LvKNnT.thecodecup.data.model.CartItem
import com.LvKNnT.thecodecup.data.model.CoffeeCatalog
import com.LvKNnT.thecodecup.data.model.Order
import com.LvKNnT.thecodecup.data.model.OrderStatus
import com.LvKNnT.thecodecup.data.model.RedeemableCatalog
import com.LvKNnT.thecodecup.data.model.RewardHistoryEntry
import com.LvKNnT.thecodecup.data.model.RewardLine
import com.LvKNnT.thecodecup.data.model.RewardsState
import com.LvKNnT.thecodecup.data.model.ThemeMode
import com.LvKNnT.thecodecup.data.model.UserPreferences
import com.LvKNnT.thecodecup.data.model.UserProfile
import com.LvKNnT.thecodecup.data.repository.AppRepository
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val POINTS_PER_DOLLAR = 4
private const val MAX_STAMPS = 8

class AppViewModel(private val repository: AppRepository) : ViewModel() {

    val cart: StateFlow<List<CartItem>> = repository.cartFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val orders: StateFlow<List<Order>> = repository.ordersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val profile: StateFlow<UserProfile> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserProfile())

    val rewards: StateFlow<RewardsState> = repository.rewardsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RewardsState())

    val preferences: StateFlow<UserPreferences> = repository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    private val _isReady = MutableStateFlow(false)

    /** Flips true once the initial DataStore read (and first-launch seeding) has completed. */
    val isReady: StateFlow<Boolean> = _isReady

    init {
        viewModelScope.launch {
            repository.seedIfNeeded()
            _isReady.value = true
        }
    }

    /**
     * Adds an item to the cart, merging into an existing line with identical attributes
     * (same drink + shot/style/size/ice/note/redeemed) by bumping its quantity instead of
     * appending a duplicate row.
     */
    fun addToCart(item: CartItem) {
        viewModelScope.launch {
            repository.updateCart { cart ->
                // Free (redeemed) items are always their own line at quantity 1 — never merged.
                val existing = if (item.redeemed) -1 else cart.indexOfFirst { it.isSameLineAs(item) }
                if (existing >= 0) {
                    cart.mapIndexed { i, line ->
                        if (i == existing) line.copy(quantity = line.quantity + item.quantity) else line
                    }
                } else {
                    cart + item
                }
            }
        }
    }

    fun removeCartItem(itemId: String) {
        viewModelScope.launch { repository.updateCart { cart -> cart.filterNot { it.id == itemId } } }
    }

    fun updateCartItemQuantity(itemId: String, quantity: Int) {
        if (quantity < 1) return
        viewModelScope.launch {
            repository.updateCart { cart -> cart.map { if (it.id == itemId) it.copy(quantity = quantity) else it } }
        }
    }

    /**
     * Places the order from the current cart to [address] (defaults to the saved profile address).
     * Returns the created order, or null if the cart is empty.
     */
    fun checkout(address: String = profile.value.address): Order? {
        val items = cart.value
        if (items.isEmpty()) return null
        val total = items.sumOf { it.totalPrice }
        val order = Order(
            id = UUID.randomUUID().toString(),
            items = items,
            timestamp = System.currentTimeMillis(),
            address = address.ifBlank { profile.value.address },
            total = total,
            pointsEarned = (total * POINTS_PER_DOLLAR).toInt(),
            status = OrderStatus.ONGOING
        )
        viewModelScope.launch {
            repository.updateOrders { it + order }
            repository.updateCart { emptyList() }
        }
        return order
    }

    /** Points-per-dollar rate, exposed so the Cart can preview points earned before checkout. */
    val pointsPerDollar: Int get() = POINTS_PER_DOLLAR

    /** Re-adds every line from a past [order] back into the cart (used by "Reorder"). */
    fun reorder(order: Order) {
        order.items.forEach { line ->
            addToCart(line.copy(id = UUID.randomUUID().toString()))
        }
    }

    /** Marks an ongoing order as completed: moves it to history and grants loyalty stamp + points. */
    fun completeOrder(orderId: String) {
        val order = orders.value.find { it.id == orderId && it.status == OrderStatus.ONGOING } ?: return
        viewModelScope.launch {
            repository.updateOrders { list ->
                list.map { if (it.id == orderId) it.copy(status = OrderStatus.HISTORY) else it }
            }

            val entry = RewardHistoryEntry(
                id = UUID.randomUUID().toString(),
                coffeeName = order.items.firstOrNull()?.coffeeName ?: "Order",
                points = order.pointsEarned,
                timestamp = System.currentTimeMillis(),
                lines = order.items.map { line ->
                    RewardLine(
                        coffeeName = line.coffeeName,
                        quantity = line.quantity,
                        points = (line.totalPrice * POINTS_PER_DOLLAR).toInt()
                    )
                }
            )
            repository.updateRewards { current ->
                current.copy(
                    stamps = (current.stamps + 1).coerceAtMost(MAX_STAMPS),
                    totalPoints = current.totalPoints + order.pointsEarned,
                    history = listOf(entry) + current.history
                )
            }
        }
    }

    /** Resets the loyalty card once it's full — represents redeeming the free-coffee reward. */
    fun resetLoyaltyCard() {
        viewModelScope.launch {
            repository.updateRewards { current ->
                if (current.stamps >= MAX_STAMPS) current.copy(stamps = 0) else current
            }
        }
    }

    /**
     * Claims the free loyalty coffee: only valid when the card is full. Adds the already-customized
     * [item] to the cart at $0 (forced `redeemed`, quantity 1) and resets the stamp card.
     * Returns false if not yet full.
     */
    fun claimFreeCoffee(item: CartItem): Boolean {
        if (rewards.value.stamps < MAX_STAMPS) return false
        addToCart(item.copy(redeemed = true, quantity = 1))
        resetLoyaltyCard()
        return true
    }

    /** Points cost to redeem [coffeeId], or null if it isn't a redeemable drink. */
    fun redeemCost(coffeeId: String): Int? = RedeemableCatalog.items.find { it.coffeeId == coffeeId }?.pointsCost

    /**
     * Spends points on a redeemable drink customized on the Details screen. On success, records the
     * drink (with its [customization]) straight into the rewards history as a collected item and
     * deducts the points — no cart step. Returns false if unaffordable / not redeemable.
     */
    fun redeemRewardCustom(coffeeId: String, customization: String): Boolean {
        val cost = redeemCost(coffeeId) ?: return false
        val coffeeName = CoffeeCatalog.find(coffeeId)?.name ?: "Reward"
        val canAfford = rewards.value.totalPoints >= cost
        if (canAfford) {
            viewModelScope.launch {
                repository.updateRewards { current ->
                    if (current.totalPoints >= cost) {
                        val entry = RewardHistoryEntry(
                            id = UUID.randomUUID().toString(),
                            coffeeName = coffeeName,
                            points = cost,
                            timestamp = System.currentTimeMillis(),
                            redeemed = true,
                            customization = customization
                        )
                        current.copy(
                            totalPoints = current.totalPoints - cost,
                            history = listOf(entry) + current.history
                        )
                    } else {
                        current
                    }
                }
            }
        }
        return canAfford
    }

    fun updateProfile(updated: UserProfile) {
        viewModelScope.launch { repository.saveProfile(updated) }
    }

    fun toggleFavorite(coffeeId: String) {
        viewModelScope.launch {
            repository.updatePreferences { current ->
                val favorites = current.favoriteCoffeeIds
                val updated = if (coffeeId in favorites) favorites - coffeeId else favorites + coffeeId
                current.copy(favoriteCoffeeIds = updated)
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(themeMode = mode) }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(hasCompletedOnboarding = true) }
        }
    }

    /** Saves the phone number from the splash login and flips the `isLoggedIn` gate. */
    fun login(phone: String) {
        viewModelScope.launch {
            repository.updateProfile { it.copy(phone = phone.trim()) }
            repository.updatePreferences { it.copy(isLoggedIn = true) }
        }
    }
}

class AppViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return AppViewModel(AppRepository(context.applicationContext)) as T
    }
}
