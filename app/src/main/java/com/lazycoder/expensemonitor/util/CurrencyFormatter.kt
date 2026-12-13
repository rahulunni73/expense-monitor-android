package com.lazycoder.expensemonitor.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object CurrencyFormatter {

    private val numberFormat: NumberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    fun format(amount: Double): String = "₹${numberFormat.format(amount)}"

    /** Rounded to the rupee and grouped the Indian way: ₹4,22,110. */
    fun formatWhole(amount: Double): String {
        val rupees = amount.roundToLong()
        val digits = abs(rupees).toString()
        val thousands = digits.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
        val grouped = if (thousands.isEmpty()) digits else "$thousands,${digits.takeLast(3)}"
        return if (rupees < 0) "−₹$grouped" else "₹$grouped"
    }
}
