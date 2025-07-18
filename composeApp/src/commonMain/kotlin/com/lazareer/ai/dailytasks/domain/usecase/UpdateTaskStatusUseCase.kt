package com.lazareer.ai.dailytasks.domain.usecase

import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository
import kotlinx.datetime.LocalDate
import kotlin.time.ExperimentalTime

/**
 * Updates specified task's status.
 */
class UpdateTaskStatusUseCase(private val taskRepository: TaskRepository) {
    @OptIn(ExperimentalTime::class)
    suspend operator fun invoke(task: Task, newStatus: TaskStatus, contextDate: LocalDate): Result<Task> {
        val updatedTask = task.copy(
            status = newStatus,
            // Set the end date if the status is terminal; otherwise, remove it.
            endDate = if (newStatus.isTerminal()) {
                contextDate
            } else {
                null
            }
        )
        return taskRepository.updateTask(updatedTask)
    }
}