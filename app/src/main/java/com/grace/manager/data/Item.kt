package com.grace.manager.data

import java.math.BigDecimal

/**
 * A single line on the price board. Prices are stored as numbers so the inline
 * editor can update them without juggling localized currency strings.
 */
data class Item(
    var id: String = "",
    var malayalamName: String = "",
    var englishName: String = "",
    var price: Double = 0.0,
    var unit: String = "kg"
) {
    fun priceText(): String = formatPrice(price)
}

fun formatPrice(value: Double): String {
    if (value == value.toLong().toDouble()) return value.toLong().toString()
    return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
}
