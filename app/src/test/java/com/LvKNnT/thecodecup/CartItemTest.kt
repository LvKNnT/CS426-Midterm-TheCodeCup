package com.LvKNnT.thecodecup

import com.LvKNnT.thecodecup.data.model.CartItem
import com.LvKNnT.thecodecup.data.model.CupSize
import com.LvKNnT.thecodecup.data.model.IceLevel
import com.LvKNnT.thecodecup.data.model.PrepStyle
import com.LvKNnT.thecodecup.data.model.ShotType
import org.junit.Assert.assertEquals
import org.junit.Test

class CartItemTest {

    private fun item(
        shot: ShotType = ShotType.SINGLE,
        size: CupSize = CupSize.SMALL,
        quantity: Int = 1
    ) = CartItem(
        id = "test",
        coffeeId = "americano",
        coffeeName = "Americano",
        basePrice = 3.00,
        shot = shot,
        style = PrepStyle.HOT,
        size = size,
        ice = IceLevel.NORMAL,
        quantity = quantity
    )

    @Test
    fun `default single small has no upcharge`() {
        assertEquals(3.00, item().unitPrice, 0.001)
    }

    @Test
    fun `medium size adds fifty cents`() {
        assertEquals(3.50, item(size = CupSize.MEDIUM).unitPrice, 0.001)
    }

    @Test
    fun `double shot adds fifty cents`() {
        assertEquals(3.50, item(shot = ShotType.DOUBLE).unitPrice, 0.001)
    }

    @Test
    fun `large size adds one dollar`() {
        assertEquals(4.00, item(size = CupSize.LARGE).unitPrice, 0.001)
    }

    @Test
    fun `double shot and large size stack`() {
        assertEquals(4.50, item(shot = ShotType.DOUBLE, size = CupSize.LARGE).unitPrice, 0.001)
    }

    @Test
    fun `total price multiplies unit price by quantity`() {
        val cartItem = item(shot = ShotType.DOUBLE, size = CupSize.LARGE, quantity = 3)
        assertEquals(13.50, cartItem.totalPrice, 0.001)
    }

    @Test
    fun `customization summary includes shot style and size`() {
        val cartItem = item(shot = ShotType.DOUBLE, size = CupSize.LARGE)
        assertEquals("Double shot · Hot · L", cartItem.customizationSummary)
    }
}
