package com.lazycoder.expensemonitor.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Theme-driven now (Phase 7) — every existing call site across Home/Reports/EMI/Debts
// already reads these from inside @Composable scope, so a composable property getter
// needs zero changes at any call site.
val IncomeGreen: Color
    @Composable get() = LocalAppColors.current.income

val ExpenseRed: Color
    @Composable get() = LocalAppColors.current.expense
