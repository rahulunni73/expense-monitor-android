package com.lazycoder.expensemonitor.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.domain.DashboardWidget
import com.lazycoder.expensemonitor.domain.NextPayment
import com.lazycoder.expensemonitor.domain.PeriodSummary
import com.lazycoder.expensemonitor.domain.SpendingBar
import com.lazycoder.expensemonitor.ui.screens.reports.BreakdownSlice
import com.lazycoder.expensemonitor.ui.screens.reports.components.ExpenseBreakdownChart
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.util.CurrencyFormatter

/** One number, one chart (chosen in Settings) and one reminder. Anything that needs studying
 * is in Reports. */
@Composable
fun HomeScreen(
    onOpenEntries: (bar: SpendingBar, isDay: Boolean) -> Unit,
    onOpenPayment: (NextPayment) -> Unit,
    onOpenReports: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val amountText: (Double) -> String = { if (state.amountsHidden) "₹••••" else CurrencyFormatter.formatWhole(it) }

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
            if (state.isLoaded) {
                MonthBalance(
                    summary = state.summary,
                    everyday = state.pace.spent,
                    amountsHidden = state.amountsHidden,
                    amountText = amountText,
                    onToggleHidden = viewModel::onAmountsHiddenToggled
                )
                val cardModifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                when (state.widget) {
                    DashboardWidget.SPENDING_PACE -> SpendingPaceCard(
                        pace = state.pace,
                        amountText = amountText,
                        modifier = cardModifier
                    )
                    DashboardWidget.SPENDING_BARS -> SpendingBarsCard(
                        dayBars = state.dayBars,
                        daysInMonth = state.pace.daysInMonth,
                        monthBars = state.monthBars,
                        amountText = amountText,
                        onOpenEntries = onOpenEntries,
                        modifier = cardModifier
                    )
                    DashboardWidget.CATEGORY_BREAKDOWN -> CategoryBreakdownCard(
                        slices = state.breakdown,
                        spent = amountText(state.summary.spent),
                        onOpenReports = onOpenReports,
                        modifier = cardModifier
                    )
                }
                state.nextPayment?.let { payment ->
                    NextPaymentCard(
                        payment = payment,
                        daysAway = state.nextPaymentDaysAway,
                        amountText = amountText,
                        onClick = { onOpenPayment(payment) },
                        modifier = cardModifier
                    )
                }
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

/** What is left this month. Until some income is entered that would only be a large minus
 * figure, so it shows what was spent instead. */
@Composable
private fun MonthBalance(
    summary: PeriodSummary,
    everyday: Double,
    amountsHidden: Boolean,
    amountText: (Double) -> String,
    onToggleHidden: () -> Unit
) {
    val hasIncome = summary.earned > 0
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (hasIncome) "Left this month" else "Spent this month",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            IconButton(onClick = onToggleHidden) {
                Icon(
                    if (amountsHidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (amountsHidden) "Show amounts" else "Hide amounts",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            amountText(if (hasIncome) summary.left else summary.spent),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        MutedLine(
            if (hasIncome) "${amountText(summary.earned)} in · ${amountText(summary.spent)} out" else "No income added yet",
            modifier = Modifier.padding(top = 8.dp)
        )
        // Says why what is left differs from in minus out.
        if (hasIncome && summary.borrowAndLendNet != 0.0) {
            MutedLine("Includes ${amountText(summary.borrowAndLendNet)} from borrowing & lending")
        }
        // Without any such payments the bar would be one colour and say nothing.
        val scheduled = summary.spent - everyday
        if (scheduled >= 1) {
            SpentSplit(scheduled, everyday, amountText, modifier = Modifier.padding(top = 24.dp))
        }
    }
}

/** What went out, as payments that were already fixed and spending that was not. */
@Composable
private fun SpentSplit(
    scheduled: Double,
    everyday: Double,
    amountText: (Double) -> String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            @Composable
            fun part(amount: Double, color: Color) {
                // A weight has to be above zero.
                if (amount > 0) {
                    Box(
                        Modifier
                            .weight(amount.toFloat())
                            .height(8.dp)
                            .background(color, CircleShape)
                    )
                }
            }
            part(scheduled, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
            part(everyday, MaterialTheme.colorScheme.primary)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("EMI, card & chits ${amountText(scheduled)}", "Everyday ${amountText(everyday)}").forEach {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** The donut from Reports, always for the current month. Its rows lead to Reports, which
 * lists the entries behind each category. */
@Composable
private fun CategoryBreakdownCard(
    slices: List<BreakdownSlice>,
    spent: String,
    onOpenReports: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "Spent this month, EMI included",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(spent, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            ExpenseBreakdownChart(
                slices = slices,
                modifier = Modifier.padding(top = 12.dp),
                onCategoryClick = { onOpenReports() }
            )
        }
    }
}

@Composable
private fun MutedLine(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Composable
private fun NextPaymentCard(
    payment: NextPayment,
    daysAway: Int,
    amountText: (Double) -> String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(payment.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    dueText(daysAway),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (daysAway < 0) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(amountText(payment.amount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

private fun dueText(daysAway: Int): String = when {
    daysAway < -1 -> "Overdue by ${-daysAway} days"
    daysAway == -1 -> "Overdue by 1 day"
    daysAway == 0 -> "Due today"
    daysAway == 1 -> "Due tomorrow"
    else -> "Due in $daysAway days"
}
