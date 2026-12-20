package com.example.expensetracker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun DetailsScreen(expense: Expense?, onBack: () -> Unit, onDelete: () -> Unit) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Подробности", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        if (expense == null) {
            Text("Расход не найден")
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ID: ${expense.id}")
                    Text("Название: ${expense.name}", style = MaterialTheme.typography.titleLarge)
                    Text("Сумма: ${money(expense.amount)}")
                }
            }
            OutlinedButton(onClick = { showDialog = true }) { Text("Удалить расход") }
        }
        Button(onClick = onBack) { Text("Назад") }
    }
    if (showDialog && expense != null) {
        DeleteExpenseDialog(onDismiss = { showDialog = false }, onConfirm = {
            showDialog = false
            onDelete()
        })
    }
}
