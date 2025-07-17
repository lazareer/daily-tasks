package com.lazareer.ai.dailytasks.data.repository

import com.lazareer.ai.dailytasks.data.remote.dto.CreateTaskRequest
import com.lazareer.ai.dailytasks.data.remote.dto.TaskDto
import com.lazareer.ai.dailytasks.data.remote.dto.toDomain
import com.lazareer.ai.dailytasks.data.remote.dto.toDto
import com.lazareer.ai.dailytasks.domain.error.TaskError
import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.datetime.LocalDate
import kotlinx.io.IOException

class TaskRepositoryImpl(
    private val client: HttpClient,
) : TaskRepository {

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

    override suspend fun getAllTasks(): Result<List<Task>> {
        return safeApiCall { client.get("tasks").body<List<TaskDto>>().map { it.toDomain() } }
    }

    override suspend fun addTask(
        title: String,
        description: String?,
        priority: Int,
        startDate: LocalDate,
    ): Result<Task> {
        // 1. Create the request object without an ID.
        val requestBody = CreateTaskRequest(
            title = title,
            description = description,
            startDate = startDate.toString(),
            priority = 0
        )

        return safeApiCall {
            // 2. Send the POST request and expect the full TaskDto in the response body.
            val createdTaskDto: TaskDto = client.post("tasks") {
                contentType(ContentType.Application.Json)
                setBody(requestBody)
            }.body()

            // 3. Convert the response DTO to our domain model and return it.
            createdTaskDto.toDomain()
        }
    }

    override suspend fun updateTask(task: Task): Result<Task> {
        val requestBody = task.toDto()
        return safeApiCall {
            client.put("tasks/${task.id}") {
                setBody(requestBody)
            }.body<TaskDto>().toDomain()
        }
    }

    override suspend fun deleteTask(taskId: String): Result<Unit> {
        return safeApiCall { client.delete("tasks/$taskId") }
    }
}