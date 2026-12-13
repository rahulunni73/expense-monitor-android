package com.lazycoder.expensemonitor.ui.screens.categories

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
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

/** Where a new category goes; a null parent is a new income category. */
private data class AddTarget(val parentId: String?, val type: CategoryType)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCategoriesScreen(
    onBack: () -> Unit,
    viewModel: ManageCategoriesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var openMainId by remember { mutableStateOf<String?>(null) }
    var addTarget by remember { mutableStateOf<AddTarget?>(null) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }
    var infoCategory by remember { mutableStateOf<Category?>(null) }

    // Built-in locked categories explain themselves; the rest are the user's to change.
    val onSubcategoryClick: (Category) -> Unit = { category ->
        if (category.isSystemDefined) infoCategory = category else editingCategory = category
    }
    val onSubcategoryLongClick: (Category) -> Unit = { category ->
        if (!category.isSystemDefined) deletingCategory = category
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Categories") },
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

            CategoryGrid(modifier = Modifier.fillMaxSize()) {
                state.sections.forEach { section ->
                    item(span = { GridItemSpan(maxLineSpan) }, key = "header-${section.title}") {
                        SectionHeader(section.title, section.subtitle)
                    }
                    items(section.categories, key = { it.id }) { category ->
                        // A main category opens its subcategories.
                        val isExpenseMain = category.parentId == null && category.type == CategoryType.EXPENSE
                        CategoryCell(
                            category = category,
                            onClick = {
                                if (isExpenseMain) openMainId = category.id else onSubcategoryClick(category)
                            },
                            onLongClick = { onSubcategoryLongClick(category) }
                        )
                    }
                    if (section.canAdd) {
                        item(key = "add-${section.title}") {
                            AddCell(onClick = { addTarget = AddTarget(section.addParentId, state.type) })
                        }
                    }
                }
            }
        }
    }

    state.categories.firstOrNull { it.id == openMainId }?.let { main ->
        ModalBottomSheet(
            onDismissRequest = { openMainId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(CategoryIcons.iconFor(main.icon), contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(main.name, style = MaterialTheme.typography.titleLarge)
                }
                CategoryDescriptions.byCategoryId[main.id]?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                SectionHeader("Subcategories", "Tap to edit, long-press to delete.")
            }
            CategoryGrid(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                items(state.subcategoriesOf(main.id), key = { it.id }) { category ->
                    CategoryCell(
                        category = category,
                        onClick = { onSubcategoryClick(category) },
                        onLongClick = { onSubcategoryLongClick(category) }
                    )
                }
                item(key = "add-subcategory") {
                    AddCell(onClick = { addTarget = AddTarget(main.id, main.type) })
                }
            }
        }
    }

    addTarget?.let { target ->
        CategoryPickerDialog(
            title = if (target.parentId == null) "New Category" else "New Subcategory",
            confirmLabel = "Create",
            isNameTaken = { state.isNameTaken(it, target.parentId, target.type) },
            onDismiss = { addTarget = null },
            onConfirm = { name, icon, description ->
                viewModel.addCategory(name, icon, description, target.parentId, target.type)
                addTarget = null
            }
        )
    }

    editingCategory?.let { category ->
        CategoryPickerDialog(
            title = if (category.parentId == null) "Edit Category" else "Edit Subcategory",
            confirmLabel = "Save",
            initialName = category.name,
            initialIcon = category.icon,
            initialDescription = category.description ?: "",
            isNameTaken = { state.isNameTaken(it, category.parentId, category.type, excludingId = category.id) },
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
            title = { Text("Delete ${category.name}?") },
            text = {
                val main = state.categories.firstOrNull { it.id == category.parentId }
                Text(
                    if (main != null) {
                        "Its entries move to ${main.name}."
                    } else {
                        "Transactions that already used it keep their existing name and icon."
                    }
                )
            },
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
        AlertDialog(
            onDismissRequest = { infoCategory = null },
            icon = { Icon(CategoryIcons.iconFor(category.icon), contentDescription = null) },
            title = { Text(category.name) },
            text = {
                val examples = CategorySynonyms.byCategoryId[category.id].orEmpty().take(4)
                Column {
                    Text(CategoryDescriptions.byCategoryId[category.id] ?: "A built-in category.")
                    if (examples.isNotEmpty()) {
                        Text(
                            "e.g. ${examples.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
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
private fun CategoryGrid(modifier: Modifier, content: LazyGridScope.() -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun SectionHeader(title: String, subtitle: String?) {
    Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoryCell(category: Category, onClick: () -> Unit, onLongClick: () -> Unit) {
    CircleCell(
        label = category.name,
        icon = CategoryIcons.iconFor(category.icon),
        locked = category.isSystemDefined,
        modifier = Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
    )
}

@Composable
private fun AddCell(onClick: () -> Unit) {
    CircleCell(label = "Add", icon = Icons.Filled.Add, modifier = Modifier.clickable(onClick = onClick))
}

@Composable
private fun CircleCell(label: String, icon: ImageVector, modifier: Modifier, locked: Boolean = false) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
            if (locked) {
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
                            contentDescription = "Built-in category",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}
