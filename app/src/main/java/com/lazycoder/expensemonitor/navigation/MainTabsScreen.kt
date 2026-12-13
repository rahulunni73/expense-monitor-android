package com.lazycoder.expensemonitor.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lazycoder.expensemonitor.ui.screens.debts.DebtsScreen
import com.lazycoder.expensemonitor.ui.screens.emi.EmiScreen
import com.lazycoder.expensemonitor.ui.screens.home.HomeScreen
import com.lazycoder.expensemonitor.ui.screens.transactions.TransactionsScreen
import com.lazycoder.expensemonitor.ui.screens.transactions.TransactionsViewModel
import java.util.Calendar

@Composable
fun MainTabsScreen(
    rootNavController: NavController,
    onAddTransaction: () -> Unit,
    onEditTransaction: (String) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSearch: () -> Unit,
    onAddLoan: () -> Unit,
    onAddChitFund: () -> Unit,
    onOpenLoanDetail: (String) -> Unit,
    onOpenChitFundDetail: (String) -> Unit,
    onOpenEmiHistory: () -> Unit,
    onOpenReports: () -> Unit,
    onAddDebt: () -> Unit,
    onOpenDebtDetail: (String) -> Unit,
    onOpenDebtHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    appNavHostViewModel: AppNavHostViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val debtsTabEnabled by appNavHostViewModel.debtsTabEnabled.collectAsStateWithLifecycle()
    val tabs = if (debtsTabEnabled) bottomNavTabs + debtsTab else bottomNavTabs

    // Scoped to this MainTabs entry (not the default per-destination scope) so
    // CalendarScreen — a root-level sibling destination — can share the exact same
    // instance via the same backstack entry lookup, letting it read/write the
    // Transactions list's month/year/day filter directly instead of passing results
    // back through SavedStateHandle plumbing.
    val mainTabsEntry = remember(rootNavController) {
        rootNavController.getBackStackEntry(RootDestination.MainTabs)
    }
    val transactionsViewModel: TransactionsViewModel = hiltViewModel(mainTabsEntry)

    Scaffold(
        // Only bottomBar reserves system-bar space here — no topBar on this Scaffold,
        // and each tab screen (e.g. TransactionsScreen) owns its own header and
        // handles the status-bar inset itself. Without this, the unconsumed top inset
        // would get double-applied on top of each screen's own header spacing.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                tabs.forEach { tab ->
                    NavigationBarItem(
                        // Not by comparing class names: the release build shortens those.
                        selected = currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        // The default indicator color (secondaryContainer) is reused
                        // elsewhere for CategoryIconBadge's fill, so it's deliberately
                        // close in tone to the surface — fine there, but it left the
                        // selected-tab pill here nearly invisible against the bar's own
                        // background. Overriding just this item's indicator (not the
                        // shared ColorScheme role) keeps the badge fill untouched.
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<AppDestination.Home> {
                HomeScreen(
                    onOpenEntries = { bar, isDay ->
                        // transactionsViewModel is long-lived (scoped to the MainTabs
                        // backstack entry), so its filter is always set here, never assumed.
                        val start = Calendar.getInstance().apply { time = bar.start }
                        transactionsViewModel.onMonthSelected(start.get(Calendar.MONTH), start.get(Calendar.YEAR))
                        if (isDay) transactionsViewModel.onDaySelected(start.get(Calendar.DAY_OF_MONTH))
                        navController.navigate(AppDestination.Transactions) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenPayment = { payment ->
                        payment.loanId?.let(onOpenLoanDetail)
                        payment.chitFundId?.let(onOpenChitFundDetail)
                    },
                    onOpenReports = onOpenReports,
                    onOpenProfile = onOpenProfile
                )
            }
            composable<AppDestination.Transactions> {
                TransactionsScreen(
                    viewModel = transactionsViewModel,
                    onAddTransaction = onAddTransaction,
                    onEditTransaction = onEditTransaction,
                    onOpenCalendar = onOpenCalendar,
                    onOpenSearch = {
                        transactionsViewModel.onSearchScreenEntered()
                        onOpenSearch()
                    }
                )
            }
            composable<AppDestination.Emi> {
                EmiScreen(
                    onAddLoan = onAddLoan,
                    onAddChitFund = onAddChitFund,
                    onOpenLoanDetail = onOpenLoanDetail,
                    onOpenChitFundDetail = onOpenChitFundDetail,
                    onOpenHistory = onOpenEmiHistory
                )
            }
            composable<AppDestination.Debts> {
                DebtsScreen(
                    onAddDebt = onAddDebt,
                    onOpenDebtDetail = onOpenDebtDetail,
                    onOpenHistory = onOpenDebtHistory
                )
            }
        }
    }
}
