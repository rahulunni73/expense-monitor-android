package com.lazycoder.expensemonitor.ui.screens.budget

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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.lazycoder.expensemonitor.ui.components.CategoryIconBadge
import com.lazycoder.expensemonitor.ui.screens.budget.components.BudgetGaugeArc
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed
import com.lazycoder.expensemonitor.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetProgressScreen(
    onBack: () -> Unit,
    onEditPlan: () -> Unit,
    viewModel: BudgetProgressViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Budget Plan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onEditPlan) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Plan")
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
            Text(
                state.periodLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            )

            Box(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                BudgetGaugeArc(
                    fraction = state.fraction,
                    isOverBudget = state.isOverBudget,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val remaining = state.totalBudget - state.totalSpent
                    Text(
                        text = CurrencyFormatter.format(kotlin.math.abs(remaining)),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isOverBudget) ExpenseRed else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (state.isOverBudget) "Over Budget" else "Remaining",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Spent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(CurrencyFormatter.format(state.totalSpent), fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Budget", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(CurrencyFormatter.format(state.totalBudget), fontWeight = FontWeight.Bold)
                }
            }

            Text(
                "Categories",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 28.dp, bottom = 12.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                state.categoryProgress.forEach { entry ->
                    BudgetCategoryRow(entry)
                }
            }
        }
    }
}

@Composable
private fun BudgetCategoryRow(entry: BudgetCategoryProgress) {
    val isOver = entry.budget != null && entry.spent > entry.budget
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryIconBadge(icon = entry.category.icon, size = 32.dp)
                Text(entry.category.name, modifier = Modifier.padding(start = 12.dp))
            }
            if (entry.budget != null) {
                Text(
                    "${CurrencyFormatter.format(entry.spent)} / ${CurrencyFormatter.format(entry.budget)}",
                    color = if (isOver) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text("No budget set", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (entry.budget != null && entry.budget > 0) {
            LinearProgressIndicator(
                progress = { (entry.spent / entry.budget).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                color = if (isOver) ExpenseRed else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}
