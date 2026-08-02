package com.lazycoder.expensemonitor.navigation


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

// Tab-level destinations — live inside MainTabsScreen's inner NavHost, under the
// persistent bottom NavigationBar.
sealed interface AppDestination {
    @Serializable
    data object Home : AppDestination

    @Serializable
    data object Transactions : AppDestination

    @Serializable
    data object Emi : AppDestination

    @Serializable
    data object Debts : AppDestination
}

// Root-level destinations — the outermost NavHost in AppNavHost. AddEditTransaction is
// a sibling of MainTabs here, not nested inside it, so it renders as a full screen with
// no bottom tab bar, matching the iOS modal-sheet presentation.
sealed interface RootDestination {
    @Serializable
    data object MainTabs : RootDestination

    @Serializable
    data class AddEditTransaction(val transactionId: String? = null) : RootDestination

    @Serializable
    data object Calendar : RootDestination

    @Serializable
    data object Search : RootDestination

    @Serializable
    data object SelectCategories : RootDestination

    @Serializable
    data class AddEditLoan(val loanId: String? = null) : RootDestination

    @Serializable
    data class AddEditChitFund(val chitFundId: String? = null) : RootDestination

    @Serializable
    data class LoanDetail(val loanId: String) : RootDestination

    @Serializable
    data class ChitFundDetail(val chitFundId: String) : RootDestination

    @Serializable
    data object EmiCompletedHistory : RootDestination

    @Serializable
    data object Reports : RootDestination

    @Serializable
    data object EmiChitHistory : RootDestination

    @Serializable
    data class EmiChitHistoryMonthDetail(val year: Int, val month: Int) : RootDestination

    @Serializable
    data class AddEditDebt(val debtId: String? = null) : RootDestination

    @Serializable
    data class DebtDetail(val debtId: String) : RootDestination

    @Serializable
    data object DebtCompletedHistory : RootDestination

    @Serializable
    data object Settings : RootDestination

    @Serializable
    data object BackupRestore : RootDestination

    @Serializable
    data object PinSetup : RootDestination

    @Serializable
    data object Profile : RootDestination

    @Serializable
    data object ManageCategories : RootDestination

    @Serializable
    data object BudgetSetup : RootDestination

    @Serializable
    data object BudgetProgress : RootDestination
}

data class TabItem(
    val route: AppDestination,
    val label: String,
    val icon: ImageVector
)

val bottomNavTabs = listOf(
    TabItem(AppDestination.Home, "Home", Icons.Filled.Home),
    TabItem(AppDestination.Transactions, "Transactions", Icons.Filled.SwapVert),
    TabItem(AppDestination.Emi, "EMI", Icons.Filled.CreditCard)
)

val debtsTab = TabItem(AppDestination.Debts, "Debts", Icons.Filled.People)