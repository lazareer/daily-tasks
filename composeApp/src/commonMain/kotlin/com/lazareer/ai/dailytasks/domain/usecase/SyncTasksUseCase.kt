package com.lazareer.ai.dailytasks.domain.usecase

import com.lazareer.ai.dailytasks.domain.repository.TaskRepository

/**
 * A use case dedicated to the business logic of synchronizing local data
 * with the remote server.
 * It acts as an abstraction layer between the ViewModel and the repository.
 */
class SyncTasksUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        // In the future, more complex logic could live here, e.g., deciding
        // *when* to sync, checking network status, handling specific sync errors, etc.
        // For now, it simply delegates the call to the repository.
        return taskRepository.syncTasks()
    }
}