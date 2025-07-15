package com.lazareer.ai.dailytasks.domain.usecase

import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository
import kotlinx.datetime.LocalDate

class AddTaskUseCase(
    private val taskRepository: TaskRepository
) {
    // CHANGE: The use case now returns the newly created Task on success.
    suspend operator fun invoke(
        title: String,
        description: String?,
        priority: Int,
        startDate: LocalDate
    ): Result<Task> { // It now returns Result<Task> instead of Result<Unit>
        if (title.isBlank()) {
            return Result.failure(IllegalArgumentException("Title cannot be empty."))
        }

        // The use case's responsibility is now to pass validated, clean data to the repository.
        // It no longer creates the Task object itself.
        return taskRepository.addTask(
            title = title,
            description = description,
            priority = priority,
            startDate = startDate
        )
    }
}