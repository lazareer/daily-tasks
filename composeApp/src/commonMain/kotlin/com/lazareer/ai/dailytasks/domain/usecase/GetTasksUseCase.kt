package com.lazareer.ai.dailytasks.domain.usecase

import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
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
    operator fun invoke(): Flow<List<Task>> {
        return taskRepository.getTasksFlow()
    }

//    operator fun invoke(viewStartDate: LocalDate, viewEndDate: LocalDate): Result<Map<LocalDate, List<Task>>> {
//        return taskRepository.getAllTasks().map { allTasks ->
//            val dailyTasksMap = mutableMapOf<LocalDate, List<Task>>()
//            var currentDate = viewStartDate
//            val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
//
//            while (currentDate <= viewEndDate) {
//                val activeTasksForDay = allTasks.filter { task ->
//                    if (currentDate < task.startDate) {
//                        false
//                    } else if (task.status.isTerminal()) { // If the task is completed or abandoned
//                        currentDate <= task.endDate!!
//                    } else { // If it's IN_PROGRESS
//                        val isFutureTask = task.startDate > today
//                        if (isFutureTask) {
//                            currentDate == task.startDate
//                        } else {
//                            currentDate <= today
//                        }
//                    }
//                }
//
//                val sortedTasks = activeTasksForDay.sortedWith(
//                    compareBy<Task> { it.status.isTerminal() }
//                        .thenByDescending { it.priority }
//                )
//
//                dailyTasksMap[currentDate] = sortedTasks
//                currentDate = currentDate.plus(1, DateTimeUnit.DAY)
//            }
//            dailyTasksMap//.toSortedMap()
//        }
//    }
}