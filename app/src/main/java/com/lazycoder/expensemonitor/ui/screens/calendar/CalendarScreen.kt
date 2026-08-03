package com.lazycoder.expensemonitor.ui.screens.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.ui.components.MonthYearPickerDialog
import com.lazycoder.expensemonitor.ui.screens.transactions.TransactionsViewModel
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import java.util.Calendar
import kotlin.math.abs

private val weekdayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
private val monthYearShortNames = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

@Composable
fun CalendarScreen(
    viewModel: TransactionsViewModel,
    onBack: () -> Unit,
    onDaySelected: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val monthTransactions by viewModel.monthTransactions.collectAsState()
    var showMonthYearPicker by remember { mutableStateOf(false) }

    // Day-of-month -> that day's total expense, for the day-wise total shown in each grid
    // cell. Independent of any day currently selected/filtered in the shared ViewModel.
    val dailyExpenseTotals = remember(monthTransactions) {
        monthTransactions
            .filter { it.type == CategoryType.EXPENSE }
            .groupBy { Calendar.getInstance().apply { time = it.date }.get(Calendar.DAY_OF_MONTH) }
            .mapValues { (_, transactions) -> transactions.sumOf { it.amount } }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Calendar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable { showMonthYearPicker = true },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${monthYearShortNames[state.month]} ${state.year}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        Icons.Filled.ArrowDropDown,
                        contentDescription = "Choose month",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                weekdayLabels.forEach { label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val calendar = remember(state.month, state.year) {
                Calendar.getInstance().apply {
                    set(state.year, state.month, 1)
                }
            }
            val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            // Calendar.DAY_OF_WEEK is 1 (Sunday) .. 7 (Saturday), matching weekdayLabels' order directly.
            val leadingBlanks = calendar.get(Calendar.DAY_OF_WEEK) - 1

            // 7 fixed columns to match the weekday header — each cell's width is a hard
            // slot the grid allocates, not something padding/minSize can grow beyond, so
            // padding here is kept minimal to leave as much of that slot tappable as the
            // 7-across layout allows (not always a full 48dp on narrow phones).
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                items(leadingBlanks) { Box(modifier = Modifier.aspectRatio(0.8f)) }
                items(daysInMonth) { index ->
                    val day = index + 1
                    val selected = state.selectedDay == day
                    val dayExpense = dailyExpenseTotals[day]
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier
                            // Relaxed from a 1:1 square to fit the day-wise total as a
                            // second line without cramming the text.
                            .aspectRatio(0.8f)
                            .padding(2.dp)
                            .clickable {
                                viewModel.onDaySelected(day)
                                onDaySelected()
                            }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = day.toString(),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            if (dayExpense != null && dayExpense > 0) {
                                Text(
                                    text = formatCompactAmount(dayExpense),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else ExpenseRed,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMonthYearPicker) {
        MonthYearPickerDialog(
            initialMonth = state.month,
            initialYear = state.year,
            onDismiss = { showMonthYearPicker = false },
            onConfirm = { month, year ->
                viewModel.onMonthSelected(month, year)
                showMonthYearPicker = false
            }
        )
    }
}

/** Compact ₹ notation for a tiny calendar cell — full CurrencyFormatter output (e.g.
 * "₹1,234.00") doesn't fit here, so this drops decimals and abbreviates thousands/lakhs. */
private fun formatCompactAmount(amount: Double): String {
    val value = abs(amount)
    return when {
        value >= 100_000 -> "₹${"%.1f".format(value / 100_000)}L"
        value >= 1_000 -> "₹${"%.1f".format(value / 1_000)}k"
        else -> "₹${value.toInt()}"
    }
}
