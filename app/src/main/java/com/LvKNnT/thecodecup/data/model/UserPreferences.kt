package com.LvKNnT.thecodecup.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Serializable
data class UserPreferences(
    val favoriteCoffeeIds: Set<String> = emptySet(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hasCompletedOnboarding: Boolean = false,
    /** Gates the app behind the phone-number login on the splash screen (same pattern as onboarding). */
    val isLoggedIn: Boolean = false
)
