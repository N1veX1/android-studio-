package ru.example.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExpenseViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState = _uiState.asStateFlow()

    private var nextId = 1L
    private var loadJob: Job? = null

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateSortOrder(order: ExpenseSortOrder) {
        _uiState.update { it.copy(sortOrder = order) }
    }

    fun resetSearchAndSort() {
        _uiState.update {
            it.copy(searchQuery = "", sortOrder = ExpenseSortOrder.ADDED)
        }
    }

    fun addExpense(title: String, amount: Int) {
        if (title.isBlank() || amount < 0) return
        val expense = Expense(nextId++, title.trim(), amount)
        _uiState.update { it.copy(expenses = it.expenses + expense) }
    }

    fun addManualExpense() = addExpense("Ручной расход", 250)

    fun deleteExpense(id: Long) {
        _uiState.update { current ->
            current.copy(expenses = current.expenses.filterNot { it.id == id })
        }
    }

    fun loadExpenses(fail: Boolean = false) {
        if (loadJob?.isCompleted == false) return

        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadMessage = null) }
            try {
                val rows = loadDemo(fail)
                val added = rows.map { (title, amount) ->
                    Expense(nextId++, title, amount)
                }
                _uiState.update {
                    it.copy(
                        expenses = it.expenses + added,
                        loadMessage = "Загрузка завершена: добавлено ${added.size} записей"
                    )
                }
            } catch (e: CancellationException) {
                _uiState.update { it.copy(loadMessage = "Отменено") }
                throw e
            } catch (e: IOException) {
                _uiState.update { it.copy(loadMessage = "Ошибка загрузки") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun cancelLoad() {
        loadJob?.cancel()
    }

    fun clearLoadMessage() {
        _uiState.update { it.copy(loadMessage = null) }
    }
}
