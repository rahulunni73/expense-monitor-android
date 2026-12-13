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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.ui.icons.CategoryIcons
import com.lazycoder.expensemonitor.ui.screens.budget.components.BudgetGaugeArc
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.ui.theme.IncomeGreen
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    onSpentTodayClick: () -> Unit,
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
            val cardModifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
            if (state.cardNetBalanceEnabled) {
                NetBalanceCard(state = state, modifier = cardModifier)
            }
            if (state.cardSpentTodayEnabled) {
                SpentTodayCard(state = state, onClick = onSpentTodayClick, modifier = cardModifier)
            }
            if (state.cardEmiChitEnabled) {
                EmiChitSummaryCard(state = state, modifier = cardModifier)
            }
            if (state.cardDebtsEnabled) {
                DebtsSummaryCard(state = state, modifier = cardModifier)
            }
            if (state.cardTodayVsAverageEnabled) {
                TodayVsAverageCard(state = state, modifier = cardModifier)
            }
            if (state.cardTopCategoryEnabled) {
                TopCategoryCard(state = state, modifier = cardModifier)
            }
            if (state.cardUpcomingDueEnabled) {
                UpcomingDueCard(state = state, modifier = cardModifier)
            }
            if (state.cardBudgetPaceEnabled) {
                BudgetPaceCard(state = state, modifier = cardModifier)
            }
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
                "Left this month",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = CurrencyFormatter.format(state.netBalance),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            // Says why what is left differs from income minus expense.
            if (state.borrowAndLendNet != 0.0) {
                val sign = if (state.borrowAndLendNet > 0) "+" else "−"
                Text(
                    "Includes $sign ${CurrencyFormatter.format(abs(state.borrowAndLendNet))} from borrowing & lending",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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

/** Replaces the old Recent Transactions list — answers "how much have I spent today"
 * at a glance without navigating anywhere. Tapping the whole card (not a separate
 * button) opens Transactions already filtered to today, per the same "spent today" scope
 * this card summarizes. Expense-only, matching Calendar's day-wise totals. */
@Composable
private fun SpentTodayCard(state: HomeUiState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Spent Today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = if (state.spentTodayCount > 0) {
                        "${state.spentTodayCount} transaction${if (state.spentTodayCount == 1) "" else "s"}"
                    } else {
                        "No expenses yet today"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = CurrencyFormatter.format(state.spentToday),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseRed
                )
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Answers "am I spending more or less than usual today", not just the plain number
 * SpentTodayCard already shows — a comparison against this month's daily average so far. */
@Composable
private fun TodayVsAverageCard(state: HomeUiState, modifier: Modifier = Modifier) {
    val average = state.dailyAverageExpense
    Card(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Today vs. Average", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = if (average > 0) {
                        "Daily average this month: ${CurrencyFormatter.format(average)}"
                    } else {
                        "Not enough data yet this month"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (average > 0) {
                val belowAverage = state.spentToday <= average
                val diffPercent = (abs(state.spentToday - average) / average * 100).roundToInt()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (belowAverage) Icons.AutoMirrored.Filled.TrendingDown else Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = if (belowAverage) IncomeGreen else ExpenseRed
                    )
                    Text(
                        text = "$diffPercent% ${if (belowAverage) "below" else "above"}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (belowAverage) IncomeGreen else ExpenseRed,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }
    }
}

/** This month's single highest-spending category, with a trend arrow against last
 * month's spend in that same category (hidden when there's no prior-month baseline). */
@Composable
private fun TopCategoryCard(state: HomeUiState, modifier: Modifier = Modifier) {
    val name = state.topCategoryName ?: return
    Card(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            CategoryIcons.iconFor(state.topCategoryIcon ?: ""),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text("Top Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyFormatter.format(state.topCategoryAmount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                val trend = state.topCategoryTrendPercent
                if (trend != null) {
                    val up = trend >= 0
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (up) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = null,
                            tint = if (up) ExpenseRed else IncomeGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${abs(trend).roundToInt()}% vs last month",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (up) ExpenseRed else IncomeGreen
                        )
                    }
                }
            }
        }
    }
}

/** The single soonest unpaid EMI/chit installment across every loan, credit card, and
 * chit fund — a countdown, not a full due list (Reports/EMI screens already cover that). */
@Composable
private fun UpcomingDueCard(state: HomeUiState, modifier: Modifier = Modifier) {
    val name = state.upcomingDueName ?: return
    val daysAway = state.upcomingDueDaysAway ?: return
    Card(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text("Upcoming Due", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyFormatter.format(state.upcomingDueAmount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when {
                        daysAway < 0 -> "Overdue by ${abs(daysAway)} day${if (abs(daysAway) == 1) "" else "s"}"
                        daysAway == 0 -> "Due today"
                        daysAway == 1 -> "Due tomorrow"
                        else -> "Due in $daysAway days"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (daysAway < 0) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Only shown once a Budget Plan actually exists (same gate Reports' teaser uses) —
 * reuses the same BudgetGaugeArc component Budget Plan's own progress screen draws. */
@Composable
private fun BudgetPaceCard(state: HomeUiState, modifier: Modifier = Modifier) {
    if (!state.hasBudgetPlan) return
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Budget Pace",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            BudgetGaugeArc(
                fraction = state.budgetFraction,
                isOverBudget = state.budgetFraction > 1f,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .width(200.dp)
            )
            Text(
                text = "${CurrencyFormatter.format(state.budgetSpent)} of ${CurrencyFormatter.format(state.budgetTotal)} used",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
