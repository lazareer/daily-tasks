package com.lazareer.ai.dailytasks.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.benasher44.uuid.uuid4
import com.lazareer.ai.dailytasks.data.local.toDomain
import com.lazareer.ai.dailytasks.data.local.toEntity
import com.lazareer.ai.dailytasks.data.remote.dto.TaskDto
import com.lazareer.ai.dailytasks.data.remote.dto.toDto
import com.lazareer.ai.dailytasks.database.AppDatabase
import com.lazareer.ai.dailytasks.domain.error.TaskError
import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.io.IOException
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class TaskRepositoryImpl(
    private val client: HttpClient,
    database: AppDatabase,
) : TaskRepository {

    private val queries = database.taskEntityQueries

    private suspend inline fun <T> safeApiCall(apiCall: () -> T): Result<T> {
        return try {
            Result.success(apiCall())
        } catch (exception: ClientRequestException) {
            // Map specific HTTP errors
            if (exception.response.status == HttpStatusCode.NotFound) {
                Result.failure(TaskError.TaskNotFound)
            } else {
                Result.failure(TaskError.NetworkError)
            }
        } catch (exception: IOException) { // or other network-related exceptions
            Result.failure(TaskError.NetworkError)
        } catch (exception: Exception) {
            Result.failure(TaskError.UnknownError(exception.message))
        }
    }

    override fun getTasksFlow(): Flow<List<Task>> {
        return queries.selectAllVisibleTasks()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { taskEntities -> taskEntities.map { it.toDomain() } }
    }

    override suspend fun syncTasks(): Result<Unit> {
        return try {
            pullAndMergeRemoteChanges()
            pushLocalChanges()

            Result.success(Unit)
        } catch (exception: Exception) {
            val error = if (exception is IOException) TaskError.NetworkError else TaskError.UnknownError(exception.message)
            Result.failure(error)
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun addTask(
        title: String,
        description: String?,
        priority: Int,
        startDate: LocalDate,
    ): Result<Task> {
        return try {
            val newTimestamp = newTimestamp()

            val localTask = Task(
                id = uuid4().toString(),
                title = title,
                description = description,
                status = TaskStatus.IN_PROGRESS,
                priority = priority,
                startDate = startDate,
                endDate = null,
                lastModified = newTimestamp.toString()
            )

            queries.insertTask(
                id = localTask.id,
                title = localTask.title,
                description = localTask.description,
                status = localTask.status,
                priority = localTask.priority.toLong(),
                startDate = localTask.startDate.toString(),
                endDate = null,
                isDirty = true,
                isDeleted = false,
                lastModified = localTask.lastModified
            )

            Result.success(localTask)
        } catch (exception: Exception) {
            Result.failure(TaskError.DatabaseError(exception.message))
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun updateTask(task: Task): Result<Task> {
        return try {
            val newTimestamp = newTimestamp()

            queries.updateTask(
                id = task.id,
                title = task.title,
                description = task.description,
                status = task.status,
                priority = task.priority.toLong(),
                startDate = task.startDate.toString(),
                endDate = task.endDate?.toString(),
                isDirty = true,
                lastModified = newTimestamp.toString()
            )

            Result.success(task.copy(lastModified = newTimestamp.toString()))
        } catch (exception: Exception) {
            Result.failure(TaskError.DatabaseError(exception.message))
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            val newTimestamp = newTimestamp()

            queries.markAsDeleted(
                lastModified = newTimestamp.toString(),
                id = taskId,
            )
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(TaskError.DatabaseError(exception.message))
        }
    }

    private suspend fun pushLocalChanges() {
        val deletedTasks = queries.selectDeletedTasks().executeAsList()
        deletedTasks.map { taskEntity ->
            coroutineScope {
                async {
                    try {
                        client.delete("tasks/${taskEntity.id}")
                        queries.deletePermanently(taskEntity.id)
                    } catch (exception: Exception) { /* Error -> leave for next synchronization */ }
                }
            }
        }.awaitAll()

        val dirtyTasks = queries.selectDirtyTasks().executeAsList()
        dirtyTasks.map { taskEntity ->
            coroutineScope {
                async {
                    try {
                        val updatedDto = client.put("tasks/${taskEntity.id}") {
                            contentType(ContentType.Application.Json)
                            setBody(taskEntity.toDomain().toDto())
                        }.body<TaskDto>()

                        queries.markAsClean(id = updatedDto.id, lastModified = updatedDto.lastModified)
                    } catch (e: Exception) { /* Error -> leave for next synchronization */ }
                }
            }
        }.awaitAll()
    }

    private suspend fun pullAndMergeRemoteChanges() {
        val remoteTasks = client.get("tasks").body<List<TaskDto>>()

        queries.transaction {
            val remoteTaskIds = remoteTasks.map { it.id }.toSet()

            for (remoteTaskDto in remoteTasks) {
                val localTask = queries.selectTaskById(remoteTaskDto.id).executeAsOneOrNull()

                if (localTask == null) {
                    // The task from the server does not exist locally -> add it.
                    // We are using explicit parameters, as required by the generated API.
                    queries.insertTask(
                        id = remoteTaskDto.id,
                        title = remoteTaskDto.title,
                        description = remoteTaskDto.description,
                        status = TaskStatus.valueOf(remoteTaskDto.status),
                        priority = remoteTaskDto.priority.toLong(),
                        startDate = remoteTaskDto.startDate,
                        endDate = remoteTaskDto.endDate,
                        isDirty = false, // Data from the server is considered "clean"
                        isDeleted = false,
                        lastModified = remoteTaskDto.lastModified
                    )
                } else {
                    if (localTask.isDirty) {
                        // --- CONFLICT ---
                        // The local version has unsynced changes.
                        if (remoteTaskDto.lastModified > localTask.lastModified) {
                            // The server version is newer, so we overwrite the local change.
                            queries.insertTask(
                                id = remoteTaskDto.id,
                                title = remoteTaskDto.title,
                                description = remoteTaskDto.description,
                                status = TaskStatus.valueOf(remoteTaskDto.status),
                                priority = remoteTaskDto.priority.toLong(),
                                startDate = remoteTaskDto.startDate,
                                endDate = remoteTaskDto.endDate,
                                isDirty = false, // It's no longer "dirty" because we've accepted the server's version
                                isDeleted = false,
                                lastModified = remoteTaskDto.lastModified
                            )
                        }
                        // Otherwise, we do nothing. Our local change is newer and will be pushed later.
                    } else {
                        // No conflict, the local version is "clean".
                        if (remoteTaskDto.lastModified > localTask.lastModified) {
                            // The remote version is newer, so update the local one.
                            queries.insertTask(
                                id = remoteTaskDto.id,
                                title = remoteTaskDto.title,
                                description = remoteTaskDto.description,
                                status = TaskStatus.valueOf(remoteTaskDto.status),
                                priority = remoteTaskDto.priority.toLong(),
                                startDate = remoteTaskDto.startDate,
                                endDate = remoteTaskDto.endDate,
                                isDirty = false,
                                isDeleted = false,
                                lastModified = remoteTaskDto.lastModified
                            )
                        }
                    }
                }
            }

            // Handle tasks that were deleted on the server.
            val allLocalTasks = queries.selectAllTasks().executeAsList()
            for (localTask in allLocalTasks) {
                if (localTask.id !in remoteTaskIds && !localTask.isDirty) {
                    // The task exists locally but not on the server, AND it's not a new
                    // local task. This means it was deleted on another client.
                    queries.deletePermanently(localTask.id)
                }
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun newTimestamp(): Instant = Clock.System.now()
}