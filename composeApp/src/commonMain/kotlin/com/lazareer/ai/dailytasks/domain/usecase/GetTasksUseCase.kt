package com.lazareer.ai.dailytasks.domain.usecase

import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

/**
 * Use case responsible for fetching tasks and preparing them for display for a given date range.
 * It calculates which tasks are "active" on each day within the range.
 */
class GetTasksUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(viewStartDate: LocalDate, viewEndDate: LocalDate): Result<Map<LocalDate, List<Task>>> {
        return taskRepository.getAllTasks().map { allTasks ->
            val dailyTasksMap = mutableMapOf<LocalDate, List<Task>>()
            var currentDate = viewStartDate
            val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

            while (currentDate <= viewEndDate) {
                val activeTasksForDay = allTasks.filter { task ->
                    // Warunek 1: Zadanie musi się już zacząć, aby było brane pod uwagę.
                    val hasStarted = currentDate >= task.startDate
                    if (!hasStarted) {
                        false
                    } else {
                        // Jeśli zadanie się zaczęło, sprawdzamy, czy nie powinno być ukryte.
                        if (task.isCompleted) {
                            // ZADANIE ZAKOŃCZONE: jest widoczne tylko w swoim zakresie dat.
                            currentDate <= task.endDate!!
                        } else {
                            // ZADANIE NIEZAKOŃCZONE (W TOKU):
                            // Kiedy je ukryć? TYLKO jeśli jest to zadanie "przenoszone" z przeszłości
                            // i próbujemy je wyświetlić w przyszłości.
                            val isRolloverTask = task.startDate <= today
                            val isFutureDay = currentDate > today

                            if (isRolloverTask && isFutureDay) {
                                false // Ukryj zadanie "przenoszone" w przyszłości.
                            } else {
                                true // Pokaż we wszystkich innych przypadkach (np. przyszłe zadanie w przyszłym dniu).
                            }
                        }
                    }
                }

                val sortedTasks = activeTasksForDay.sortedWith(
                    compareBy<Task> { it.isCompleted }
                        .thenByDescending { it.priority }
                )

                dailyTasksMap[currentDate] = sortedTasks
                currentDate = currentDate.plus(1, DateTimeUnit.DAY)
            }
            dailyTasksMap//.toSortedMap()
        }
    }
}