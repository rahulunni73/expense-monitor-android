package com.lazycoder.expensemonitor.util

import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyFormatterTest {

    @Test
    fun wholeRupeesUseIndianGrouping() {
        assertEquals("₹0", CurrencyFormatter.formatWhole(0.0))
        assertEquals("₹999", CurrencyFormatter.formatWhole(999.4))
        assertEquals("₹1,000", CurrencyFormatter.formatWhole(999.5))
        assertEquals("₹41,660", CurrencyFormatter.formatWhole(41_660.0))
        assertEquals("₹4,22,110", CurrencyFormatter.formatWhole(422_110.0))
        assertEquals("₹1,23,45,678", CurrencyFormatter.formatWhole(12_345_678.0))
    }

    @Test
    fun minusSignComesBeforeTheRupeeSign() {
        assertEquals("−₹84,966", CurrencyFormatter.formatWhole(-84_966.0))
        assertEquals("₹0", CurrencyFormatter.formatWhole(-0.4))
    }
}
