package com.lazycoder.expensemonitor.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.lazycoder.expensemonitor.data.local.entity.ChitFund
import com.lazycoder.expensemonitor.data.local.entity.Loan
import com.lazycoder.expensemonitor.data.local.entity.LoanType
import com.lazycoder.expensemonitor.data.preferences.UserPreferencesRepository
import com.lazycoder.expensemonitor.data.repository.ChitFundRepository
import com.lazycoder.expensemonitor.data.repository.LoanRepository
import com.lazycoder.expensemonitor.domain.InstallmentScheduler
import com.lazycoder.expensemonitor.domain.InstallmentStatus
import com.lazycoder.expensemonitor.domain.dueDateFor
import com.lazycoder.expensemonitor.domain.nextDueContribution
import com.lazycoder.expensemonitor.domain.nextDueInstallment
import com.lazycoder.expensemonitor.domain.statusForInstallment
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn

private const val REMINDER_TAG = "emi_reminder"

private data class ReminderToggles(
    val enabled: Boolean,
    val loans: Boolean,
    val creditCards: Boolean,
    val chitFunds: Boolean
)

private data class ReminderSchedule(val leadDays: Int, val hour: Int, val minute: Int)

private data class LoanChitData(val loans: List<Loan>, val chitFunds: List<ChitFund>)

/** Rebuilds the entire EMI Reminders notification schedule from scratch (spec §8: "cancel
 * everything currently scheduled, then re-evaluate every loan and chit fund from their
 * current state" — never diff/patch) whenever Loan/ChitFund data changes, whenever the
 * relevant Settings change, or on every app foreground. Loan/ChitFund mutations are
 * covered "for free" by reacting to LoanRepository/ChitFundRepository's already-reactive
 * Room Flows — no need to hook AddEditLoanViewModel.save, MarkInstallmentPaidUseCase, or
 * any delete flow individually. */
@Singleton
class EmiReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val loanRepository: LoanRepository,
    private val chitFundRepository: ChitFundRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Forces a rebuild against already-known data/settings even when neither actually
    // changed — the one trigger Flow-reactivity alone can't cover: a day passing while
    // backgrounded can flip a Pending installment to Overdue with no row mutation at all.
    private val foregroundTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }

    fun start() {
        val dataFlow = combine(loanRepository.observeAll(), chitFundRepository.observeAll(), ::LoanChitData)
        val settingsFlow = combine(
            combine(
                userPreferencesRepository.emiRemindersEnabled,
                userPreferencesRepository.emiRemindersLoansEnabled,
                userPreferencesRepository.emiRemindersCreditCardsEnabled,
                userPreferencesRepository.emiRemindersChitFundsEnabled,
                ::ReminderToggles
            ),
            combine(
                userPreferencesRepository.emiRemindersLeadDays,
                userPreferencesRepository.emiRemindersTimeHour,
                userPreferencesRepository.emiRemindersTimeMinute,
                ::ReminderSchedule
            ),
            ::Pair
        )

        combine(dataFlow, settingsFlow, foregroundTrigger) { data, settings, _ ->
            rebuild(data.loans, data.chitFunds, settings.first, settings.second)
        }.launchIn(scope)
    }

    fun rebuildNow() {
        foregroundTrigger.tryEmit(Unit)
    }

    private fun rebuild(loans: List<Loan>, chitFunds: List<ChitFund>, toggles: ReminderToggles, schedule: ReminderSchedule) {
        WorkManager.getInstance(context).cancelAllWorkByTag(REMINDER_TAG)
        if (!toggles.enabled) return

        loans.forEach { loan ->
            val typeEnabled = if (loan.type == LoanType.LOAN) toggles.loans else toggles.creditCards
            if (!typeEnabled) return@forEach
            val number = loan.nextDueInstallment ?: return@forEach
            scheduleReminder(
                uniqueName = "emi_reminder_loan_${loan.id}",
                notificationId = loan.id.hashCode(),
                name = loan.name,
                dueDate = InstallmentScheduler.dueDate(loan.startDate, number),
                status = loan.statusForInstallment(number),
                schedule = schedule
            )
        }

        if (toggles.chitFunds) {
            chitFunds.forEach { chitFund ->
                val number = chitFund.nextDueContribution ?: return@forEach
                scheduleReminder(
                    uniqueName = "emi_reminder_chitfund_${chitFund.id}",
                    notificationId = chitFund.id.hashCode(),
                    name = chitFund.name,
                    dueDate = chitFund.dueDateFor(number),
                    status = chitFund.statusForInstallment(number),
                    schedule = schedule
                )
            }
        }
    }

    private fun scheduleReminder(
        uniqueName: String,
        notificationId: Int,
        name: String,
        dueDate: Date,
        status: InstallmentStatus,
        schedule: ReminderSchedule
    ) {
        val (title, body, triggerTime) = when (status) {
            InstallmentStatus.PENDING -> Triple(
                "Payment Due Soon",
                "$name is ${dueSoonPhrase(schedule.leadDays)}.",
                atTimeOfDay(addDays(dueDate, -schedule.leadDays), schedule.hour, schedule.minute)
            )
            InstallmentStatus.OVERDUE -> Triple(
                "Payment Overdue",
                "$name's payment is overdue.",
                atTimeOfDay(addDays(dueDate, 1), schedule.hour, schedule.minute)
            )
            InstallmentStatus.PAID -> return
        }

        if (triggerTime.before(Date())) return

        val data = Data.Builder()
            .putString(EmiReminderWorker.KEY_TITLE, title)
            .putString(EmiReminderWorker.KEY_BODY, body)
            .putInt(EmiReminderWorker.KEY_NOTIFICATION_ID, notificationId)
            .build()

        val request = OneTimeWorkRequestBuilder<EmiReminderWorker>()
            .setInitialDelay(triggerTime.time - System.currentTimeMillis(), TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag(REMINDER_TAG)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, request)
    }

    private fun dueSoonPhrase(leadDays: Int): String = when (leadDays) {
        0 -> "due today"
        1 -> "due tomorrow"
        else -> "due in $leadDays days"
    }

    private fun addDays(date: Date, days: Int): Date =
        Calendar.getInstance().apply { time = date; add(Calendar.DAY_OF_MONTH, days) }.time

    private fun atTimeOfDay(date: Date, hour: Int, minute: Int): Date =
        Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
}
