package com.lazycoder.expensemonitor.data.backup

import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.LoanType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.domain.ChitDueDateMode
import com.lazycoder.expensemonitor.domain.ChitWeekOfMonth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** UTC-normalized ISO-8601, matching spec's "dates as ISO-8601" export rule. */
object IsoDate {
    private fun formatter(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

    fun format(date: Date): String = formatter().format(date)

    fun parse(value: String): Date = formatter().parse(value) ?: Date()
}

fun Transaction.toBackup(): TransactionBackup = TransactionBackup(
    id = id,
    title = title,
    amount = amount,
    category = category,
    type = type.name,
    date = IsoDate.format(date),
    categoryIcon = categoryIcon,
    note = note,
    linkedLoanId = linkedLoanId,
    linkedChitFundId = linkedChitFundId,
    linkedInstallmentNumber = linkedInstallmentNumber,
    linkedDebtId = linkedDebtId,
    lastModified = IsoDate.format(lastModified),
    categoryId = categoryId
)

fun TransactionBackup.toEntity(): Transaction = Transaction(
    id = id,
    title = title,
    amount = amount,
    category = category,
    type = CategoryType.valueOf(type),
    date = IsoDate.parse(date),
    categoryIcon = categoryIcon,
    note = note,
    linkedLoanId = linkedLoanId,
    linkedChitFundId = linkedChitFundId,
    linkedInstallmentNumber = linkedInstallmentNumber,
    linkedDebtId = linkedDebtId,
    lastModified = IsoDate.parse(lastModified),
    categoryId = categoryId
)

fun Category.toBackup(): CategoryBackup = CategoryBackup(
    id = id,
    name = name,
    icon = icon,
    type = type.name,
    isSystemDefined = isSystemDefined,
    budgetAmount = budgetAmount,
    description = description,
    parentId = parentId,
    isArchived = isArchived
)

fun CategoryBackup.toEntity(): Category = Category(
    id = id,
    name = name,
    icon = icon,
    type = CategoryType.valueOf(type),
    isSystemDefined = isSystemDefined,
    budgetAmount = budgetAmount,
    description = description,
    parentId = parentId,
    isArchived = isArchived
)

fun Loan.toBackup(): LoanBackup = LoanBackup(
    id = id,
    name = name,
    type = type.name,
    installmentAmount = installmentAmount,
    startDate = IsoDate.format(startDate),
    numberOfInstallments = numberOfInstallments,
    lender = lender,
    principalAmount = principalAmount,
    paidInstallments = paidInstallments,
    penalties = penalties,
    note = note,
    foreclosedDate = foreclosedDate?.let { IsoDate.format(it) },
    foreclosureOutstandingAmount = foreclosureOutstandingAmount,
    foreclosureFee = foreclosureFee
)

fun LoanBackup.toEntity(): Loan = Loan(
    id = id,
    name = name,
    type = LoanType.valueOf(type),
    installmentAmount = installmentAmount,
    startDate = IsoDate.parse(startDate),
    numberOfInstallments = numberOfInstallments,
    lender = lender,
    principalAmount = principalAmount,
    paidInstallments = paidInstallments,
    penalties = penalties,
    note = note,
    foreclosedDate = foreclosedDate?.let { IsoDate.parse(it) },
    foreclosureOutstandingAmount = foreclosureOutstandingAmount,
    foreclosureFee = foreclosureFee
)

fun ChitFund.toBackup(): ChitFundBackup = ChitFundBackup(
    id = id,
    name = name,
    monthlyContribution = monthlyContribution,
    chitValue = chitValue,
    startDate = IsoDate.format(startDate),
    numberOfMonths = numberOfMonths,
    organizer = organizer,
    paidContributions = paidContributions,
    payoutMonth = payoutMonth,
    payoutAmount = payoutAmount,
    penalties = penalties,
    note = note,
    commissionAmount = commissionAmount,
    discountBidAmount = discountBidAmount,
    dueDateMode = dueDateMode.name,
    dueDateWeekday = dueDateWeekday,
    dueDateWeekOfMonth = dueDateWeekOfMonth?.name
)

fun ChitFundBackup.toEntity(): ChitFund = ChitFund(
    id = id,
    name = name,
    monthlyContribution = monthlyContribution,
    chitValue = chitValue,
    startDate = IsoDate.parse(startDate),
    numberOfMonths = numberOfMonths,
    organizer = organizer,
    paidContributions = paidContributions,
    payoutMonth = payoutMonth,
    payoutAmount = payoutAmount,
    penalties = penalties,
    note = note,
    commissionAmount = commissionAmount,
    discountBidAmount = discountBidAmount,
    dueDateMode = runCatching { ChitDueDateMode.valueOf(dueDateMode) }.getOrDefault(ChitDueDateMode.FIXED_DATE),
    dueDateWeekday = dueDateWeekday,
    dueDateWeekOfMonth = dueDateWeekOfMonth?.let { runCatching { ChitWeekOfMonth.valueOf(it) }.getOrNull() }
)

fun Debt.toBackup(): DebtBackup = DebtBackup(
    id = id,
    personName = personName,
    direction = direction.name,
    amount = amount,
    date = IsoDate.format(date),
    amountRepaid = amountRepaid,
    note = note,
    isSettled = isSettled,
    settledDate = settledDate?.let { IsoDate.format(it) }
)

fun DebtBackup.toEntity(): Debt = Debt(
    id = id,
    personName = personName,
    direction = DebtDirection.valueOf(direction),
    amount = amount,
    date = IsoDate.parse(date),
    amountRepaid = amountRepaid,
    note = note,
    isSettled = isSettled,
    settledDate = settledDate?.let { IsoDate.parse(it) }
)
