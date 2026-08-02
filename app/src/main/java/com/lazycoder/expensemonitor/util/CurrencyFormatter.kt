package com.lazycoder.expensemonitor.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {

    private val numberFormat: NumberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    fun format(amount: Double): String = "₹${numberFormat.format(amount)}"
}
