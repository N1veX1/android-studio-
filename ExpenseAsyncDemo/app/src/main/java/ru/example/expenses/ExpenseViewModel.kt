package ru.example.expenses

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ExpenseViewModel : ViewModel() {
    var uiState by mutableStateOf(ExpenseUiState())
        private set

    private var nextId = 1L
    private var loadJob: Job? = null

    fun loadExpenses(fail: Boolean = false) {
        if (loadJob?.isCompleted == false) return

        loadJob = viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, loadMessage = null)

            try {
                val rows = loadDemo(fail)
                val added = rows.map { (title, amount) ->
                    Expense(nextId++, title, amount)
                }

                uiState = uiState.copy(
                    expenses = uiState.expenses + added,
                    loadMessage = "Загрузка завершена: добавлено ${added.size} записей"
                )
            } catch (e: CancellationException) {
                uiState = uiState.copy(loadMessage = "Отменено")
                throw e
            } catch (e: IOException) {
                uiState = uiState.copy(loadMessage = "Ошибка загрузки")
            } finally {
                uiState = uiState.copy(isLoading = false)
            }
        }
    }

    fun cancelLoad() {
        loadJob?.cancel()
    }

    fun clearLoadMessage() {
        uiState = uiState.copy(loadMessage = null)
    }

    fun addManualExpense() {
        val expense = Expense(nextId++, "Ручной расход", 250)
        uiState = uiState.copy(expenses = uiState.expenses + expense)
    }
}
