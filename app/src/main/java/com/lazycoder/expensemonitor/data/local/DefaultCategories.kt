package com.lazycoder.expensemonitor.data.local

import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType

/** Main categories and locked subcategories are system-defined. Everyday subcategories are
 * only suggestions, so they are not, and the user can rename or delete them. */
private fun main(id: String, name: String, icon: String) =
    Category(id = id, name = name, icon = icon, type = CategoryType.EXPENSE, isSystemDefined = true)

private fun suggested(parentId: String, key: String, name: String, icon: String) =
    Category(id = "$parentId-$key", name = name, icon = icon, type = CategoryType.EXPENSE, parentId = parentId)

private fun locked(id: String, parentId: String, name: String, icon: String, type: CategoryType) =
    Category(id = id, name = name, icon = icon, type = type, isSystemDefined = true, parentId = parentId)

private fun everyday(id: String, name: String, icon: String, vararg subcategories: Pair<String, String>) =
    listOf(main(id, name, icon)) + subcategories.map { (key, subName) -> suggested(id, key, subName, icon) }

private fun income(id: String, name: String, icon: String) =
    Category(id = id, name = name, icon = icon, type = CategoryType.INCOME, isSystemDefined = true)

private val everydayCategories: List<Category> = listOf(
    everyday(
        "cat2-housing", "Housing", "house.fill",
        "rent" to "Rent",
        "maintenance" to "Maintenance charges",
        "property-tax" to "Property tax"
    ),
    everyday(
        "cat2-groceries", "Groceries", "cart.fill",
        "provisions" to "Provisions",
        "fruits-veg" to "Fruits & vegetables",
        "milk-eggs" to "Milk & eggs"
    ),
    everyday(
        "cat2-eating-out", "Eating out", "fork.knife",
        "meals" to "Meals",
        "tea-snacks" to "Tea & snacks",
        "delivery" to "Food delivery"
    ),
    everyday(
        "cat2-utilities", "Utilities", "bolt.fill",
        "electricity" to "Electricity",
        "water" to "Water",
        "gas" to "Cooking gas"
    ),
    everyday(
        "cat2-mobile-internet", "Mobile & internet", "iphone",
        "recharge" to "Mobile recharge",
        "wifi" to "Wi-Fi",
        "tv" to "TV / DTH"
    ),
    everyday(
        "cat2-transport", "Transport", "car.fill",
        "fuel" to "Fuel",
        "bus-train" to "Bus & train",
        "auto-cab" to "Auto & cab",
        "vehicle-service" to "Vehicle service",
        "parking-tolls" to "Parking & tolls"
    ),
    everyday(
        "cat2-home-upkeep", "Home upkeep", "wrench.fill",
        "repairs" to "Repairs",
        "cleaning" to "Cleaning supplies",
        "domestic-help" to "Domestic help"
    ),
    everyday(
        "cat2-health", "Health", "heart.fill",
        "medicines" to "Medicines",
        "doctor" to "Doctor visits",
        "lab-tests" to "Lab tests"
    ),
    everyday(
        "cat2-education", "Education", "book.fill",
        "fees" to "Fees",
        "books" to "Books & stationery",
        "courses" to "Courses"
    ),
    everyday(
        "cat2-shopping", "Shopping", "bag.fill",
        "clothes" to "Clothes & footwear",
        "personal-care" to "Personal care",
        "electronics" to "Electronics",
        "home-items" to "Home items"
    ),
    everyday(
        "cat2-entertainment", "Entertainment", "film.fill",
        "outings" to "Movies & outings",
        "subscriptions" to "Subscriptions",
        "trips" to "Trips"
    ),
    everyday(
        "cat2-family-gifts", "Family & gifts", "gift.fill",
        "family" to "Money to family",
        "gifts" to "Gifts",
        "festivals" to "Festivals & donations"
    ),
).flatten()

private val loanAndSavingsCategories: List<Category> = listOf(
    main(CategoryIds.LOANS_SAVINGS, "Loans, chits & savings", "building.columns.fill"),
    locked(CategoryIds.LOAN_EMI, CategoryIds.LOANS_SAVINGS, "Loan EMI", "building.columns.fill", CategoryType.EXPENSE),
    locked(CategoryIds.CARD_BILL, CategoryIds.LOANS_SAVINGS, "Credit card bill", "creditcard.fill", CategoryType.EXPENSE),
    locked(CategoryIds.INTEREST_CHARGES, CategoryIds.LOANS_SAVINGS, "Interest & bank charges", "percent", CategoryType.EXPENSE),
    locked(CategoryIds.CHIT_SAVINGS, CategoryIds.LOANS_SAVINGS, "Chit savings", "banknote.fill", CategoryType.EXPENSE),
    locked(CategoryIds.CHIT_REPAYMENT, CategoryIds.LOANS_SAVINGS, "Chit repayment", "arrow.uturn.backward", CategoryType.EXPENSE),
    locked(CategoryIds.INSURANCE, CategoryIds.LOANS_SAVINGS, "Insurance premium", "shield.fill", CategoryType.EXPENSE),
    locked(CategoryIds.SAVINGS, CategoryIds.LOANS_SAVINGS, "Savings & investments", "chart.line.uptrend.xyaxis", CategoryType.EXPENSE),
)

/** Filled in automatically from the Debts section; kept out of income and spending totals. */
private val borrowAndLendCategories: List<Category> = listOf(
    main(CategoryIds.BORROW_LEND, "Borrowing & lending", "person.2.fill"),
    locked(CategoryIds.BORROWED, CategoryIds.BORROW_LEND, "Money I borrowed", "person.badge.plus", CategoryType.INCOME),
    locked(CategoryIds.GOT_BACK, CategoryIds.BORROW_LEND, "Money I got back", "dollarsign.circle.fill", CategoryType.INCOME),
    locked(CategoryIds.LENT, CategoryIds.BORROW_LEND, "Money I lent", "person.badge.minus", CategoryType.EXPENSE),
    locked(CategoryIds.PAID_BACK, CategoryIds.BORROW_LEND, "Money I paid back", "person.2.fill", CategoryType.EXPENSE),
)

// The first four ids and names are unchanged from before, so old income entries still match.
private val incomeCategories: List<Category> = listOf(
    income("cat-salary", "Salary", "banknote.fill"),
    income("cat-freelance", "Freelance & Business", "laptopcomputer"),
    income("cat-investments", "Investments", "chart.line.uptrend.xyaxis"),
    income("cat-gifts", "Gifts & Other", "gift.fill"),
    income(CategoryIds.INTEREST_RECEIVED, "Interest received", "percent")
)

val defaultCategories: List<Category> =
    everydayCategories + loanAndSavingsCategories + borrowAndLendCategories + incomeCategories
