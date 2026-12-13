package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction

private val borrowAndLendIds =
    setOf(CategoryIds.BORROWED, CategoryIds.GOT_BACK, CategoryIds.LENT, CategoryIds.PAID_BACK)

/** Money that moved between the user and a person: it changes what is left, but it was
 * neither earned nor spent. Entries made before two-level categories have no categoryId,
 * so they keep counting as they always did. */
val Transaction.isBorrowOrLend: Boolean get() = categoryId in borrowAndLendIds

val Transaction.isEarning: Boolean get() = type == CategoryType.INCOME && !isBorrowOrLend

val Transaction.isSpending: Boolean get() = type == CategoryType.EXPENSE && !isBorrowOrLend

/** Every screen's totals come from here, so they cannot disagree. */
data class PeriodSummary(
    val earned: Double = 0.0,
    val spent: Double = 0.0,
    val borrowed: Double = 0.0,
    val gotBack: Double = 0.0,
    val lent: Double = 0.0,
    val paidBack: Double = 0.0
) {
    val borrowAndLendNet: Double get() = borrowed + gotBack - lent - paidBack
    val left: Double get() = earned - spent + borrowAndLendNet
}

/** One line of the working behind what is left. */
data class SummaryLine(val label: String, val amount: Double, val addsToLeft: Boolean)

/** Only the lines that have something in them. */
val PeriodSummary.lines: List<SummaryLine>
    get() = listOf(
        SummaryLine("Earned", earned, true),
        SummaryLine("Spent", spent, false),
        SummaryLine("Borrowed", borrowed, true),
        SummaryLine("Lent", lent, false),
        SummaryLine("Paid back", paidBack, false),
        SummaryLine("Got back", gotBack, true)
    ).filter { it.amount != 0.0 }

fun List<Transaction>.periodSummary(): PeriodSummary {
    fun total(categoryId: String) = filter { it.categoryId == categoryId }.sumOf { it.amount }
    return PeriodSummary(
        earned = filter { it.isEarning }.sumOf { it.amount },
        spent = filter { it.isSpending }.sumOf { it.amount },
        borrowed = total(CategoryIds.BORROWED),
        gotBack = total(CategoryIds.GOT_BACK),
        lent = total(CategoryIds.LENT),
        paidBack = total(CategoryIds.PAID_BACK)
    )
}
