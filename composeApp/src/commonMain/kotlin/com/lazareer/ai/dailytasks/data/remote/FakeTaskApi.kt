package com.lazareer.ai.dailytasks.data.remote

import com.lazareer.ai.dailytasks.data.remote.dto.TaskDto
import kotlinx.datetime.*

/**
 * A fake implementation of our backend API.
 * It simulates a network source and provides a static list of tasks.
 * Perfect for development and testing without a real backend.
 */
class FakeTaskApi {

    private val tasks: List<TaskDto>

    init {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val yesterday = today.minus(1, DateTimeUnit.DAY)
        val twoDaysAgo = today.minus(2, DateTimeUnit.DAY)
        val tomorrow = today.plus(1, DateTimeUnit.DAY)

        tasks = listOf(
            TaskDto(
                id = "1",
                title = "Zaprojektować bazę danych",
                description = "Schemat tabel dla użytkowników i zadań.",
                isCompleted = true, // To zadanie jest zakończone
                priority = 2, // Wysoki
                startDate = twoDaysAgo.toString(), // Zaczęło się 2 dni temu
                endDate = yesterday.toString() // Zakończyło się wczoraj
            ),
            TaskDto(
                id = "2",
                title = "Implementacja logowania",
                description = "Użycie OAuth2.",
                isCompleted = false, // Nadal aktywne
                priority = 2, // Wysoki
                startDate = yesterday.toString(), // Zaczęło się wczoraj
                endDate = null // Nie jest zakończone
            ),
            TaskDto(
                id = "3",
                title = "Cotygodniowe spotkanie zespołu",
                description = null,
                isCompleted = false, // Aktywne
                priority = 1, // Średni
                startDate = today.toString(), // Zaczyna się dzisiaj
                endDate = null
            ),
            TaskDto(
                id = "4",
                title = "Refaktoryzacja modułu płatności",
                description = "Poprawa wydajności i czytelności kodu.",
                isCompleted = false, // Aktywne
                priority = 0, // Niski
                startDate = today.toString(), // Zaczyna się dzisiaj
                endDate = null
            ),
            TaskDto(
                id = "5",
                title = "Przygotować wdrożenie na produkcję",
                description = "Checklista, backupy, powiadomienia.",
                isCompleted = false,
                priority = 1,
                startDate = tomorrow.toString(), // Zaczyna się jutro
                endDate = null
            )
        )
    }

    suspend fun getAllTasks(): List<TaskDto> {
        // Simulate network delay
        kotlinx.coroutines.delay(500) // 0.5 sekundy opóźnienia
        return tasks
    }
}