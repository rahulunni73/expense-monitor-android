package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds

/** One-line, plain-English explanation of what each built-in category covers, shown in
 * Manage Categories so the short names do not have to be guessed. */
object CategoryDescriptions {
    val byCategoryId: Map<String, String> = mapOf(
        "cat2-housing" to "Rent, maintenance charges and property tax.",
        "cat2-groceries" to "Food you buy to cook at home, including vegetables, fruit and milk.",
        "cat2-eating-out" to "Meals, tea and snacks bought outside, and food delivery.",
        "cat2-utilities" to "Electricity, water and cooking gas.",
        "cat2-mobile-internet" to "Mobile recharge, Wi-Fi and TV.",
        "cat2-transport" to "Fuel, fares, parking, tolls and vehicle service.",
        "cat2-home-upkeep" to "Repairs, cleaning supplies and help at home.",
        "cat2-health" to "Medicines, doctor visits and lab tests.",
        "cat2-education" to "Fees, books, stationery and courses.",
        "cat2-shopping" to "Clothes, salon, toiletries, electronics and things for the home.",
        "cat2-entertainment" to "Movies, outings, subscriptions and trips.",
        "cat2-family-gifts" to "Money given to family, gifts, festivals and donations.",

        CategoryIds.LOAN_EMI to "Monthly payments on a loan from a bank or app.",
        CategoryIds.CARD_BILL to "Paying your credit card bill.",
        CategoryIds.INTEREST_CHARGES to "Interest you pay, late fees and bank charges.",
        CategoryIds.CHIT_SAVINGS to "Chit payments before you collect the chit money.",
        CategoryIds.CHIT_REPAYMENT to "Chit payments after you have collected the chit money.",
        CategoryIds.INSURANCE to "Insurance premiums.",
        CategoryIds.SAVINGS to "SIPs, deposits and other money you put aside.",

        CategoryIds.BORROWED to "Money a person lent you. Added from Debts.",
        CategoryIds.PAID_BACK to "Money you returned to a person. Added from Debts.",
        CategoryIds.LENT to "Money you lent to a person. Added from Debts.",
        CategoryIds.GOT_BACK to "Money a person returned to you. Added from Debts.",

        "cat-salary" to "Regular pay from your job.",
        "cat-freelance" to "Income from freelance work, consulting, or your own business.",
        "cat-investments" to "Returns from your investments, such as dividends and fund gains.",
        "cat-gifts" to "Money received as a gift, bonus, cashback, or refund.",
        CategoryIds.INTEREST_RECEIVED to "Interest paid to you."
    )
}
