package ru.example.expenses

import java.io.IOException
import kotlinx.coroutines.delay

suspend fun loadDemo(fail: Boolean): List<Pair<String, Int>> {
    delay(5000)
    if (fail) throw IOException("Ошибка загрузки")

    return listOf(
        "Кофе" to 150,
        "Такси" to 500,
        "Обед" to 700,
        "Книга" to 900
    )
}
