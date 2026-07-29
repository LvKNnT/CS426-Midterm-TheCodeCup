package com.LvKNnT.thecodecup.data.model

import androidx.compose.ui.graphics.Color
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.ui.theme.CoffeeTintAmericano
import com.LvKNnT.thecodecup.ui.theme.CoffeeTintCappuccino
import com.LvKNnT.thecodecup.ui.theme.CoffeeTintFlatWhite
import com.LvKNnT.thecodecup.ui.theme.CoffeeTintGreenTea
import com.LvKNnT.thecodecup.ui.theme.CoffeeTintLatte
import com.LvKNnT.thecodecup.ui.theme.CoffeeTintMocha

/**
 * A menu product. The catalog is fixed for this project, so no persistence needed here.
 * [photoRes] is the real Figma product photo where one exists in the mockups; falls back to
 * [CoffeeArt] tinted vector art (via [tint]) when null — Figma never photographed Green Tea Latte.
 */
data class Coffee(
    val id: String,
    val name: String,
    val description: String,
    val basePrice: Double,
    val tint: Color,
    val photoRes: Int? = null
)

object CoffeeCatalog {
    val items = listOf(
        Coffee("americano", "Americano", "Espresso shots topped with hot water", 3.00, CoffeeTintAmericano, R.drawable.coffee_americano),
        Coffee("cappuccino", "Cappuccino", "Espresso with steamed milk foam", 3.50, CoffeeTintCappuccino, R.drawable.coffee_cappuccino),
        Coffee("mocha", "Mocha", "Espresso with chocolate and steamed milk", 3.75, CoffeeTintMocha, R.drawable.coffee_mocha),
        Coffee("flat_white", "Flat White", "Espresso with velvety micro-foam milk", 3.50, CoffeeTintFlatWhite, R.drawable.coffee_flat_white),
        Coffee("cafe_latte", "Cafe Latte", "Espresso with steamed milk", 3.25, CoffeeTintLatte, R.drawable.coffee_cafe_latte),
        Coffee("green_tea_latte", "Green Tea Latte", "Matcha green tea with steamed milk", 3.90, CoffeeTintGreenTea, R.drawable.matcha_latte)
    )

    fun find(id: String): Coffee? = items.find { it.id == id }
}
