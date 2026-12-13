package com.lazycoder.expensemonitor.data.repository

import androidx.room.withTransaction
import com.lazycoder.expensemonitor.data.backup.BackupData
import com.lazycoder.expensemonitor.data.backup.IsoDate
import com.lazycoder.expensemonitor.data.backup.SettingsBackup
import com.lazycoder.expensemonitor.data.backup.categoriesAfterRestore
import com.lazycoder.expensemonitor.data.backup.toBackup
import com.lazycoder.expensemonitor.data.backup.toEntity
import com.lazycoder.expensemonitor.data.local.AppDatabase
import com.lazycoder.expensemonitor.data.local.dao.CategoryDao
import com.lazycoder.expensemonitor.data.local.dao.ChitFundDao
import com.lazycoder.expensemonitor.data.local.dao.DebtDao
import com.lazycoder.expensemonitor.data.local.dao.LoanDao
import com.lazycoder.expensemonitor.data.local.dao.TransactionDao
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.ui.theme.AppThemePreset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

data class BackupExport(val data: BackupData, val startDate: Date, val endDate: Date)

data class ExportedBackup(val filename: String, val json: String)

private val exportJsonFormat = Json { prettyPrint = true; ignoreUnknownKeys = true }

/** No interface — nothing here needs swapping out, same pragmatic call already made for
 * MarkInstallmentPaidUseCase (Phase 4) and EmiReminderScheduler (Phase 8). */
@Singleton
class BackupRepository @Inject constructor(
    private val appDatabase: AppDatabase,
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val categoryRepository: CategoryRepository,
    private val loanDao: LoanDao,
    private val chitFundDao: ChitFundDao,
    private val debtDao: DebtDao,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    suspend fun buildBackup(): BackupExport {
        val transactions = transactionDao.getAll()
        val categories = categoryRepository.fetchAll()
        val loans = loanDao.getAll()
        val chitFunds = chitFundDao.getAll()
        val debts = debtDao.getAll()

        val data = BackupData(
            transactions = transactions.map { it.toBackup() },
            categories = categories.map { it.toBackup() },
            loans = loans.map { it.toBackup() },
            chitFunds = chitFunds.map { it.toBackup() },
            debts = debts.map { it.toBackup() },
            settings = currentSettingsSnapshot()
        )

        val (start, end) = entityDateRange(transactions, loans, chitFunds, debts)
        return BackupExport(data, start, end)
    }

    /** Shared by manual export (BackupRestoreViewModel) and automatic export
     * (AutoBackupWorker) — one source of truth for the JSON encoding + filename
     * convention, so both paths always produce identically-shaped backup files. */
    suspend fun exportJson(): ExportedBackup {
        val export = buildBackup()
        val filename = "ExpenseMonitor-Backup-${formatBackupDate(export.startDate)}-to-${formatBackupDate(export.endDate)}.json"
        return ExportedBackup(filename, exportJsonFormat.encodeToString(BackupData.serializer(), export.data))
    }

    /** Wipes and reinserts all 5 tables as one atomic transaction (spec: "wipe every
     * table, then insert everything"), then applies only the settings fields actually
     * present in the backup — appLockEnabled is never one of them (spec §5.2's hard
     * rule). EmiReminderScheduler needs no explicit nudge here: it already reacts to
     * LoanRepository/ChitFundRepository's Room Flows, so this wipe+reinsert triggers a
     * fresh reminder rebuild on its own. */
    suspend fun restore(data: BackupData) {
        appDatabase.withTransaction {
            transactionDao.deleteAll()
            categoryDao.deleteAll()
            loanDao.deleteAll()
            chitFundDao.deleteAll()
            debtDao.deleteAll()

            transactionDao.insertAll(data.transactions.map { it.toEntity() })
            categoryDao.insertAll(categoriesAfterRestore(data.categories.map { it.toEntity() }))
            loanDao.insertAll(data.loans.map { it.toEntity() })
            chitFundDao.insertAll(data.chitFunds.map { it.toEntity() })
            debtDao.insertAll(data.debts.map { it.toEntity() })
        }

        data.settings?.let { settings ->
            settings.themeId?.let { userPreferencesRepository.setThemePreset(AppThemePreset.fromId(it)) }
            settings.debtsTabEnabled?.let { userPreferencesRepository.setDebtsTabEnabled(it) }
            settings.emiRemindersEnabled?.let { userPreferencesRepository.setEmiRemindersEnabled(it) }
            settings.emiRemindersLoansEnabled?.let { userPreferencesRepository.setEmiRemindersLoansEnabled(it) }
            settings.emiRemindersCreditCardsEnabled?.let { userPreferencesRepository.setEmiRemindersCreditCardsEnabled(it) }
            settings.emiRemindersChitFundsEnabled?.let { userPreferencesRepository.setEmiRemindersChitFundsEnabled(it) }
            settings.emiRemindersLeadDays?.let { userPreferencesRepository.setEmiRemindersLeadDays(it) }
            val hour = settings.emiRemindersTimeHour
            val minute = settings.emiRemindersTimeMinute
            if (hour != null && minute != null) {
                userPreferencesRepository.setEmiRemindersTime(hour, minute)
            }
        }
    }

    /** Same "earliest to latest dated record" computation as buildBackup(), operating on
     * a parsed BackupData instead of raw entities — used for the import confirmation
     * dialog's summary before anything is actually restored. */
    fun computeDateRange(data: BackupData): Pair<Date, Date> {
        val allDates = buildList {
            addAll(data.transactions.map { IsoDate.parse(it.date) })
            addAll(data.loans.map { IsoDate.parse(it.startDate) })
            addAll(data.chitFunds.map { IsoDate.parse(it.startDate) })
            addAll(data.debts.map { IsoDate.parse(it.date) })
        }
        val now = Date()
        return (allDates.minOrNull() ?: now) to (allDates.maxOrNull() ?: now)
    }

    private suspend fun currentSettingsSnapshot(): SettingsBackup = SettingsBackup(
        themeId = userPreferencesRepository.themePreset.first().id,
        debtsTabEnabled = userPreferencesRepository.debtsTabEnabled.first(),
        emiRemindersEnabled = userPreferencesRepository.emiRemindersEnabled.first(),
        emiRemindersLoansEnabled = userPreferencesRepository.emiRemindersLoansEnabled.first(),
        emiRemindersCreditCardsEnabled = userPreferencesRepository.emiRemindersCreditCardsEnabled.first(),
        emiRemindersChitFundsEnabled = userPreferencesRepository.emiRemindersChitFundsEnabled.first(),
        emiRemindersLeadDays = userPreferencesRepository.emiRemindersLeadDays.first(),
        emiRemindersTimeHour = userPreferencesRepository.emiRemindersTimeHour.first(),
        emiRemindersTimeMinute = userPreferencesRepository.emiRemindersTimeMinute.first()
    )

    private fun entityDateRange(
        transactions: List<Transaction>,
        loans: List<Loan>,
        chitFunds: List<ChitFund>,
        debts: List<Debt>
    ): Pair<Date, Date> {
        val allDates = buildList {
            addAll(transactions.map { it.date })
            addAll(loans.map { it.startDate })
            addAll(chitFunds.map { it.startDate })
            addAll(debts.map { it.date })
        }
        val now = Date()
        return (allDates.minOrNull() ?: now) to (allDates.maxOrNull() ?: now)
    }
}

private fun formatBackupDate(date: Date): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
