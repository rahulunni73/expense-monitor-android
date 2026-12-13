package com.lazycoder.expensemonitor.ui.screens.transactions

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.ui.components.MonthYearPickerDialog
import com.lazycoder.expensemonitor.ui.components.CategoryIconBadge
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.ui.theme.IncomeGreen
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.lazycoder.expensemonitor.domain.isSpending

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionsScreen(
    viewModel: TransactionsViewModel,
    onAddTransaction: () -> Unit,
    onEditTransaction: (String) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSearch: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    // Read again when the app comes back to the front, so yesterday's entries don't stay
    // under "Today" when it was left open overnight.
    var today by remember { mutableStateOf(Date()) }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { today = Date() }

    Scaffold(
        // MainTabsScreen's outer Scaffold already reserves the real bottom-bar space,
        // so this Scaffold must not reserve the bottom safeDrawing inset again — but
        // it's still the only Scaffold reserving the top status-bar inset.
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTransaction) {
                Icon(Icons.Filled.Add, contentDescription = "Add transaction")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TransactionsHeader(
                state = state,
                onOpenCalendar = onOpenCalendar,
                onOpenSearch = onOpenSearch,
                onClearDayFilter = viewModel::clearDayFilter
            )
            MonthSummaryRow(state = state, onMonthSelected = viewModel::onMonthSelected)

            if (state.transactions.isEmpty()) {
                EmptyTransactionsState(modifier = Modifier.fillMaxSize())
            } else {
                // state.transactions is already sorted newest-first, so groupBy's
                // encounter-order preserves that ordering across the resulting sections
                // with no extra sort needed.
                val grouped = state.transactions.groupBy { dayKeyFor(it.date) }
                LazyColumn {
                    grouped.forEach { (dayKey, transactionsForDay) ->
                        stickyHeader(key = dayKey) {
                            DateSectionHeader(
                                label = dayLabelFor(transactionsForDay.first().date, today),
                                expenseTotal = transactionsForDay
                                    .filter { it.isSpending }
                                    .sumOf { it.amount }
                            )
                        }
                        items(transactionsForDay, key = { it.id }) { transaction ->
                            TransactionRow(
                                transaction = transaction,
                                onClick = { onEditTransaction(transaction.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionsHeader(
    state: TransactionsUiState,
    onOpenCalendar: () -> Unit,
    onOpenSearch: () -> Unit,
    onClearDayFilter: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Transactions", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Only shown once a day is selected — the only way back to the whole month
            // otherwise was reopening the month/year picker or navigating to Calendar.
            // Kept away from the big date label below so it never crowds that text.
            // Hidden during an all-time search: MonthSummaryRow's headerLabel already
            // reads "All Time" then, and this pill's clear action only clears the day,
            // not the broader all-time scope.
            if (state.selectedDay != null && !state.searchAllTime) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clickable(onClick = onClearDayFilter)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            state.headerLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Clear day filter",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .size(14.dp)
                        )
                    }
                }
            }
            IconButton(onClick = onOpenSearch) {
                Icon(Icons.Filled.Search,tint = MaterialTheme.colorScheme.primary, contentDescription = "Search")
            }
            IconButton(onClick = onOpenCalendar) {
                Icon(Icons.Filled.CalendarToday,tint = MaterialTheme.colorScheme.primary, contentDescription = "Calendar")
            }
        }
    }
}

@Composable
private fun MonthSummaryRow(state: TransactionsUiState, onMonthSelected: (Int, Int) -> Unit) {
    var showMonthYearPicker by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = state.year.toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable { showMonthYearPicker = true },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.headerLabel,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choose month")
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Weighted, not content-sized — otherwise a wide amount (e.g. 6+ digits)
            // starves whichever stat renders second of horizontal space and wraps onto
            // a second line instead of staying level with its sibling.
            SummaryStat(label = "Expense", amount = state.totalExpense, color = ExpenseRed, modifier = Modifier.weight(1f))
            SummaryStat(label = "Income", amount = state.totalIncome, color = IncomeGreen, modifier = Modifier.weight(1f))
        }
    }

    if (showMonthYearPicker) {
        MonthYearPickerDialog(
            initialMonth = state.month,
            initialYear = state.year,
            onDismiss = { showMonthYearPicker = false },
            onConfirm = { month, year ->
                onMonthSelected(month, year)
                showMonthYearPicker = false
            }
        )
    }
}

@Composable
private fun SummaryStat(label: String, amount: Double, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = CurrencyFormatter.format(amount),
            style = MaterialTheme.typography.headlineSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyTransactionsState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.FilterList,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            "No transactions this month",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            "Add your first transaction to get started.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

/** Midnight timestamp for the calendar day `date` falls on — a stable, comparable
 * grouping/sticky-header key independent of time-of-day. */
private fun dayKeyFor(date: Date): Long {
    val calendar = Calendar.getInstance().apply {
        time = date
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return calendar.timeInMillis
}

private fun dayLabelFor(date: Date, today: Date): String = when (dayKeyFor(date)) {
    dayKeyFor(today) -> "Today"
    dayKeyFor(Calendar.getInstance().apply { time = today; add(Calendar.DAY_OF_YEAR, -1) }.time) -> "Yesterday"
    else -> SimpleDateFormat("EEEE, d MMMM", Locale.US).format(date)
}

@Composable
private fun DateSectionHeader(label: String, expenseTotal: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        // Expense-only, matching Home's "Spent Today" and Calendar's day-wise totals —
        // only shown when the day actually has an expense, same "no misleading zero"
        // reasoning as elsewhere in this app.
        if (expenseTotal > 0) {
            Text(
                text = CurrencyFormatter.format(expenseTotal),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Light,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

// Not private — reused by Reports' chart drill-down sheet for a consistent row style.
// dateLabel is opt-in (null on the main Transactions screen, which already groups rows
// under per-day sticky headers) — Reports' drill-down sheet is a flat, ungrouped list
// across a whole period, so it passes a formatted date to show per row instead.
@Composable
fun TransactionRow(transaction: Transaction, dateLabel: String? = null, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                CategoryIconBadge(icon = transaction.categoryIcon)
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = transaction.title.ifBlank { transaction.category },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = transaction.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (dateLabel != null) {
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            val amountColor = if (transaction.type == CategoryType.INCOME) IncomeGreen else ExpenseRed
            Text(
                text = CurrencyFormatter.format(transaction.amount),
                color = amountColor,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}
