package com.lazycoder.expensemonitor.ui.screens.reports.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmiChitHistoryScreen(
    onBack: () -> Unit,
    onOpenMonth: (year: Int, month: Int) -> Unit,
    viewModel: EmiChitHistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EMI & Chit History") },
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
            SectionTitle("Upcoming")
            if (state.upcoming.isEmpty()) {
                EmptyState("Nothing due yet")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.upcoming.forEach { item -> UpcomingRow(item) }
                }
            }

            SectionTitle("Paid History")
            if (state.yearGroups.isEmpty()) {
                EmptyState("No payments recorded yet")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(bottom = 20.dp)) {
                    state.yearGroups.forEach { yearGroup ->
                        YearSection(yearGroup = yearGroup, onOpenMonth = onOpenMonth)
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
        modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
    )
}

@Composable
private fun EmptyState(message: String) {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun UpcomingRow(item: UpcomingItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(item.name, fontWeight = FontWeight.Bold)
                item.subtitle?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(CurrencyFormatter.format(item.amount), fontWeight = FontWeight.Bold)
                val label = (if (item.isOverdue) "Overdue " else "Due ") + formatDateShort(item.dueDate)
                Text(
                    label,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (item.isOverdue) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun YearSection(yearGroup: YearGroup, onOpenMonth: (year: Int, month: Int) -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${yearGroup.year}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                CurrencyFormatter.format(yearGroup.yearTotal),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            yearGroup.months.forEach { monthTotal ->
                Card(
                    onClick = { onOpenMonth(monthTotal.year, monthTotal.month) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(monthTotal.label)
                        Text(CurrencyFormatter.format(monthTotal.total), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun formatDateShort(date: Date): String = SimpleDateFormat("d MMM", Locale.US).format(date)
