package com.lazycoder.expensemonitor.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.ui.components.CategoryIconBadge
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.ui.theme.IncomeGreen
import com.lazycoder.expensemonitor.util.CurrencyFormatter

@Composable
fun HomeScreen(
    onViewAllTransactions: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // Re-fires every time Home re-enters composition (e.g. returning from Profile), even
    // though the underlying ViewModel instance survives navigating away and back — same
    // seed-on-entry shape as TransactionsViewModel.onSearchScreenEntered().
    LaunchedEffect(Unit) {
        viewModel.onScreenEntered()
    }

    // MainTabsScreen's outer Scaffold already reserves the real bottom-bar space, so
    // this Scaffold must not reserve the bottom safeDrawing inset again (that showed as
    // a blank gap above the tab bar) — but it's still the only Scaffold reserving the
    // top status-bar inset, since MainTabsScreen's own contentWindowInsets is fully
    // zeroed and nothing else in this screen pads for it.
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            HomeHeader(state = state, onOpenReports = onOpenReports, onOpenProfile = onOpenProfile)
            NetBalanceCard(
                state = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            )
            EmiChitSummaryCard(
                state = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            )
            DebtsSummaryCard(
                state = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            )
            RecentTransactionsCard(
                transactions = state.recentTransactions,
                onViewAll = onViewAllTransactions,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun HomeHeader(state: HomeUiState, onOpenReports: () -> Unit, onOpenProfile: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.clickable(onClick = onOpenProfile),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                val photoBitmap = state.photo?.asImageBitmap()
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (state.initials != null) {
                            Text(
                                state.initials,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = state.greetingPrefix,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = state.greetingName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        IconButton(onClick = onOpenReports) {
            Icon(Icons.Filled.BarChart, tint = MaterialTheme.colorScheme.primary, contentDescription = "Reports")
        }
    }
}

@Composable
private fun NetBalanceCard(state: HomeUiState, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "Net Balance",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = CurrencyFormatter.format(state.netBalance),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BalanceChip(
                    label = "Income",
                    amount = state.totalIncome,
                    color = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )
                BalanceChip(
                    label = "Expense",
                    amount = state.totalExpense,
                    color = ExpenseRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BalanceChip(label: String, amount: Double, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            Text(
                text = CurrencyFormatter.format(amount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun EmiChitSummaryCard(state: HomeUiState, modifier: Modifier = Modifier) {
    if (!state.hasLoans && !state.hasCreditCards && !state.hasChitFunds) return
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("EMI & Chit Funds", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.hasLoans) SummaryTypeRow("Loans", due = state.loanDue, paid = state.loanPaid)
                if (state.hasCreditCards) SummaryTypeRow("Credit Cards", due = state.creditCardDue, paid = state.creditCardPaid)
                if (state.hasChitFunds) SummaryTypeRow("Chit Funds", due = state.chitFundDue, paid = state.chitFundPaid)
            }
        }
    }
}

// Replaces the old flat "Due" (red) / "Paid" (green) two-column layout — shown
// side-by-side and equally bold, it read like a scoreboard/comparison at a glance rather
// than what the two numbers actually are: this month's remaining obligation and this
// month's already-paid amount. A progress bar directly answers "how much of this month's
// EMI/chit burden is settled" instead of making the user do that subtraction themselves.
@Composable
private fun SummaryTypeRow(label: String, due: Double, paid: Double) {
    val total = due + paid
    // No due and nothing paid this month (e.g. between due dates) reads as "all clear",
    // not "0% paid" — an empty red-looking bar there would be misleading.
    val fraction = if (total > 0) (paid / total).toFloat().coerceIn(0f, 1f) else 1f

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                "${CurrencyFormatter.format(paid)} of ${CurrencyFormatter.format(total)} paid",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            color = IncomeGreen,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        if (due > 0) {
            Text(
                "${CurrencyFormatter.format(due)} due",
                style = MaterialTheme.typography.labelSmall,
                color = ExpenseRed,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun DebtsSummaryCard(state: HomeUiState, modifier: Modifier = Modifier) {
    if (!state.debtsTabEnabled) return
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Debts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BalanceChip(
                    label = "Owed to Me",
                    amount = state.owedToMeTotal,
                    color = IncomeGreen,
                    modifier = Modifier.weight(1f)
                )
                BalanceChip(
                    label = "Owed by Me",
                    amount = state.owedByMeTotal,
                    color = ExpenseRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RecentTransactionsCard(
    transactions: List<Transaction>,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onViewAll) { Text("View All") }
            }
            if (transactions.isEmpty()) {
                Text(
                    "No transactions yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            } else {
                transactions.forEach { transaction ->
                    HomeTransactionRow(transaction)
                }
            }
        }
    }
}

@Composable
private fun HomeTransactionRow(transaction: Transaction) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            CategoryIconBadge(icon = transaction.categoryIcon)
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    transaction.title.ifBlank { transaction.category },
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    transaction.category,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        val amountColor = if (transaction.type == CategoryType.INCOME) IncomeGreen else ExpenseRed
        Text(
            text = CurrencyFormatter.format(transaction.amount),
            color = amountColor,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1
        )
    }
}
