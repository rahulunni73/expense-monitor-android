package com.lazycoder.expensemonitor.ui.screens.transactions.addedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lazycoder.expensemonitor.data.local.entity.Category
import com.lazycoder.expensemonitor.data.local.entity.CategoryType
import com.lazycoder.expensemonitor.data.local.entity.Transaction
import com.lazycoder.expensemonitor.data.repository.CategoryRepository
import com.lazycoder.expensemonitor.data.repository.DebtRepository
import com.lazycoder.expensemonitor.data.repository.TransactionRepository
import com.lazycoder.expensemonitor.data.local.CategoryIds
import com.lazycoder.expensemonitor.domain.VoiceTransactionParser
import com.lazycoder.expensemonitor.domain.isNameTaken
import com.lazycoder.expensemonitor.domain.newOrRestored
import com.lazycoder.expensemonitor.domain.selectableMainCategories
import com.lazycoder.expensemonitor.domain.subcategoriesOf
import com.lazycoder.expensemonitor.navigation.RootDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID
import javax.inject.Inject

data class AddEditTransactionUiState(
    val isEditMode: Boolean = false,
    val type: CategoryType = CategoryType.EXPENSE,
    val amountInput: String = "0",
    val pendingOperator: Char? = null,
    val firstOperand: String? = null,
    val allCategories: List<Category> = emptyList(),
    // The category that will be saved: a main category or one of its subcategories.
    val selectedCategory: Category? = null,
    // What an entry being edited already had, so it can be saved again unchanged.
    val savedCategoryId: String? = null,
    // Set when the entry belongs to a debt: it is then shown, not edited.
    val debtEntry: Transaction? = null,
    val date: Date = Date(),
    val note: String = "",
    // Voice entry can populate amount/note without ever matching a category (pure
    // keyword matching, no fallback guess) — this keeps the amount/note/keypad section
    // visible so the user can review what was captured and still pick a category from
    // the still-visible grid above, instead of getting stuck on an apparently-blank screen.
    val hasAppliedVoiceEntry: Boolean = false
) {
    val categoriesForType: List<Category>
        get() = allCategories.selectableMainCategories(type)
    val selectedMain: Category?
        get() = selectedCategory?.let { selected ->
            if (selected.parentId == null) selected
            else allCategories.firstOrNull { it.id == selected.parentId }
        }
    // Null hides the subcategory row: income is one level, and old or automatic entries
    // have a category that is not offered here.
    val subcategoryParent: Category?
        get() = selectedMain?.takeIf { main ->
            type == CategoryType.EXPENSE && categoriesForType.any { it.id == main.id }
        }
    val subcategories: List<Category>
        get() = subcategoryParent?.let { allCategories.subcategoriesOf(it.id) }.orEmpty()
    val subcategoryRequired: Boolean get() = subcategoryParent?.id == CategoryIds.LOANS_SAVINGS
    val needsSubcategory: Boolean
        get() = selectedCategory?.id == CategoryIds.LOANS_SAVINGS && savedCategoryId != CategoryIds.LOANS_SAVINGS
    fun isNameTaken(name: String): Boolean =
        allCategories.isNameTaken(name, subcategoryParentIdForNew, type)
    // A new expense category is a subcategory of the selected one; income has none.
    val subcategoryParentIdForNew: String?
        get() = if (type == CategoryType.EXPENSE) subcategoryParent?.id else null
    val hasPendingOperation: Boolean get() = pendingOperator != null
    val displayAmount: String
        get() = if (pendingOperator != null && firstOperand != null) {
            "$firstOperand $pendingOperator $amountInput"
        } else {
            amountInput
        }
    val amount: Double get() = amountInput.toDoubleOrNull() ?: 0.0
    val canSave: Boolean
        get() = !hasPendingOperation && amount > 0 && selectedCategory != null && !needsSubcategory
}

