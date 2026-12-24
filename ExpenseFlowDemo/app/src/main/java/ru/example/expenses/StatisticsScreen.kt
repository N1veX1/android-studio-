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
fun StatisticsScreen(vm: ExpenseViewModel, onBack: () -> Unit) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Статистика")
        Text("Все расходы: ${state.expenses.size}")
        Text("Общая сумма: ${state.expenses.sumOf { it.amount }} ₽")
        Text("Найдено по текущему поиску: ${state.filteredExpenses.size}")
        Text("Сумма найденных расходов: ${state.filteredTotal} ₽")
        if (state.isLoading) Text("Идёт загрузка")
        Button(onClick = onBack) { Text("Назад") }
    }
}
