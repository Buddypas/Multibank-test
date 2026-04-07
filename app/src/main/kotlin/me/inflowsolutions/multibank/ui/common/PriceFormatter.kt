package me.inflowsolutions.multibank.ui.common

import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

class PriceFormatter @Inject constructor() {
    private val formatter: NumberFormat = NumberFormat.getCurrencyInstance(Locale.getDefault())

    fun format(price: Double): String = formatter.format(price)
}
