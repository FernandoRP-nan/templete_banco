package com.example.uno.core.common

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val formatter = NumberFormat.getCurrencyInstance(Locale("es", "MX"))

    fun format(amount: Double): String = formatter.format(amount)
}