@HiltViewModel
class AddEditTransactionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val debtRepository: DebtRepository
) : ViewModel() {

    private val transactionId: String? =
        savedStateHandle.toRoute<RootDestination.AddEditTransaction>().transactionId

    private val _uiState = MutableStateFlow(AddEditTransactionUiState(isEditMode = transactionId != null))
    val uiState: StateFlow<AddEditTransactionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            categoryRepository.observeAll().collect { categories ->
                _uiState.update { it.copy(allCategories = categories) }
            }
        }
        transactionId?.let { loadExistingTransaction(it) }
    }

    private fun loadExistingTransaction(id: String) {
        viewModelScope.launch {
            val existing = transactionRepository.fetchAll().firstOrNull { it.id == id } ?: return@launch
            val categories = categoryRepository.fetchAll()
            // An entry left behind by a debt that no longer exists stays editable.
            val belongsToDebt = existing.linkedDebtId != null &&
                debtRepository.fetchAll().any { it.id == existing.linkedDebtId }
            _uiState.update {
                it.copy(
                    type = existing.type,
                    amountInput = formatAmountForInput(existing.amount),
                    selectedCategory = categories.firstOrNull { c -> c.id == existing.categoryId }
                        // An old entry belongs to the archived category of that name,
                        // even when a new category happens to share the name.
                        ?: categories.filter { c -> c.name == existing.category }.maxByOrNull { c -> c.isArchived },
                    savedCategoryId = existing.categoryId,
                    debtEntry = existing.takeIf { belongsToDebt },
                    date = existing.date,
                    note = existing.title
                )
            }
        }
    }

    fun onTypeSelected(type: CategoryType) {
        _uiState.update { it.copy(type = type, selectedCategory = null) }
    }

    fun onDigitPressed(digit: Char) {
        _uiState.update { state ->
            val current = state.amountInput
            val updated = if (current == "0") digit.toString() else current + digit
            state.copy(amountInput = updated.take(MAX_AMOUNT_LENGTH))
        }
    }

    fun onDecimalPressed() {
        _uiState.update { state ->
            if (state.amountInput.contains('.')) state
            else state.copy(amountInput = state.amountInput + ".")
        }
    }

    fun onBackspacePressed() {
        _uiState.update { state ->
            val trimmed = state.amountInput.dropLast(1)
            state.copy(amountInput = trimmed.ifEmpty { "0" })
        }
    }

    fun onOperatorPressed(operator: Char) {
        _uiState.update { state ->
            // If an operation is already pending, chain: evaluate it first (e.g.
            // "56 + 3" then pressing "+" again becomes "59 +"), matching standard
            // calculator behavior rather than discarding the pending operand.
            val resolvedFirst = if (state.pendingOperator != null && state.firstOperand != null) {
                evaluate(state.firstOperand, state.pendingOperator, state.amountInput)
            } else {
                state.amountInput
            }
            state.copy(
                firstOperand = resolvedFirst,
                pendingOperator = operator,
                amountInput = "0"
            )
        }
    }

    fun onEqualsPressed() {
        _uiState.update { state ->
            val operator = state.pendingOperator ?: return@update state
            val first = state.firstOperand ?: return@update state
            state.copy(
                amountInput = evaluate(first, operator, state.amountInput),
                firstOperand = null,
                pendingOperator = null
            )
        }
    }

    private fun evaluate(first: String, operator: Char, second: String): String {
        val a = first.toDoubleOrNull() ?: 0.0
        val b = second.toDoubleOrNull() ?: 0.0
        val result = if (operator == '+') a + b else a - b
        return formatAmountForInput(result)
    }

    fun onCategorySelected(category: Category) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    /** Tapping the chosen subcategory again goes back to just the main category. */
    fun onSubcategoryToggled(category: Category) {
        _uiState.update {
            it.copy(selectedCategory = if (it.selectedCategory?.id == category.id) it.subcategoryParent else category)
        }
    }

    fun onDateSelected(date: Date) {
        _uiState.update { it.copy(date = date) }
    }

    fun onNoteChanged(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    /** Applies a parsed voice transcript to the form — same fields a manual entry would
     * set, no separate confirmation screen. An unmatched category is left null for the
     * user to pick manually, and the date always resets to today regardless of whatever
     * was previously set, per spec's "voice logging is inherently in-the-moment" rule. */
    fun onVoiceTranscript(transcript: String) {
        val result = VoiceTransactionParser.parse(transcript, _uiState.value.allCategories.filterNot { it.isArchived })
        _uiState.update { state ->
            state.copy(
                type = result.type,
                amountInput = result.amount?.let(::formatAmountForInput) ?: "0",
                pendingOperator = null,
                firstOperand = null,
                selectedCategory = result.category,
                note = result.note,
                date = Date(),
                hasAppliedVoiceEntry = true
            )
        }
    }

    fun onCreateCategory(name: String, icon: String, description: String? = null) {
        if (name.isBlank()) return
        val state = _uiState.value
        val category = state.allCategories.newOrRestored(
            name, icon, description, state.subcategoryParentIdForNew, state.type
        )
        viewModelScope.launch {
            if (state.allCategories.any { it.id == category.id }) categoryRepository.update(category)
            else categoryRepository.add(category)
            _uiState.update { it.copy(selectedCategory = category) }
        }
    }

    fun deleteTransaction(onDeleted: () -> Unit) {
        val id = transactionId ?: return
        if (_uiState.value.debtEntry != null) return
        viewModelScope.launch {
            val existing = transactionRepository.fetchAll().firstOrNull { it.id == id } ?: return@launch
            transactionRepository.delete(existing)
            onDeleted()
        }
    }

    fun save(onSaved: () -> Unit) {
        val state = _uiState.value
        val category = state.selectedCategory ?: return
        if (!state.canSave || state.debtEntry != null) return
        // Capitalizes only the first letter, leaving the rest of what the user typed
        // untouched — keeps the Transactions list consistent regardless of whether the
        // user happened to type in lowercase, without imposing Title Case on every word.
        val note = state.note.replaceFirstChar { it.uppercaseChar() }
        // Stays null when an old entry is edited without changing its old category.
        val categoryId = category.id.takeIf { !category.isArchived }
        viewModelScope.launch {
            if (transactionId != null) {
                val existing = transactionRepository.fetchAll().firstOrNull { it.id == transactionId }
                val updated = (existing ?: Transaction(
                    id = transactionId,
                    title = note,
                    amount = state.amount,
                    category = category.name,
                    type = state.type,
                    date = state.date,
                    categoryIcon = category.icon
                )).copy(
                    categoryId = categoryId,
                    title = note,
                    amount = state.amount,
                    category = category.name,
                    type = state.type,
                    date = state.date,
                    categoryIcon = category.icon,
                    lastModified = Date()
                )
                transactionRepository.update(updated)
            } else {
                transactionRepository.add(
                    Transaction(
                        id = UUID.randomUUID().toString(),
                        title = note,
                        amount = state.amount,
                        category = category.name,
                        type = state.type,
                        date = state.date,
                        categoryIcon = category.icon,
                        categoryId = categoryId
                    )
                )
            }
            onSaved()
        }
    }

    companion object {
        private const val MAX_AMOUNT_LENGTH = 12
    }
}

private fun formatAmountForInput(amount: Double): String =
    if (amount == amount.toLong().toDouble()) amount.toLong().toString() else amount.toString()
