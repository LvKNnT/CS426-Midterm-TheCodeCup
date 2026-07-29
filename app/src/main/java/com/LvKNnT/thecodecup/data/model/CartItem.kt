package com.LvKNnT.thecodecup.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class ShotType(val label: String, val priceDelta: Double) {
    SINGLE("Single", 0.0),
    DOUBLE("Double", 0.50)
}

@Serializable
enum class PrepStyle(val label: String) {
    HOT("Hot"),
    ICED("Iced")
}

@Serializable
enum class CupSize(val label: String, val priceDelta: Double) {
    SMALL("S", 0.0),
    MEDIUM("M", 0.50),
    LARGE("L", 1.00)
}

/** Three selectable ice amounts. `ice` on [CartItem] is nullable — null means no preference chosen. */
@Serializable
enum class IceLevel(val label: String) {
    LESS("Less ice"),
    NORMAL("Normal ice"),
    MORE("Extra ice")
}

@Serializable
data class CartItem(
    val id: String,
    val coffeeId: String,
    val coffeeName: String,
    val basePrice: Double,
    val shot: ShotType = ShotType.SINGLE,
    val style: PrepStyle = PrepStyle.HOT,
    val size: CupSize = CupSize.SMALL,
    val ice: IceLevel? = null,
    val quantity: Int = 1,
    /** Free-text customer note, e.g. "extra hot, oat milk". Empty means no note. */
    val note: String = "",
    /** True for a free/reward drink (loyalty free coffee or points redemption) — priced at $0. */
    val redeemed: Boolean = false
) {
    val unitPrice: Double
        get() = if (redeemed) 0.0 else basePrice + shot.priceDelta + size.priceDelta

    val totalPrice: Double
        get() = unitPrice * quantity

    val customizationSummary: String
        get() = "${shot.label} shot · ${style.label} · ${size.label}"

    /** True when two lines are identical except for quantity — used to merge duplicate cart rows. */
    fun isSameLineAs(other: CartItem): Boolean =
        coffeeId == other.coffeeId &&
            shot == other.shot &&
            style == other.style &&
            size == other.size &&
            ice == other.ice &&
            note == other.note &&
            redeemed == other.redeemed
}
