package ru.example.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DetailsScreen(vm: ExpenseViewModel, expenseId: Long, onBack: () -> Unit) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val expense = state.expenses.firstOrNull { it.id == expenseId }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Подробности расхода")
        if (expense == null) {
            Text("Расход не найден")
        } else {
            Text("Название: ${expense.title}")
            Text("Сумма: ${expense.amount} ₽")
            Text("ID: ${expense.id}")
        }
        Button(onClick = onBack) { Text("Назад") }
    }
}
