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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ExpenseScreen(
    state: ExpenseUiState,
    onLoad: () -> Unit,
    onFail: () -> Unit,
    onCancel: () -> Unit,
    onAddManual: () -> Unit,
    onClearMessage: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Расходы", style = MaterialTheme.typography.headlineMedium)
        Text("Всего: ${state.total} ₽")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onLoad, enabled = !state.isLoading) {
                Text("Загрузить")
            }
            Button(onClick = onFail, enabled = !state.isLoading) {
                Text("Проверить ошибку")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAddManual) {
                Text("Добавить вручную")
            }
            if (state.isLoading) {
                Button(onClick = onCancel) {
                    Text("Отмена")
                }
            }
        }

        if (state.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.loadMessage?.let { message ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(message, modifier = Modifier.weight(1f))
                Button(onClick = onClearMessage) {
                    Text("Очистить")
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(state.expenses, key = { it.id }) { expense ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(expense.title)
                        Text("${expense.amount} ₽")
                    }
                }
            }
        }
    }
}
