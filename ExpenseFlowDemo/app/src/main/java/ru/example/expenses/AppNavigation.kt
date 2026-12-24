package ru.example.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private sealed interface Destination {
    data object Expenses : Destination
    data class Details(val id: Long) : Destination
    data object Statistics : Destination
}

@Composable
fun AppNavigation(vm: ExpenseViewModel) {
    var destination by remember { mutableStateOf<Destination>(Destination.Expenses) }

    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { destination = Destination.Expenses }) { Text("Расходы") }
        Button(onClick = { destination = Destination.Statistics }) { Text("Статистика") }
    }

    when (val current = destination) {
        Destination.Expenses -> ExpenseScreen(vm) { id -> destination = Destination.Details(id) }
        is Destination.Details -> DetailsScreen(vm, current.id) { destination = Destination.Expenses }
        Destination.Statistics -> StatisticsScreen(vm) { destination = Destination.Expenses }
    }
}

