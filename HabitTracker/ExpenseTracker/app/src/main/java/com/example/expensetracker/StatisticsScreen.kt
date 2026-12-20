package com.example.expensetracker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun StatisticsScreen(state: ExpenseUiState, onBack: () -> Unit) {
    val max = state.expenses.maxOfOrNull { it.amount }
    val min = state.expenses.minOfOrNull { it.amount }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Статистика", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        if (state.expenses.isEmpty()) {
            Text("Нет расходов")
        } else {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Количество: ${state.expenses.size}")
                    Text("Общая сумма: ${money(state.total)}")
                    Text("Максимальный расход: ${money(max ?: 0.0)}")
                    Text("Минимальный расход: ${money(min ?: 0.0)}")
                    Text("Средний расход: ${money(state.expenses.map { it.amount }.average())}")
                }
            }
        }
        Button(onClick = onBack) { Text("Назад") }
    }
}
