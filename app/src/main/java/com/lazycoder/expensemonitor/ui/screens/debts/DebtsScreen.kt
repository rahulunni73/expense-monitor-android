package com.lazycoder.expensemonitor.ui.screens.debts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.data.local.entity.Debt
import com.lazycoder.expensemonitor.data.local.entity.DebtDirection
import com.lazycoder.expensemonitor.data.local.entity.progress
import com.lazycoder.expensemonitor.data.local.entity.remainingAmount
import com.lazycoder.expensemonitor.util.CurrencyFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DebtsScreen(
    onAddDebt: () -> Unit,
    onOpenDebtDetail: (String) -> Unit,
    onOpenHistory: () -> Unit,
    viewModel: DebtsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // MainTabsScreen's outer Scaffold already reserves the real bottom-bar space, so
    // this Scaffold must not reserve the bottom safeDrawing inset again — but it's
    // still the only Scaffold reserving the top status-bar inset.
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Debts", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenHistory) {
                        Icon(Icons.Filled.History, contentDescription = "Completed debts")
                    }
                    IconButton(onClick = onAddDebt) {
                        Icon(Icons.Filled.Add, contentDescription = "Add debt")
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                SegmentedButton(
                    selected = state.segment == DebtDirection.OWED_TO_ME,
                    onClick = { viewModel.onSegmentSelected(DebtDirection.OWED_TO_ME) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) { Text(DebtDirection.OWED_TO_ME.title) }
                SegmentedButton(
                    selected = state.segment == DebtDirection.OWED_BY_ME,
                    onClick = { viewModel.onSegmentSelected(DebtDirection.OWED_BY_ME) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) { Text(DebtDirection.OWED_BY_ME.title) }
            }

            val debts = if (state.segment == DebtDirection.OWED_TO_ME) state.debtsOwedToMe else state.debtsOwedByMe
            if (debts.isEmpty()) {
                EmptyDebtsState(state.segment)
            } else {
                LazyColumn {
                    items(debts, key = { it.id }) { debt ->
                        DebtRow(debt = debt, onClick = { onOpenDebtDetail(debt.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyDebtsState(segment: DebtDirection) {
    Box(modifier = Modifier.fillMaxWidth().padding(32.dp)) {
        Text(
            if (segment == DebtDirection.OWED_TO_ME) "No one owes you anything" else "You don't owe anyone anything",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DebtRow(debt: Debt, onClick: () -> Unit) {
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
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .weight(1f)
                ) {
                    Text(debt.personName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(
                        progress = { debt.progress.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, end = 12.dp),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(CurrencyFormatter.format(debt.remainingAmount), fontWeight = FontWeight.Bold)
                Text(
                    "Since ${formatDateShort(debt.date)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatDateShort(date: Date): String = SimpleDateFormat("d MMM", Locale.US).format(date)
