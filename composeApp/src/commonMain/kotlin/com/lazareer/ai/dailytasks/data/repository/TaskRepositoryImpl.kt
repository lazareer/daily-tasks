package com.lazareer.ai.dailytasks.data.repository

import com.lazareer.ai.dailytasks.data.remote.dto.CreateTaskRequest
import com.lazareer.ai.dailytasks.data.remote.dto.TaskDto
import com.lazareer.ai.dailytasks.data.remote.dto.toDomain
import com.lazareer.ai.dailytasks.data.remote.dto.toDto
import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.datetime.LocalDate

class TaskRepositoryImpl(
    private val client: HttpClient,
) : TaskRepository {

    override suspend fun getAllTasks(): Result<List<Task>> {
        return try {
            val taskDtos = client.get("tasks").body<List<TaskDto>>()
            Result.success(taskDtos.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addTask(
        title: String,
        description: String?,
        priority: Int,
        startDate: LocalDate,
    ): Result<Task> {
        return try {
            // 1. Create the request object without an ID.
            val requestBody = CreateTaskRequest(
                title = title,
                description = description,
                startDate = startDate.toString(),
                priority = 0
            )

            // 2. Send the POST request and expect the full TaskDto in the response body.
            val createdTaskDto: TaskDto = client.post("tasks") {
                contentType(ContentType.Application.Json)
                setBody(requestBody)
            }.body()

            // 3. Convert the response DTO to our domain model and return it.
            Result.success(createdTaskDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateTask(task: Task): Result<Task> {
        return try {
            val requestBody = task.toDto()
            val updatedTask = client.put("tasks/${task.id}") { // Assuming endpoint PUT /tasks/{id}
                setBody(requestBody)
            }.body<TaskDto>().toDomain()
            Result.success(updatedTask)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            client.delete("tasks/$taskId") // Assuming endpoint DELETE /tasks/{id}
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}