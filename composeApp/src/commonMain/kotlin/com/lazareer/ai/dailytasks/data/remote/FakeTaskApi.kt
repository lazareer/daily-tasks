package com.lazareer.ai.dailytasks.data.remote

import com.lazareer.ai.dailytasks.data.remote.dto.TaskDto
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import kotlinx.datetime.*

/**
 * A fake implementation of our backend API.
 * It simulates a network source and provides a static list of tasks.
 * Perfect for development and testing without a real backend.
 */
class FakeTaskApi {

    private val tasks: MutableList<TaskDto>

    init {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val yesterday = today.minus(1, DateTimeUnit.DAY)
        val twoDaysAgo = today.minus(2, DateTimeUnit.DAY)
        val tomorrow = today.plus(1, DateTimeUnit.DAY)

        tasks = mutableListOf(
            TaskDto(
                id = "1",
                title = "Zaprojektować bazę danych",
                description = "Schemat tabel dla użytkowników i zadań.",
                status = TaskStatus.COMPLETED.toString(),
                priority = 2,
                startDate = twoDaysAgo.toString(), // Zaczęło się 2 dni temu
                endDate = yesterday.toString() // Zakończyło się wczoraj
            ),
            TaskDto(
                id = "2",
                title = "Implementacja logowania",
                description = "Użycie OAuth2.",
                status = TaskStatus.IN_PROGRESS.toString(),
                priority = 2, // Wysoki
                startDate = yesterday.toString(), // Zaczęło się wczoraj
                endDate = null // Nie jest zakończone
            ),
            TaskDto(
                id = "3",
                title = "Cotygodniowe spotkanie zespołu",
                description = null,
                status = TaskStatus.IN_PROGRESS.toString(),
                priority = 1, // Średni
                startDate = today.toString(), // Zaczyna się dzisiaj
                endDate = null
            ),
            TaskDto(
                id = "4",
                title = "Refaktoryzacja modułu płatności",
                description = "Poprawa wydajności i czytelności kodu.",
                status = TaskStatus.IN_PROGRESS.toString(),
                priority = 0, // Niski
                startDate = today.toString(), // Zaczyna się dzisiaj
                endDate = null
            ),
            TaskDto(
                id = "5",
                title = "Przygotować wdrożenie na produkcję",
                description = "Checklista, backupy, powiadomienia.",
                status = TaskStatus.IN_PROGRESS.toString(),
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

    suspend fun updateTask(taskDto: TaskDto) {
        tasks.find { it.id == taskDto.id }?.let {
            tasks[tasks.indexOf(it)] = taskDto
        }
    }

    suspend fun deleteTask(taskId: String) {
        kotlinx.coroutines.delay(200)
        val removed = tasks.removeAll { it.id == taskId }
        if (!removed) {
            println("Error: Task with id $taskId not found for deletion.")
        }
    }

    suspend fun addTask(taskDto: TaskDto) {
        kotlinx.coroutines.delay(200)
        tasks.add(taskDto)
    }
}