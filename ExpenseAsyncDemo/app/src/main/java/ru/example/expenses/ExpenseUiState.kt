package ru.example.expenses

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val isLoading: Boolean = false,
    val loadMessage: String? = null
) {
    val total: Int
        get() = expenses.sumOf { it.amount }
}
