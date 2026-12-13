package com.lazycoder.expensemonitor.data.backup

import com.lazycoder.expensemonitor.data.local.entity.InstallmentPenalty
import kotlinx.serialization.Serializable

/** Every field here — right down to the top-level lists/settings — defaults to
 * empty/null, per spec's backward-compatibility rule: a field added later is always
 * optional with a safe default, so an older backup file never hard-fails to import. */
@Serializable
data class BackupData(
    val transactions: List<TransactionBackup> = emptyList(),
    val categories: List<CategoryBackup> = emptyList(),
    val loans: List<LoanBackup> = emptyList(),
    val chitFunds: List<ChitFundBackup> = emptyList(),
    val debts: List<DebtBackup> = emptyList(),
    val settings: SettingsBackup? = null
)

@Serializable
data class TransactionBackup(
    val id: String,
    val title: String,
    val amount: Double,
    val category: String,
    val type: String,
    val date: String,
    val categoryIcon: String,
    val note: String? = null,
    val linkedLoanId: String? = null,
    val linkedChitFundId: String? = null,
    val linkedInstallmentNumber: Int? = null,
    val linkedDebtId: String? = null,
    val lastModified: String,
    val categoryId: String? = null
)

@Serializable
data class CategoryBackup(
    val id: String,
    val name: String,
    val icon: String,
    val type: String,
    val isSystemDefined: Boolean = false,
    val budgetAmount: Double? = null,
    val description: String? = null,
    val parentId: String? = null,
    val isArchived: Boolean = false
)

@Serializable
data class LoanBackup(
    val id: String,
    val name: String,
    val type: String,
    val installmentAmount: Double,
    val startDate: String,
    val numberOfInstallments: Int,
    val lender: String? = null,
    val principalAmount: Double = 0.0,
    val paidInstallments: List<Int> = emptyList(),
    val penalties: List<InstallmentPenalty> = emptyList(),
    val note: String? = null,
    val foreclosedDate: String? = null,
    val foreclosureOutstandingAmount: Double? = null,
    val foreclosureFee: Double? = null
)

@Serializable
data class ChitFundBackup(
    val id: String,
    val name: String,
    val monthlyContribution: Double,
    val chitValue: Double,
    val startDate: String,
    val numberOfMonths: Int,
    val organizer: String? = null,
    val paidContributions: List<Int> = emptyList(),
    val payoutMonth: Int? = null,
    val payoutAmount: Double? = null,
    val penalties: List<InstallmentPenalty> = emptyList(),
    val note: String? = null,
    val commissionAmount: Double? = null,
    val discountBidAmount: Double? = null,
    val dueDateMode: String = "FIXED_DATE",
    val dueDateWeekday: Int? = null,
    val dueDateWeekOfMonth: String? = null
)

@Serializable
data class DebtBackup(
    val id: String,
    val personName: String,
    val direction: String,
    val amount: Double,
    val date: String,
    val amountRepaid: Double = 0.0,
    val note: String? = null,
    val isSettled: Boolean = false,
    val settledDate: String? = null
)

/** Deliberately partial per spec §5.13 — never includes appLockEnabled (§5.2's hard
 * rule: a restore must never be able to set it true with no PIN behind it). Every field
 * is individually nullable so an absent one means "leave the device's current value
 * untouched", not "reset to a default". */
@Serializable
data class SettingsBackup(
    val themeId: String? = null,
    val debtsTabEnabled: Boolean? = null,
    val emiRemindersEnabled: Boolean? = null,
    val emiRemindersLoansEnabled: Boolean? = null,
    val emiRemindersCreditCardsEnabled: Boolean? = null,
    val emiRemindersChitFundsEnabled: Boolean? = null,
    val emiRemindersLeadDays: Int? = null,
    val emiRemindersTimeHour: Int? = null,
    val emiRemindersTimeMinute: Int? = null
)
