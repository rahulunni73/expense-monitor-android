package com.lazycoder.expensemonitor.domain

/** The one chart Home shows under the balance. Chosen in Settings. */
enum class DashboardWidget(val label: String, val description: String) {
    SPENDING_PACE("Spending pace", "This month so far against your usual month"),
    SPENDING_BARS("Daily and monthly spending", "Bars for each day or each month"),
    CATEGORY_BREAKDOWN("Category breakdown", "Where this month's money went, EMI included");

    companion object {
        fun fromId(id: String?): DashboardWidget = entries.firstOrNull { it.name == id } ?: SPENDING_PACE
    }
}
