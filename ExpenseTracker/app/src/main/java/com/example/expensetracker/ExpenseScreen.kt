package com.example.expensetracker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

fun money(amount: Double): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("ru-RU")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }.format(amount) + " руб."

@Composable
fun ExpenseScreen(
    state: ExpenseUiState,
    onAdd: (String, Double) -> Unit,
    onDelete: (Long) -> Unit,
    onDetails: (Long) -> Unit,
    onStatistics: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var deleting by rememberSaveable { mutableStateOf<Long?>(null) }
    val parsed = amount.replace(',', '.').toDoubleOrNull()
    val valid = name.isNotBlank() && parsed != null && parsed.isFinite() && parsed > 0

    LazyColumn(
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Учёт расходов", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                Text("Всего: ${money(state.total)}", style = MaterialTheme.typography.titleMedium)
                Button(onClick = onStatistics) { Text("Статистика") }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Новый расход", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        label = { Text("Название") }, singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amount, onValueChange = { amount = it },
                        label = { Text("Сумма") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = amount.isNotBlank() && (parsed == null || !parsed.isFinite() || parsed <= 0)
                    )
                    Button(onClick = {
                        if (parsed != null && parsed.isFinite() && parsed > 0 && name.isNotBlank()) {
                            onAdd(name, parsed)
                            name = ""
                            amount = ""
                        }
                    }, enabled = valid) { Text("Добавить расход") }
                }
            }
        }
        item { Text("Список расходов", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold) }
        if (state.expenses.isEmpty()) {
            item { Text("Нет расходов") }
        }
        items(state.expenses, key = { it.id }) { expense ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(expense.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(money(expense.amount))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { onDetails(expense.id) }) { Text("Подробнее") }
                        TextButton(onClick = { deleting = expense.id }) { Text("Удалить") }
                    }
                }
            }
        }
    }
    if (deleting != null) {
        DeleteExpenseDialog(
            onDismiss = { deleting = null },
            onConfirm = {
                deleting?.let(onDelete)
                deleting = null
            }
        )
    }
}

@Composable
fun DeleteExpenseDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Удалить расход?") },
        text = { Text("Это действие нельзя отменить.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Удалить") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
