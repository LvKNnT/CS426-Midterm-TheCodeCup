package com.LvKNnT.thecodecup.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class OrderStatus {
    ONGOING,
    HISTORY
}

@Serializable
data class Order(
    val id: String,
    val items: List<CartItem>,
    val timestamp: Long,
    val address: String,
    val total: Double,
    val pointsEarned: Int,
    val status: OrderStatus = OrderStatus.ONGOING
)
