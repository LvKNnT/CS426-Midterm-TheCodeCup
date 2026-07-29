package com.LvKNnT.thecodecup.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.LvKNnT.thecodecup.data.model.CartItem
import com.LvKNnT.thecodecup.data.model.Order
import com.LvKNnT.thecodecup.data.model.RewardsState
import com.LvKNnT.thecodecup.data.model.UserPreferences
import com.LvKNnT.thecodecup.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "thecodecup_prefs")

/**
 * Persists cart, orders, profile and rewards as JSON blobs in DataStore.
 * The catalog is static (see [com.LvKNnT.thecodecup.data.model.CoffeeCatalog]) so it isn't stored here.
 */
class AppRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val CART = stringPreferencesKey("cart")
        val ORDERS = stringPreferencesKey("orders")
        val PROFILE = stringPreferencesKey("profile")
        val REWARDS = stringPreferencesKey("rewards")
        val PREFERENCES = stringPreferencesKey("preferences")
        val SEEDED = stringPreferencesKey("seeded")
    }

    val cartFlow: Flow<List<CartItem>> = context.dataStore.data.map { prefs ->
        prefs[Keys.CART]?.let { json.decodeFromString(it) } ?: emptyList()
    }

    val ordersFlow: Flow<List<Order>> = context.dataStore.data.map { prefs ->
        prefs[Keys.ORDERS]?.let { json.decodeFromString(it) } ?: emptyList()
    }

    val profileFlow: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        prefs[Keys.PROFILE]?.let { json.decodeFromString(it) } ?: UserProfile()
    }

    val rewardsFlow: Flow<RewardsState> = context.dataStore.data.map { prefs ->
        prefs[Keys.REWARDS]?.let { json.decodeFromString(it) } ?: RewardsState()
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        prefs[Keys.PREFERENCES]?.let { json.decodeFromString(it) } ?: UserPreferences()
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.dataStore.edit { it[Keys.PROFILE] = json.encodeToString(profile) }
    }

    suspend fun updateProfile(transform: (UserProfile) -> UserProfile) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PROFILE]?.let { json.decodeFromString<UserProfile>(it) } ?: UserProfile()
            prefs[Keys.PROFILE] = json.encodeToString(transform(current))
        }
    }

    suspend fun savePreferences(preferences: UserPreferences) {
        context.dataStore.edit { it[Keys.PREFERENCES] = json.encodeToString(preferences) }
    }

    /**
     * Atomic read-modify-write helpers. DataStore's `edit {}` is serialized internally, so reading
     * the current value from the `prefs` snapshot given to the block (rather than from a cached
     * StateFlow value collected elsewhere) avoids lost updates when two mutations happen close
     * together (e.g. completing two orders back to back).
     */
    suspend fun updateCart(transform: (List<CartItem>) -> List<CartItem>) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CART]?.let { json.decodeFromString<List<CartItem>>(it) } ?: emptyList()
            prefs[Keys.CART] = json.encodeToString(transform(current))
        }
    }

    suspend fun updateOrders(transform: (List<Order>) -> List<Order>) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ORDERS]?.let { json.decodeFromString<List<Order>>(it) } ?: emptyList()
            prefs[Keys.ORDERS] = json.encodeToString(transform(current))
        }
    }

    suspend fun updateRewards(transform: (RewardsState) -> RewardsState) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.REWARDS]?.let { json.decodeFromString<RewardsState>(it) } ?: RewardsState()
            prefs[Keys.REWARDS] = json.encodeToString(transform(current))
        }
    }

    suspend fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PREFERENCES]?.let { json.decodeFromString<UserPreferences>(it) } ?: UserPreferences()
            prefs[Keys.PREFERENCES] = json.encodeToString(transform(current))
        }
    }

    /** Seeds default profile/rewards data on first launch only. */
    suspend fun seedIfNeeded() {
        val prefs = context.dataStore.data.first()
        if (prefs[Keys.SEEDED] == "true") return
        context.dataStore.edit { it[Keys.SEEDED] = "true" }
        saveProfile(UserProfile())
        updateRewards { RewardsState() }
        savePreferences(UserPreferences())
    }
}
