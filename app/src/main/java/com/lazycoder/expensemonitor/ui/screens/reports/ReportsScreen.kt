package com.lazycoder.expensemonitor.ui.screens.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.domain.ReportGranularity
import com.lazycoder.expensemonitor.domain.SubcategoryTotal
import com.lazycoder.expensemonitor.domain.lines
import com.lazycoder.expensemonitor.ui.screens.reports.components.ExpenseBreakdownChart
import com.lazycoder.expensemonitor.ui.screens.reports.components.SpendingTrendChart
import com.lazycoder.expensemonitor.ui.screens.transactions.TransactionRow
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.ui.theme.IncomeGreen
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.lazycoder.expensemonitor.domain.isSpending

// With subcategories it lists those first; picking one opens its transactions, and
// [parent] is where to go back to.
private data class TransactionDrillDown(
    val title: String,
    val transactions: List<Transaction>,
    val subcategories: List<SubcategoryTotal> = emptyList(),
    val parent: TransactionDrillDown? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    onBack: () -> Unit,
    onOpenEmiChitHistory: () -> Unit,
    onOpenBudgetPlan: () -> Unit,
    onEditTransaction: (String) -> Unit,
    viewModel: ReportsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showCustomRangeDialog by remember { mutableStateOf(false) }
    var drillDown by remember { mutableStateOf<TransactionDrillDown?>(null) }
    // The drill-down sheet is a flat, ungrouped list across a whole period (unlike the
    // main Transactions screen's per-day sticky headers), so each row needs its own date.
    val drillDownDateFormat = remember { SimpleDateFormat("d MMM", Locale.US) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            GranularitySelector(
                selected = state.granularity,
                onSelected = viewModel::onGranularitySelected,
                modifier = Modifier.padding(top = 16.dp)
            )
            if (state.granularity == ReportGranularity.CUSTOM) {
                CustomRangeTriggerRow(
                    label = state.periodLabel,
                    onClick = { showCustomRangeDialog = true },
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else {
                PeriodNavigationRow(
                    label = state.periodLabel,
                    onPrevious = viewModel::onPreviousPeriod,
                    onNext = viewModel::onNextPeriod,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            NetBalanceCard(state = state, modifier = Modifier.padding(top = 16.dp))

            SectionTitle("Spending Trend")
            Card(modifier = Modifier.fillMaxWidth()) {
                SpendingTrendChart(
                    buckets = state.trendBuckets,
                    modifier = Modifier.padding(16.dp),
                    onBucketClick = { index ->
                        val bucket = state.trendBuckets[index]
                        val transactions = state.periodTransactions.filter {
                            it.isSpending && it.date >= bucket.start && it.date < bucket.endExclusive
                        }
                        drillDown = TransactionDrillDown(bucket.label, transactions)
                    }
                )
            }

            SectionTitle("Expense Breakdown")
            Card(modifier = Modifier.fillMaxWidth()) {
                ExpenseBreakdownChart(
                    slices = state.breakdownSlices,
                    modifier = Modifier.padding(16.dp),
                    onCategoryClick = { categoryName ->
                        state.breakdownSlices.firstOrNull { it.categoryName == categoryName }?.let {
                            drillDown = TransactionDrillDown(categoryName, it.transactions, it.subcategories)
                        }
                    }
                )
            }

            SectionTitle("EMI & Chit Burden")
            BurdenRatioCard(state = state)

            EmiChitHistoryTeaserCard(
                onClick = onOpenEmiChitHistory,
                modifier = Modifier.padding(top = 20.dp, bottom = if (state.hasBudgetPlan) 12.dp else 20.dp)
            )
            if (state.hasBudgetPlan) {
                BudgetPlanTeaserCard(onClick = onOpenBudgetPlan, modifier = Modifier.padding(bottom = 20.dp))
            }
        }
    }

    if (showCustomRangeDialog) {
        CustomDateRangeDialog(
            onDismiss = { showCustomRangeDialog = false },
            onConfirm = { start, end ->
                viewModel.onCustomRangeSelected(start, end)
                showCustomRangeDialog = false
            }
        )
    }

    drillDown?.let { drillDownState ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { drillDown = null },
            sheetState = sheetState
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                drillDownState.parent?.let { parent ->
                    IconButton(onClick = { drillDown = parent }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to ${parent.title}")
                    }
                }
                Text(
                    drillDownState.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = CurrencyFormatter.format(drillDownState.transactions.sumOf { it.amount }),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            if (drillDownState.transactions.isEmpty()) {
                Text(
                    "No transactions",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            } else if (drillDownState.subcategories.isNotEmpty()) {
                LazyColumn(modifier = Modifier.padding(bottom = 16.dp)) {
                    items(drillDownState.subcategories, key = { it.name }) { subcategory ->
                        SubcategoryRow(
                            subcategory = subcategory,
                            onClick = {
                                drillDown = TransactionDrillDown(
                                    subcategory.name, subcategory.transactions, parent = drillDownState
                                )
                            }
                        )
                    }
                }
            } else {
                LazyColumn {
                    items(drillDownState.transactions, key = { it.id }) { transaction ->
                        TransactionRow(
                            transaction = transaction,
                            dateLabel = drillDownDateFormat.format(transaction.date),
                            onClick = {
                                drillDown = null
                                onEditTransaction(transaction.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GranularitySelector(
    selected: ReportGranularity,
    onSelected: (ReportGranularity) -> Unit,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        ReportGranularity.entries.forEachIndexed { index, granularity ->
            SegmentedButton(
                selected = selected == granularity,
                onClick = { onSelected(granularity) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = ReportGranularity.entries.size)
            ) {
                Text(
                    when (granularity) {
                        ReportGranularity.WEEK -> "Week"
                        ReportGranularity.MONTH -> "Month"
                        ReportGranularity.YEAR -> "Year"
                        ReportGranularity.CUSTOM -> "Custom"
                    }
                )
            }
        }
    }
}

@Composable
private fun PeriodNavigationRow(
    label: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous period")
        }
        Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next period")
        }
    }
}

@Composable
private fun CustomRangeTriggerRow(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Icon(Icons.Filled.CalendarToday, contentDescription = "Select date range")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomDateRangeDialog(onDismiss: () -> Unit, onConfirm: (Date, Date) -> Unit) {
    var startDate by remember { mutableStateOf<Date?>(null) }
    var endDate by remember { mutableStateOf<Date?>(null) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale.US) }
    val start = startDate
    val end = endDate
    val isValid = start != null && end != null && !start.after(end)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Date Range") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DateFieldRow(
                    label = "Start Date",
                    value = start?.let(dateFormat::format),
                    onClick = { showStartPicker = true }
                )
                DateFieldRow(
                    label = "End Date",
                    value = end?.let(dateFormat::format),
                    onClick = { showEndPicker = true }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(start!!, end!!) }, enabled = isValid) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showStartPicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = start?.time)
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { startDate = Date(it) }
                    showStartPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showEndPicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = end?.time)
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { endDate = Date(it) }
                    showEndPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun DateFieldRow(label: String, value: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value ?: "Select")
    }
}

@Composable
private fun NetBalanceCard(state: ReportsUiState, modifier: Modifier = Modifier) {
    val periodNoun = when (state.granularity) {
        ReportGranularity.WEEK -> "this week"
        ReportGranularity.MONTH -> "this month"
        ReportGranularity.YEAR -> "this year"
        ReportGranularity.CUSTOM -> "in this period"
    }
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            state.summary.lines.forEach { line ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(line.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        (if (line.addsToLeft) "+ " else "− ") + CurrencyFormatter.format(line.amount),
                        color = if (line.addsToLeft) IncomeGreen else ExpenseRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (state.summary.lines.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }
            Text("Left $periodNoun", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = CurrencyFormatter.format(state.summary.left),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            state.comparisonText?.let {
                Text("Spending: $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SubcategoryRow(subcategory: SubcategoryTotal, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(subcategory.name, modifier = Modifier.weight(1f))
        Text(CurrencyFormatter.format(subcategory.amount), fontWeight = FontWeight.Bold)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}

@Composable
private fun BurdenRatioCard(state: ReportsUiState, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "This month's EMI & Chit payments vs income",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = state.burdenRatioText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun EmiChitHistoryTeaserCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.History, contentDescription = null)
                Text(
                    "EMI & Chit History",
                    modifier = Modifier.padding(start = 12.dp),
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun BudgetPlanTeaserCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.PieChart, contentDescription = null)
                Text(
                    "Budget Plan",
                    modifier = Modifier.padding(start = 12.dp),
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}
