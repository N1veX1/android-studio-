package com.example.expensetracker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class Expense(val id: Long, val name: String, val amount: Double)

data class ExpenseUiState(val expenses: List<Expense> = emptyList()) {
    val total: Double get() = expenses.sumOf { it.amount }
}

class ExpenseViewModel : ViewModel() {
    var uiState by mutableStateOf(ExpenseUiState())
        private set
    private var nextId = 1L

    fun addExpense(name: String, amount: Double) {
        if (name.isBlank() || !amount.isFinite() || amount <= 0) return
        val expense = Expense(nextId++, name.trim(), amount)
        uiState = uiState.copy(expenses = uiState.expenses + expense)
    }

    fun deleteExpense(id: Long) {
        uiState = uiState.copy(expenses = uiState.expenses.filterNot { it.id == id })
    }
}
