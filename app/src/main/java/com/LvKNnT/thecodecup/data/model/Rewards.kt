package com.LvKNnT.thecodecup.data.model

import kotlinx.serialization.Serializable

/** One drink's contribution to an earned [RewardHistoryEntry] — used for the expandable breakdown. */
@Serializable
data class RewardLine(
    val coffeeName: String,
    val quantity: Int,
    val points: Int
)

@Serializable
data class RewardHistoryEntry(
    val id: String,
    val coffeeName: String,
    val points: Int,
    val timestamp: Long,
    /** True when this entry is a coffee redeemed *with* points (spent), vs. points earned from an order. */
    val redeemed: Boolean = false,
    /** Chosen customization for a redeemed drink, e.g. "Double shot · Iced · L". Empty otherwise. */
    val customization: String = "",
    /** Per-drink breakdown for an earned (non-redeemed) multi-item order. Empty for older/redeemed entries. */
    val lines: List<RewardLine> = emptyList()
)

@Serializable
data class RewardsState(
    val stamps: Int = 4,
    val totalPoints: Int = 2750,
    val history: List<RewardHistoryEntry> = emptyList()
)

/** Redeemable catalog item — points cost is fixed for this project. */
data class RedeemableReward(
    val coffeeId: String,
    val pointsCost: Int
)

object RedeemableCatalog {
    val items = listOf(
        RedeemableReward("cafe_latte", 1340),
        RedeemableReward("flat_white", 1340),
        RedeemableReward("cappuccino", 1340)
    )
}
