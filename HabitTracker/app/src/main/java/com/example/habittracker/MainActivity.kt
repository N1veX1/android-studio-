package com.example.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class Habit(
    val id: Int,
    val name: String,
    val minutes: Int,
    val category: String,
    val required: Boolean = false,
    val daily: Boolean = false,
    val difficulty: Int = 1,
    val done: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HabitTrackerTheme {
                Scaffold(modifier = Modifier.fillMaxSize(), containerColor = Paper) { innerPadding ->
                    HabitScreen(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun HabitScreen(modifier: Modifier = Modifier) {
    val habits = remember {
        mutableStateListOf(
            Habit(1, "Чтение", 30, "Отдых", daily = true, difficulty = 2),
            Habit(2, "Программирование", 60, "Работа", required = true, daily = true, difficulty = 4),
            Habit(3, "Английский", 20, "Образование", daily = true, difficulty = 3),
            Habit(4, "Тренировка", 40, "Здоровье", difficulty = 4),
            Habit(5, "Медитация", 10, "Здоровье", daily = true, difficulty = 1)
        )
    }
    var nextId by remember { mutableIntStateOf(6) }
    var name by rememberSaveable { mutableStateOf("") }
    var minutes by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Здоровье") }
    var required by rememberSaveable { mutableStateOf(false) }
    var daily by rememberSaveable { mutableStateOf(false) }
    var difficulty by rememberSaveable { mutableFloatStateOf(1f) }
    var formVisible by rememberSaveable { mutableStateOf(false) }
    var created by remember { mutableIntStateOf(0) }
    var lastCreated by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val completed = habits.count { it.done }
    val completedMinutes = habits.filter { it.done }.sumOf { it.minutes }
    val percent = if (habits.isEmpty()) 0 else completed * 100 / habits.size
    val validMinutes = minutes.toIntOrNull()?.takeIf { it > 0 }

    fun clearForm() {
        name = ""
        minutes = ""
        category = "Здоровье"
        required = false
        daily = false
        difficulty = 1f
    }
    fun openForm() {
        formVisible = true
        scope.launch {
            withFrameNanos { }
            listState.animateScrollToItem(3)
        }
    }

    Box(modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Image(
                        painterResource(R.drawable.habit_logo), "Логотип трекера",
                        Modifier.size(64.dp).clip(CircleShape), contentScale = ContentScale.Crop
                    )
                    Column {
                        Text("Трекер привычек", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("Маленькие шаги каждый день", style = MaterialTheme.typography.bodyMedium, color = Muted)
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 2.dp) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Выполнено сегодня", fontWeight = FontWeight.SemiBold)
                            Text("$completed из ${habits.size}", color = Forest, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(14.dp)).background(Mint),
                            contentAlignment = Alignment.Center
                        ) {
                            if (percent > 0) {
                                Box(Modifier.align(Alignment.CenterStart).fillMaxWidth(percent / 100f).fillMaxHeight().background(Color(0xFFB6D8BF)))
                            }
                            Text("Прогресс", Modifier.align(Alignment.TopStart).padding(10.dp), color = Forest, fontSize = 12.sp)
                            Text("$percent%", color = Forest, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            "Осталось: ${habits.size - completed}  •  Выполнено минут: $completedMinutes",
                            color = Muted, style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = {
                            for (i in habits.indices) habits[i] = habits[i].copy(done = false)
                        }, enabled = completed > 0) { Text("Сбросить статистику") }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        if (created > 0) "Создано: $created" else "Ваши привычки",
                        fontWeight = FontWeight.Bold, fontSize = 20.sp
                    )
                    TextButton(onClick = { if (formVisible) formVisible = false else openForm() }) {
                        Text(if (formVisible) "Свернуть форму" else "Новая привычка")
                    }
                }
            }
            if (formVisible) {
                item {
                    HabitForm(
                        name = name, onName = { name = it },
                        minutes = minutes, onMinutes = { minutes = it },
                        category = category, onCategory = { category = it },
                        required = required, onRequired = { required = it },
                        daily = daily, onDaily = { daily = it },
                        difficulty = difficulty, onDifficulty = { difficulty = it },
                        valid = name.trim().isNotEmpty() && validMinutes != null,
                        onAdd = {
                            val duration = minutes.toIntOrNull()
                            if (name.isNotBlank() && duration != null && duration > 0) {
                                val habit = Habit(nextId++, name.trim(), duration, category, required, daily, difficulty.roundToInt())
                                habits.add(habit)
                                created++
                                lastCreated = habit.name
                                clearForm()
                            }
                        },
                        onClear = { clearForm() },
                        lastCreated = lastCreated
                    )
                }
            }
            if (habits.isEmpty()) {
                item { Text("Пока нет привычек. Добавьте первую кнопкой +.", color = Muted, modifier = Modifier.padding(12.dp)) }
            }
            items(habits, key = { it.id }) { habit ->
                HabitCard(
                    habit = habit,
                    onToggle = {
                        val index = habits.indexOfFirst { it.id == habit.id }
                        if (index >= 0) habits[index] = habits[index].copy(done = !habits[index].done)
                    },
                    onDelete = { habits.removeAll { it.id == habit.id } }
                )
            }
        }
        FloatingActionButton(
            onClick = { openForm() },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = Forest, contentColor = Color.White
        ) {
            Icon(painterResource(R.drawable.ic_add), contentDescription = "Добавить привычку")
        }
    }
}

@Composable
fun HabitCard(habit: Habit, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (habit.done) Mint else Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = habit.done, onCheckedChange = { onToggle() })
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    habit.name, fontWeight = FontWeight.SemiBold, fontSize = 17.sp,
                    textDecoration = if (habit.done) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    "${habit.category} · ${habit.minutes} мин",
                    color = Muted, style = MaterialTheme.typography.bodyMedium
                )
                val details = buildList {
                    if (habit.required) add("Обязательная")
                    if (habit.daily) add("Ежедневно")
                    add("Сложность ${habit.difficulty}/5")
                }.joinToString(" · ")
                Text(details, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            if (habit.done) {
                Icon(painterResource(R.drawable.ic_check), "Выполнено", tint = Forest, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(painterResource(R.drawable.ic_delete), "Удалить привычку", tint = Muted)
            }
        }
    }
}

