package com.lazycoder.expensemonitor.ui.screens.budget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.domain.BudgetPeriod
import com.lazycoder.expensemonitor.ui.components.CancelHeader
import com.lazycoder.expensemonitor.ui.components.CategoryIconBadge

private enum class BudgetSetupStage { PERIOD, AMOUNTS }

@Composable
fun BudgetSetupScreen(
    onDone: () -> Unit,
    onCancel: () -> Unit,
    viewModel: BudgetSetupViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var stage by remember { mutableStateOf(BudgetSetupStage.PERIOD) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CancelHeader(
                title = if (stage == BudgetSetupStage.PERIOD) "Budget Period" else "Category Budgets",
                onCancel = onCancel
            )

            if (stage == BudgetSetupStage.PERIOD) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        "How do you want to budget?",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    PeriodOptionRow(
                        label = "Month",
                        selected = state.period == BudgetPeriod.MONTH,
                        onClick = { viewModel.onPeriodSelected(BudgetPeriod.MONTH) }
                    )
                    PeriodOptionRow(
                        label = "Year",
                        selected = state.period == BudgetPeriod.YEAR,
                        onClick = { viewModel.onPeriodSelected(BudgetPeriod.YEAR) }
                    )
                    Button(
                        onClick = { stage = BudgetSetupStage.AMOUNTS },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp)
                    ) { Text("Next") }
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(state.categoryAmounts, key = { it.category.id }) { entry ->
                        BudgetCategoryAmountRow(
                            entry = entry,
                            onAmountChanged = { viewModel.onAmountChanged(entry.category.id, it) }
                        )
                    }
                }
                Button(
                    onClick = { viewModel.save(onDone) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) { Text("Save") }
            }
        }
    }
}

@Composable
private fun PeriodOptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label, modifier = Modifier.padding(start = 4.dp))
    }
}

@Composable
private fun BudgetCategoryAmountRow(entry: BudgetCategoryAmount, onAmountChanged: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            CategoryIconBadge(icon = entry.category.icon)
            Text(entry.category.name, modifier = Modifier.padding(start = 12.dp))
        }
        OutlinedTextField(
            value = entry.amountText,
            onValueChange = onAmountChanged,
            placeholder = { Text("0") },
            leadingIcon = { Text("₹") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(140.dp)
        )
    }
}
