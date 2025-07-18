package com.lazareer.ai.dailytasks.domain.repository

import com.lazareer.ai.dailytasks.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

/**
 * Contract for the repository managing tasks.
 * Defines operations that can be performed on tasks,
 * regardless of the data source (network, local database).
 */
interface TaskRepository {

    /**
     * Provides a flow of all tasks.
     * @return Flow emitting a list of tasks.
     */
    fun getTasksFlow(): Flow<List<Task>>

    suspend fun syncTasks(): Result<Unit>

    /**
     * Adds a new task.
     * @param title The title of the new task.
     * @param description The description of the new task.
     * @param startDate The start date of the new task.
     * @return Result with the newly created task or an error.
     */
    suspend fun addTask(title: String, description: String?, priority: Int, startDate: LocalDate): Result<Task>

    /**
     * Updates an existing task.
     * @param task The updated task object.
     * @return Result with the updated task or an error.
     */
    suspend fun updateTask(task: Task): Result<Task>

    /**
     * Deletes a task with the given ID.
     * @param taskId The identifier of the task to delete.
     * @return Result with success information (Unit) or an error.
     */
    suspend fun deleteTask(taskId: String): Result<Unit>
}