@Composable
private fun HabitForm(
    name: String, onName: (String) -> Unit,
    minutes: String, onMinutes: (String) -> Unit,
    category: String, onCategory: (String) -> Unit,
    required: Boolean, onRequired: (Boolean) -> Unit,
    daily: Boolean, onDaily: (Boolean) -> Unit,
    difficulty: Float, onDifficulty: (Float) -> Unit,
    valid: Boolean, onAdd: () -> Unit, onClear: () -> Unit, lastCreated: String
) {
    val minutesValid = minutes.toIntOrNull()?.let { it > 0 } == true
    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, shadowElevation = 2.dp) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Новая привычка", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name, onValueChange = onName, modifier = Modifier.fillMaxWidth(),
                label = { Text("Название") }, singleLine = true
            )
            OutlinedTextField(
                value = minutes, onValueChange = onMinutes, modifier = Modifier.fillMaxWidth(),
                label = { Text("Время, мин") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = minutes.isNotEmpty() && !minutesValid,
                supportingText = { if (minutes.isNotEmpty() && !minutesValid) Text("Введите целое число больше нуля") }
            )
            Text("Категория", fontWeight = FontWeight.SemiBold)
            listOf("Здоровье", "Образование", "Работа", "Отдых").forEach { option ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = category == option, onClick = { onCategory(option) })
                    Spacer(Modifier.width(8.dp))
                    Text(option)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = required, onCheckedChange = onRequired)
                Spacer(Modifier.width(8.dp))
                Text("Обязательная")
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Ежедневно")
                Switch(checked = daily, onCheckedChange = onDaily)
            }
            Text("Сложность: ${difficulty.roundToInt()} из 5")
            Slider(value = difficulty, onValueChange = onDifficulty, valueRange = 1f..5f, steps = 3)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onAdd, enabled = valid) { Text("Добавить") }
                OutlinedButton(onClick = onClear) { Text("Очистить") }
            }
            if (lastCreated.isNotEmpty()) Text("Добавлена привычка: $lastCreated", color = Forest)
        }
    }
}
