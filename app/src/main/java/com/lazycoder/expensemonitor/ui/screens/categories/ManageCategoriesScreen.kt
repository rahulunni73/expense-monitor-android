package com.lazycoder.expensemonitor.ui.screens.categories

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.domain.CategoryDescriptions
import com.lazycoder.expensemonitor.domain.CategorySynonyms
import com.lazycoder.expensemonitor.ui.components.CategoryPickerDialog
import com.lazycoder.expensemonitor.ui.icons.CategoryIcons
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed

// Section grouping for the Expense grid, matching the confirmed "Comprehensive Indian
// Daily Expense Categories" taxonomy. Any expense category id not listed here (i.e. every
// user-created category) falls through to the trailing "Custom" group automatically —
// no schema change needed. Kept code-only here, same pattern as CategorySynonyms'
// hardcoded id-keyed map.
private const val SECTION_FIXED = "Fixed & Obligatory Commitments"
private const val SECTION_VARIABLE = "Variable Necessities"
private const val SECTION_DISCRETIONARY = "Discretionary & Lifestyle"
private const val SECTION_CUSTOM = "Custom"

private val expenseSectionOrder = listOf(SECTION_FIXED, SECTION_VARIABLE, SECTION_DISCRETIONARY)

private val expenseSections: Map<String, String> = mapOf(
    "cat-housing" to SECTION_FIXED,
    "cat-utility-infrastructure" to SECTION_FIXED,
    "cat-financial" to SECTION_FIXED,
    "cat-financial-security" to SECTION_FIXED,
    "cat-loan-chit-payments" to SECTION_FIXED,
    "cat-debt-repayment" to SECTION_FIXED,

    "cat-food" to SECTION_VARIABLE,
    "cat-fresh-foods" to SECTION_VARIABLE,
    "cat-household-energy" to SECTION_VARIABLE,
    "cat-transport" to SECTION_VARIABLE,
    "cat-health" to SECTION_VARIABLE,
    "cat-education" to SECTION_VARIABLE,

    "cat-dining-out" to SECTION_DISCRETIONARY,
    "cat-entertainment" to SECTION_DISCRETIONARY,
    "cat-shopping" to SECTION_DISCRETIONARY,
    "cat-travel" to SECTION_DISCRETIONARY,
    "cat-festivals-gifting" to SECTION_DISCRETIONARY,
    "cat-gadgets" to SECTION_DISCRETIONARY
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCategoriesScreen(
    onBack: () -> Unit,
    viewModel: ManageCategoriesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }
    var infoCategory by remember { mutableStateOf<Category?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Categories") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "Add category")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                SegmentedButton(
                    selected = state.type == CategoryType.EXPENSE,
                    onClick = { viewModel.onTypeSelected(CategoryType.EXPENSE) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) { Text("Expense") }
                SegmentedButton(
                    selected = state.type == CategoryType.INCOME,
                    onClick = { viewModel.onTypeSelected(CategoryType.INCOME) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) { Text("Income") }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (state.type == CategoryType.EXPENSE) {
                    expenseSectionOrder.forEach { section ->
                        val sectionCategories = state.categories.filter { expenseSections[it.id] == section }
                        if (sectionCategories.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "header-$section") {
                                SectionHeader(section)
                            }
                            items(sectionCategories, key = { it.id }) { category ->
                                CategoryChipCell(
                                    category = category,
                                    onEdit = { editingCategory = category },
                                    onDeleteRequested = { deletingCategory = category },
                                    onInfoRequested = { infoCategory = category }
                                )
                            }
                        }
                    }
                    val customCategories = state.categories.filter { it.id !in expenseSections }
                    if (customCategories.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "header-$SECTION_CUSTOM") {
                            SectionHeader(SECTION_CUSTOM)
                        }
                        items(customCategories, key = { it.id }) { category ->
                            CategoryChipCell(
                                category = category,
                                onEdit = { editingCategory = category },
                                onDeleteRequested = { deletingCategory = category },
                                onInfoRequested = { infoCategory = category }
                            )
                        }
                    }
                } else {
                    items(state.categories, key = { it.id }) { category ->
                        CategoryChipCell(
                            category = category,
                            onEdit = { editingCategory = category },
                            onDeleteRequested = { deletingCategory = category },
                            onInfoRequested = { infoCategory = category }
                        )
                    }
                }

                item(key = "new-category-chip") {
                    NewCategoryChip(onClick = { showAddDialog = true })
                }
            }
        }
    }

    if (showAddDialog) {
        CategoryPickerDialog(
            title = "New Category",
            confirmLabel = "Create",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, icon, description ->
                viewModel.addCategory(name, icon, description)
                showAddDialog = false
            }
        )
    }

    editingCategory?.let { category ->
        CategoryPickerDialog(
            title = "Edit Category",
            confirmLabel = "Save",
            initialName = category.name,
            initialIcon = category.icon,
            initialDescription = category.description ?: "",
            onDismiss = { editingCategory = null },
            onConfirm = { name, icon, description ->
                viewModel.editCategory(category, name, icon, description)
                editingCategory = null
            }
        )
    }

    deletingCategory?.let { category ->
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            title = { Text("Delete this category?") },
            text = { Text("Transactions that already used it keep their existing name and icon.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCategory(category)
                    deletingCategory = null
                }) { Text("Delete", color = ExpenseRed) }
            },
            dismissButton = {
                TextButton(onClick = { deletingCategory = null }) { Text("Cancel") }
            }
        )
    }

    infoCategory?.let { category ->
        val examples = CategorySynonyms.byCategoryId[category.id].orEmpty().take(4)
        AlertDialog(
            onDismissRequest = { infoCategory = null },
            icon = {
                Icon(CategoryIcons.iconFor(category.icon), contentDescription = null)
            },
            title = { Text(category.name) },
            text = {
                Column {
                    Text(
                        CategoryDescriptions.byCategoryId[category.id]
                            ?: "A system-defined category."
                    )
                    if (examples.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "e.g. ${examples.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { infoCategory = null }) { Text("Got it") }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
    )
}

/** System-defined categories render locked with a lock badge; tapping one opens a
 * read-only info dialog explaining what it's for (edit/delete stay unavailable).
 * User-created categories are tappable to edit and long-pressable to delete — a grid
 * replacement for the old list's swipe-to-delete, which doesn't translate well to a grid
 * cell. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoryChipCell(
    category: Category,
    onEdit: () -> Unit,
    onDeleteRequested: () -> Unit,
    onInfoRequested: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (category.isSystemDefined) {
                    Modifier.clickable(onClick = onInfoRequested)
                } else {
                    Modifier.combinedClickable(onClick = onEdit, onLongClick = onDeleteRequested)
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        CategoryIcons.iconFor(category.icon),
                        contentDescription = category.name,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            if (category.isSystemDefined) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.BottomEnd)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = "System category",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = category.name,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun NewCategoryChip(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(56.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Add, contentDescription = "New category")
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "New",
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
