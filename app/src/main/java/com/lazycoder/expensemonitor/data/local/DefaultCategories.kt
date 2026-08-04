package com.lazycoder.expensemonitor.data.local

import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType

val defaultCategories = listOf(
    // Fixed & Obligatory Commitments
    Category(id = "cat-housing", name = "Housing & Shelter", icon = "house.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-utility-infrastructure", name = "Utility Infrastructure", icon = "wifi", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-financial", name = "Credit & Debt", icon = "creditcard.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-financial-security", name = "Financial Security", icon = "shield.fill", type = CategoryType.EXPENSE, isSystemDefined = true),

    // Variable Necessities
    Category(id = "cat-food", name = "Groceries & Provisions", icon = "cart.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-fresh-foods", name = "Fresh Foods", icon = "leaf.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-household-energy", name = "Household Energy", icon = "bolt.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-transport", name = "Daily Commute", icon = "car.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-health", name = "Healthcare & Wellness", icon = "heart.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-education", name = "Education & Childcare", icon = "book.fill", type = CategoryType.EXPENSE, isSystemDefined = true),

    // Discretionary & Lifestyle
    Category(id = "cat-dining-out", name = "Dining Out", icon = "fork.knife", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-entertainment", name = "Entertainment & Leisure", icon = "film.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-shopping", name = "Apparel & Personal Care", icon = "bag.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-travel", name = "Travel & Domestic Tourism", icon = "airplane", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-festivals-gifting", name = "Festivals & Gifting", icon = "gift.fill", type = CategoryType.EXPENSE, isSystemDefined = true),
    Category(id = "cat-gadgets", name = "Gadgets & Upgrades", icon = "laptopcomputer", type = CategoryType.EXPENSE, isSystemDefined = true),

    // Income
    Category(id = "cat-salary", name = "Salary", icon = "banknote.fill", type = CategoryType.INCOME, isSystemDefined = true),
    Category(id = "cat-freelance", name = "Freelance & Business", icon = "laptopcomputer", type = CategoryType.INCOME, isSystemDefined = true),
    Category(id = "cat-investments", name = "Investments", icon = "chart.line.uptrend.xyaxis", type = CategoryType.INCOME, isSystemDefined = true),
    Category(id = "cat-gifts", name = "Gifts & Other", icon = "gift.fill", type = CategoryType.INCOME, isSystemDefined = true),

    // Functional auto-tag categories — untouched by this reorg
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
