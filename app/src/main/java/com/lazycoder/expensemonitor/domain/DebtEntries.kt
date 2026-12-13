package com.lazycoder.expensemonitor.domain

import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.data.local.defaultCategories
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import java.util.Date
import java.util.UUID

/** What a debt's entry stands for: the money first changing hands, some of it coming
 * back, or interest on top. */
enum class DebtEntryKind { OPENING, REPAYMENT, INTEREST }

/** Anything else linked to a debt is a repayment recorded before two-level categories. */
val Transaction.debtEntryKind: DebtEntryKind
    get() = when (categoryId) {
        CategoryIds.BORROWED, CategoryIds.LENT -> DebtEntryKind.OPENING
        CategoryIds.INTEREST_CHARGES, CategoryIds.INTEREST_RECEIVED -> DebtEntryKind.INTEREST
        else -> DebtEntryKind.REPAYMENT
    }

fun debtEntry(
    debt: Debt,
    kind: DebtEntryKind,
    amount: Double,
    date: Date,
    id: String = UUID.randomUUID().toString()
): Transaction {
    val iOwe = debt.direction == DebtDirection.OWED_BY_ME
    val name = debt.personName
    val (categoryId, title) = when (kind) {
        DebtEntryKind.OPENING ->
            if (iOwe) CategoryIds.BORROWED to "Borrowed from $name" else CategoryIds.LENT to "Lent to $name"
        DebtEntryKind.REPAYMENT ->
            if (iOwe) CategoryIds.PAID_BACK to "Paid back to $name" else CategoryIds.GOT_BACK to "Got back from $name"
        DebtEntryKind.INTEREST ->
            if (iOwe) CategoryIds.INTEREST_CHARGES to "Interest paid to $name"
            else CategoryIds.INTEREST_RECEIVED to "Interest from $name"
    }
    // Locked built-in categories, so their name, icon and type never change.
    val category = defaultCategories.first { it.id == categoryId }
    return Transaction(
        id = id,
        title = title,
        amount = amount,
        category = category.name,
        type = category.type,
        date = date,
        categoryIcon = category.icon,
        categoryId = category.id,
        linkedDebtId = debt.id
    )
}

/** Sets how much has been repaid and works out whether that settles the debt. */
fun Debt.withRepaid(repaid: Double, date: Date): Debt {
    val settled = repaid >= amount - 0.005
    return copy(
        amountRepaid = repaid,
        isSettled = settled,
        settledDate = if (settled) settledDate ?: date else null
    )
}
