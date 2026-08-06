package com.lazycoder.expensemonitor.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lazycoder.expensemonitor.ui.screens.applock.PinSetupScreen
import com.lazycoder.expensemonitor.ui.screens.backup.BackupRestoreScreen
import com.lazycoder.expensemonitor.ui.screens.budget.BudgetProgressScreen
import com.lazycoder.expensemonitor.ui.screens.budget.BudgetSetupScreen
import com.lazycoder.expensemonitor.ui.screens.calendar.CalendarScreen
import com.lazycoder.expensemonitor.ui.screens.categories.ManageCategoriesScreen
import com.lazycoder.expensemonitor.ui.screens.debts.addedit.AddEditDebtScreen
import com.lazycoder.expensemonitor.ui.screens.debts.detail.DebtDetailScreen
import com.lazycoder.expensemonitor.ui.screens.debts.history.DebtCompletedHistoryScreen
import com.lazycoder.expensemonitor.ui.screens.emi.addedit.AddEditChitFundScreen
import com.lazycoder.expensemonitor.ui.screens.emi.addedit.AddEditLoanScreen
import com.lazycoder.expensemonitor.ui.screens.emi.detail.ChitFundDetailScreen
import com.lazycoder.expensemonitor.ui.screens.emi.detail.LoanDetailScreen
import com.lazycoder.expensemonitor.ui.screens.emi.history.EmiCompletedHistoryScreen
import com.lazycoder.expensemonitor.ui.screens.profile.ProfileScreen
import com.lazycoder.expensemonitor.ui.screens.reports.ReportsScreen
import com.lazycoder.expensemonitor.ui.screens.reports.history.EmiChitHistoryMonthDetailScreen
import com.lazycoder.expensemonitor.ui.screens.reports.history.EmiChitHistoryScreen
import com.lazycoder.expensemonitor.ui.screens.settings.SettingsScreen
import com.lazycoder.expensemonitor.ui.screens.transactions.TransactionsViewModel
import com.lazycoder.expensemonitor.ui.screens.transactions.addedit.AddEditTransactionScreen
import com.lazycoder.expensemonitor.ui.screens.transactions.search.SearchScreen
import com.lazycoder.expensemonitor.ui.screens.transactions.search.SelectCategoriesScreen

