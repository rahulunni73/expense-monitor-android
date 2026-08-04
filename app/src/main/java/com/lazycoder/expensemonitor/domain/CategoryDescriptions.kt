package com.lazycoder.expensemonitor.domain

/** One-line, plain-English explanation of what each system-defined category is meant to
 * cover — shown when the user taps a locked category chip in Manage Categories, so the
 * more specific new taxonomy (e.g. "Groceries & Provisions" vs. "Dining Out") is
 * self-explanatory rather than requiring the user to guess from the name alone.
 * User-created custom categories have no entry here (their tap opens edit, not info). */
object CategoryDescriptions {
    val byCategoryId: Map<String, String> = mapOf(
        "cat-housing" to "Rent, home loan EMI, and society or property charges you pay to keep a roof over your head.",
        "cat-utility-infrastructure" to "Recurring connectivity bills — mobile, broadband, DTH, and cable.",
        "cat-financial" to "Credit card bills, loan interest, bank charges, and other borrowing-related costs.",
        "cat-financial-security" to "Insurance premiums and SIP/mutual fund contributions that protect or grow your money.",

        "cat-food" to "Grocery and kirana shopping for staples — rice, atta, dal, oil, spices.",
        "cat-fresh-foods" to "Perishables bought regularly — vegetables, fruits, milk, meat, eggs.",
        "cat-household-energy" to "Electricity, gas/LPG, and water bills that keep the household running.",
        "cat-transport" to "Everyday getting-around costs — fuel, cabs, auto, bus, train, parking, tolls.",
        "cat-health" to "Doctor visits, medicines, gym, and other healthcare or fitness spending.",
        "cat-education" to "School fees, tuition, courses, and childcare costs.",

        "cat-dining-out" to "Eating outside the home or ordering in — restaurants, cafes, Swiggy/Zomato.",
        "cat-entertainment" to "Movies, streaming subscriptions, games, and other leisure spending.",
        "cat-shopping" to "Clothing and personal care — apparel, salon, cosmetics.",
        "cat-travel" to "Trips and holidays — flights, hotels, tourism.",
        "cat-festivals-gifting" to "Festival celebrations and gifts given to others.",
        "cat-gadgets" to "Electronics purchases and upgrades — phones, laptops, accessories.",

        "cat-salary" to "Regular pay from your job.",
        "cat-freelance" to "Income from freelance work, consulting, or your own business.",
        "cat-investments" to "Returns from your investments — dividends, interest, mutual funds.",
        "cat-gifts" to "Money received as a gift, bonus, cashback, or refund.",

        "cat-loan-chit-payments" to "Auto-tagged on installments marked paid from the EMI & Chit Funds tab.",
        "cat-debt-repayment" to "Auto-tagged when you record a repayment on money you owe someone.",
        "cat-debt-collection" to "Auto-tagged when you record a repayment on money owed to you."
    )
}
