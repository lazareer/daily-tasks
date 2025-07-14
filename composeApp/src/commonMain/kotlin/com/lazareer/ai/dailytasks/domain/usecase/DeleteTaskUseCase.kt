package com.lazareer.ai.dailytasks.domain.usecase

import com.lazareer.ai.dailytasks.domain.repository.TaskRepository

/**
 * Use case responsible for deleting a task.
 */
class DeleteTaskUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(taskId: String): Result<Unit> {
        // Here you could add validation logic, e.g., check if the user has permission.
        // For now, we just pass the call to the repository.
        return taskRepository.deleteTask(taskId)
    }
}