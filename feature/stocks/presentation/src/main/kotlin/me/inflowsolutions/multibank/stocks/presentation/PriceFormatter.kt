package me.inflowsolutions.multibank.stocks.presentation

import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

class PriceFormatter @Inject constructor() {
    private val formatter: NumberFormat = NumberFormat.getCurrencyInstance(Locale.getDefault())

    fun format(price: Double): String = formatter.format(price)
}
