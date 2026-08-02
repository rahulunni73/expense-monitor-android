package com.lazycoder.expensemonitor.data.local

import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType

val defaultCategories = listOf(
    Category(id = "cat-housing", name = "Housing & Utilities", icon = "house.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-food", name = "Food & Dining", icon = "fork.knife", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-transport", name = "Transportation", icon = "car.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-entertainment", name = "Entertainment & Leisure", icon = "film.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-shopping", name = "Shopping & Personal Care", icon = "bag.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-health", name = "Health & Fitness", icon = "heart.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-financial", name = "Financial & Legal", icon = "doc.text.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-education", name = "Education & Work", icon = "briefcase.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-salary", name = "Salary", icon = "banknote.fill", type = CategoryType.INCOME, isSystemDefined = true),
    Category(id = "cat-freelance", name = "Freelance & Business", icon = "laptopcomputer", type = CategoryType.INCOME, isSystemDefined = true),
    Category(id = "cat-investments", name = "Investments", icon = "chart.line.uptrend.xyaxis", type = CategoryType.INCOME, isSystemDefined = true),
    Category(id = "cat-gifts", name = "Gifts & Other", icon = "gift.fill", type = CategoryType.INCOME, isSystemDefined = true),
    Category(
        id = "cat-loan-chit-payments",
        name = "Loan & Chit Payments",
        icon = "creditcard.fill",
        type = CategoryType.EXPENSE,
        isSystemDefined = true
    ),
    Category(
        id = "cat-debt-repayment",
        name = "Debt Repayment",
        icon = "creditcard.fill",
        type = CategoryType.EXPENSE,
        isSystemDefined = true
    ),
    Category(
        id = "cat-debt-collection",
        name = "Debt Collection",
        icon = "banknote.fill",
        type = CategoryType.INCOME,
        isSystemDefined = true
    )
)
