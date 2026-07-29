package com.LvKNnT.thecodecup.navigation

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val DETAILS = "details/{coffeeId}?redeem={redeem}&points={points}"
    const val CART = "cart"
    const val ORDER_SUCCESS = "order_success"
    const val MY_ORDERS = "my_orders"
    const val REWARDS = "rewards"
    const val REDEEM = "redeem"
    const val PROFILE = "profile"
    const val LOYALTY = "loyalty"
    const val ORDER_DETAIL = "order_detail/{orderId}"
    const val REDEEM_SUCCESS = "redeem_success/{coffeeId}"

    fun details(coffeeId: String, redeem: Boolean = false, points: Boolean = false) =
        "details/$coffeeId?redeem=$redeem&points=$points"
    fun orderDetail(orderId: String) = "order_detail/$orderId"
    fun redeemSuccess(coffeeId: String) = "redeem_success/$coffeeId"
}
