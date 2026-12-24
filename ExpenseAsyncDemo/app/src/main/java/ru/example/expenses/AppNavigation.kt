package ru.example.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AppNavigation(vm: ExpenseViewModel) {
    var showStatistics by rememberSaveable { mutableStateOf(false) }
    val state = vm.uiState

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { showStatistics = false }) { Text("Расходы") }
            Button(onClick = { showStatistics = true }) { Text("Статистика") }
        }

        if (showStatistics) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Статистика", style = MaterialTheme.typography.headlineMedium)
                Text("Количество записей: ${state.expenses.size}")
                Text("Общая сумма: ${state.total} ₽")
                if (state.isLoading) Text("Загрузка продолжается")
                state.loadMessage?.let { Text(it) }
            }
        } else {
            ExpenseScreen(
                state = state,
                onLoad = { vm.loadExpenses(false) },
                onFail = { vm.loadExpenses(true) },
                onCancel = vm::cancelLoad,
                onAddManual = vm::addManualExpense,
                onClearMessage = vm::clearLoadMessage
            )
        }
    }
}
