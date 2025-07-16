package com.lazareer.ai.dailytasks.domain.usecase

import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository

/**
 * Use case responsible for handling the business logic of editing an existing task.
 */
class EditTaskUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(
        taskToUpdate: Task
    ): Result<Task> {
        // Basic validation
        if (taskToUpdate.title.isBlank()) {
            return Result.failure(IllegalArgumentException("Title cannot be empty."))
        }
        if (taskToUpdate.endDate != null && taskToUpdate.endDate < taskToUpdate.startDate) {
            return Result.failure(IllegalArgumentException("End date cannot be before start date."))
        }

        // The logic is simple: just pass the updated task object to the repository.
        return taskRepository.updateTask(taskToUpdate)
    }
}