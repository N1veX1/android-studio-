package ru.example.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ExpenseScreen(vm: ExpenseViewModel, onOpenDetails: (Long) -> Unit) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var sortMenuOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Расходы")
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = vm::updateSearchQuery,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Поиск по названию") },
            singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column {
                Button(onClick = { sortMenuOpen = true }) { Text("Сортировка") }
                DropdownMenu(
                    expanded = sortMenuOpen,
                    onDismissRequest = { sortMenuOpen = false }
                ) {
                    ExpenseSortOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = { Text(order.label) },
                            onClick = {
                                vm.updateSortOrder(order)
                                sortMenuOpen = false
                            }
                        )
                    }
                }
            }
            Button(onClick = vm::resetSearchAndSort) { Text("Сбросить") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.loadExpenses(false) }, enabled = !state.isLoading) {
                Text("Загрузить")
            }
            Button(onClick = { vm.loadExpenses(true) }, enabled = !state.isLoading) {
                Text("Проверить ошибку")
            }
            if (state.isLoading) Button(onClick = vm::cancelLoad) { Text("Отмена") }
        }
        Button(onClick = vm::addManualExpense) { Text("Добавить вручную") }
        if (state.isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        state.loadMessage?.let { message ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(message, modifier = Modifier.weight(1f))
                TextButton(onClick = vm::clearLoadMessage) { Text("Очистить") }
            }
        }
        Text("Найдено: ${state.filteredExpenses.size} · сумма: ${state.filteredTotal} ₽")
        if (state.filteredExpenses.isEmpty()) {
            Text("Расходы не найдены")
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(state.filteredExpenses, key = { it.id }) { expense ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(expense.title)
                                Text("${expense.amount} ₽")
                            }
                            TextButton(onClick = { onOpenDetails(expense.id) }) {
                                Text("Подробнее")
                            }
                            TextButton(onClick = { vm.deleteExpense(expense.id) }) {
                                Text("Удалить")
                            }
                        }
                    }
                }
            }
        }
    }
}
