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
                    // Basic condition: do not show the task before its start date.
                    if (currentDate < task.startDate) {
                        false
                    } else if (task.isCompleted) {
                        // COMPLETED TASK: Show only within its date range.
                        currentDate <= task.endDate!!
                    } else {
                        // UNCOMPLETED TASK: We consider two cases.
                        val isFutureTask = task.startDate > today

                        if (isFutureTask) {
                            // CASE 1: FUTURE TASK
                            // Show it ONLY on its start date.
                            currentDate == task.startDate
                        } else {
                            // CASE 2: "CARRIED OVER" TASK (from the past or today)
                            // Show it up to and including today.
                            currentDate <= today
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