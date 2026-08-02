package com.lazycoder.expensemonitor.domain

/** A single global budget period — Month or Year, never both at once. Picking a new
 * period in the setup wizard redefines the whole plan rather than maintaining separate
 * monthly/yearly figures per category. */
enum class BudgetPeriod {
    MONTH,
    YEAR;

    companion object {
        fun fromId(id: String?): BudgetPeriod? = entries.firstOrNull { it.name == id }
    }
}