@Composable
fun AppNavHost() {
    val rootNavController = rememberNavController()

    NavHost(navController = rootNavController, startDestination = RootDestination.MainTabs) {
        composable<RootDestination.MainTabs> {
            MainTabsScreen(
                rootNavController = rootNavController,
                onAddTransaction = { rootNavController.navigate(RootDestination.AddEditTransaction()) },
                onEditTransaction = { id -> rootNavController.navigate(RootDestination.AddEditTransaction(id)) },
                onOpenCalendar = { rootNavController.navigate(RootDestination.Calendar) },
                onOpenSearch = { rootNavController.navigate(RootDestination.Search) },
                onAddLoan = { rootNavController.navigate(RootDestination.AddEditLoan()) },
                onAddChitFund = { rootNavController.navigate(RootDestination.AddEditChitFund()) },
                onOpenLoanDetail = { loanId -> rootNavController.navigate(RootDestination.LoanDetail(loanId)) },
                onOpenChitFundDetail = { chitFundId ->
                    rootNavController.navigate(RootDestination.ChitFundDetail(chitFundId))
                },
                onOpenEmiHistory = { rootNavController.navigate(RootDestination.EmiCompletedHistory) },
                onOpenReports = { rootNavController.navigate(RootDestination.Reports) },
                onAddDebt = { rootNavController.navigate(RootDestination.AddEditDebt()) },
                onOpenDebtDetail = { debtId -> rootNavController.navigate(RootDestination.DebtDetail(debtId)) },
                onOpenDebtHistory = { rootNavController.navigate(RootDestination.DebtCompletedHistory) },
                onOpenProfile = { rootNavController.navigate(RootDestination.Profile) }
            )
        }
        composable<RootDestination.AddEditTransaction> {
            AddEditTransactionScreen(
                onDone = { rootNavController.popBackStack() },
                onBack = { rootNavController.popBackStack() }
            )
        }
        composable<RootDestination.Calendar> {
            val mainTabsEntry = remember(rootNavController) {
                rootNavController.getBackStackEntry(RootDestination.MainTabs)
            }
            val transactionsViewModel: TransactionsViewModel = hiltViewModel(mainTabsEntry)
            CalendarScreen(
                viewModel = transactionsViewModel,
                onBack = { rootNavController.popBackStack() },
                onDaySelected = { rootNavController.popBackStack() }
            )
        }
        composable<RootDestination.Search> {
            val mainTabsEntry = remember(rootNavController) {
                rootNavController.getBackStackEntry(RootDestination.MainTabs)
            }
            val transactionsViewModel: TransactionsViewModel = hiltViewModel(mainTabsEntry)
            SearchScreen(
                viewModel = transactionsViewModel,
                onBack = { rootNavController.popBackStack() },
                onSelectCategories = { rootNavController.navigate(RootDestination.SelectCategories) }
            )
        }
        composable<RootDestination.SelectCategories> {
            val mainTabsEntry = remember(rootNavController) {
                rootNavController.getBackStackEntry(RootDestination.MainTabs)
            }
            val transactionsViewModel: TransactionsViewModel = hiltViewModel(mainTabsEntry)
            SelectCategoriesScreen(
                viewModel = transactionsViewModel,
                onDone = { rootNavController.popBackStack() }
            )
        }
        composable<RootDestination.AddEditLoan> {
            AddEditLoanScreen(
                onDone = { rootNavController.popBackStack() },
                onBack = { rootNavController.popBackStack() }
            )
        }
        composable<RootDestination.AddEditChitFund> {
            AddEditChitFundScreen(
                onDone = { rootNavController.popBackStack() },
                onBack = { rootNavController.popBackStack() }
            )
        }
        composable<RootDestination.LoanDetail> {
            LoanDetailScreen(
                onBack = { rootNavController.popBackStack() },
                onEdit = { loanId -> rootNavController.navigate(RootDestination.AddEditLoan(loanId)) }
            )
        }
        composable<RootDestination.ChitFundDetail> {
            ChitFundDetailScreen(
                onBack = { rootNavController.popBackStack() },
                onEdit = { chitFundId -> rootNavController.navigate(RootDestination.AddEditChitFund(chitFundId)) }
            )
        }
        composable<RootDestination.EmiCompletedHistory> {
            EmiCompletedHistoryScreen(onBack = { rootNavController.popBackStack() })
        }
        composable<RootDestination.Reports> {
            ReportsScreen(
                onBack = { rootNavController.popBackStack() },
                onOpenEmiChitHistory = { rootNavController.navigate(RootDestination.EmiChitHistory) },
                onOpenBudgetPlan = { rootNavController.navigate(RootDestination.BudgetProgress) },
                onEditTransaction = { id -> rootNavController.navigate(RootDestination.AddEditTransaction(id)) }
            )
        }
        composable<RootDestination.EmiChitHistory> {
            EmiChitHistoryScreen(
                onBack = { rootNavController.popBackStack() },
                onOpenMonth = { year, month ->
                    rootNavController.navigate(RootDestination.EmiChitHistoryMonthDetail(year, month))
                }
            )
        }
        composable<RootDestination.EmiChitHistoryMonthDetail> {
            EmiChitHistoryMonthDetailScreen(onBack = { rootNavController.popBackStack() })
        }
        composable<RootDestination.AddEditDebt> {
            AddEditDebtScreen(
                onDone = { rootNavController.popBackStack() },
                onBack = { rootNavController.popBackStack() }
            )
        }
        composable<RootDestination.DebtDetail> {
            DebtDetailScreen(
                onBack = { rootNavController.popBackStack() },
                onEdit = { debtId -> rootNavController.navigate(RootDestination.AddEditDebt(debtId)) }
            )
        }
        composable<RootDestination.DebtCompletedHistory> {
            DebtCompletedHistoryScreen(onBack = { rootNavController.popBackStack() })
        }
        composable<RootDestination.Settings> {
            SettingsScreen(
                onBack = { rootNavController.popBackStack() },
                onOpenPinSetup = { rootNavController.navigate(RootDestination.PinSetup) }
            )
        }
        composable<RootDestination.BackupRestore> {
            BackupRestoreScreen(onBack = { rootNavController.popBackStack() })
        }
        composable<RootDestination.PinSetup> {
            PinSetupScreen(
                onDone = { rootNavController.popBackStack() },
                onCancel = { rootNavController.popBackStack() }
            )
        }
        composable<RootDestination.Profile> {
            ProfileScreen(
                onBack = { rootNavController.popBackStack() },
                onOpenBudgetSetup = { rootNavController.navigate(RootDestination.BudgetSetup) },
                onOpenBudgetProgress = { rootNavController.navigate(RootDestination.BudgetProgress) },
                onOpenBackupRestore = { rootNavController.navigate(RootDestination.BackupRestore) },
                onOpenManageCategories = { rootNavController.navigate(RootDestination.ManageCategories) },
                onOpenSettings = { rootNavController.navigate(RootDestination.Settings) }
            )
        }
        composable<RootDestination.ManageCategories> {
            ManageCategoriesScreen(onBack = { rootNavController.popBackStack() })
        }
        composable<RootDestination.BudgetSetup> {
            BudgetSetupScreen(
                onDone = { rootNavController.popBackStack() },
                onCancel = { rootNavController.popBackStack() }
            )
        }
        composable<RootDestination.BudgetProgress> {
            BudgetProgressScreen(
                onBack = { rootNavController.popBackStack() },
                onEditPlan = { rootNavController.navigate(RootDestination.BudgetSetup) }
            )
        }
    }
}
