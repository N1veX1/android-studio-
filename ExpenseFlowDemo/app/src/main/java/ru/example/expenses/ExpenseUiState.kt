package ru.example.expenses

enum class ExpenseSortOrder(val label: String) {
    AMOUNT_ASC("Сумма: по возрастанию"),
    AMOUNT_DESC("Сумма: по убыванию"),
    TITLE_ASC("Название: А–Я"),
    ADDED("Порядок добавления")
}

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val isLoading: Boolean = false,
    val loadMessage: String? = null,
    val searchQuery: String = "",
    val sortOrder: ExpenseSortOrder = ExpenseSortOrder.ADDED
) {
    val filteredExpenses: List<Expense>
        get() {
            val matching = expenses.filter {
                it.title.contains(searchQuery.trim(), ignoreCase = true)
            }
            return when (sortOrder) {
                ExpenseSortOrder.AMOUNT_ASC -> matching.sortedBy { it.amount }
                ExpenseSortOrder.AMOUNT_DESC -> matching.sortedByDescending { it.amount }
                ExpenseSortOrder.TITLE_ASC -> matching.sortedBy { it.title.lowercase() }
                ExpenseSortOrder.ADDED -> matching.toList()
            }
        }

    val filteredTotal: Int
        get() = filteredExpenses.sumOf { it.amount }
}
