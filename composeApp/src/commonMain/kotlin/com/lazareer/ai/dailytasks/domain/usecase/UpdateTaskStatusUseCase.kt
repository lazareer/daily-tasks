package com.lazareer.ai.dailytasks.domain.usecase

import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

/**
 * Updates specified task's status.
 */
class UpdateTaskStatusUseCase(private val taskRepository: TaskRepository) {
    suspend operator fun invoke(task: Task, newStatus: TaskStatus): Result<Task> {
        val updatedTask = task.copy(
            status = newStatus,
            // Set the end date if the status is terminal; otherwise, remove it.
            endDate = if (newStatus.isTerminal()) {
                Clock.System.todayIn(TimeZone.currentSystemDefault())
            } else {
                null
            }
        )
        return taskRepository.updateTask(updatedTask)
    }
}