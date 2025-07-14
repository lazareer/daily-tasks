package com.lazareer.ai.dailytasks.data.repository

import com.lazareer.ai.dailytasks.data.remote.ApiClient
import com.lazareer.ai.dailytasks.data.remote.FakeTaskApi
import com.lazareer.ai.dailytasks.data.remote.dto.TaskDto
import com.lazareer.ai.dailytasks.data.remote.dto.toDomain
import com.lazareer.ai.dailytasks.data.remote.dto.toDto
import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import kotlinx.datetime.LocalDate

class TaskRepositoryImpl(
    private val api: FakeTaskApi,
) : TaskRepository {

    private val client = ApiClient.client

    override suspend fun getAllTasks(): Result<List<Task>> {
        return try {
            val tasks = api.getAllTasks()
            Result.success(tasks.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
//        return runCatching {
//            client.get("tasks") // Assuming endpoint /tasks
//                .body<List<TaskDto>>()
//                .map { it.toDomain() } // Mapping the DTO list to a list of domain models
//        }
    }

    override suspend fun addTask(
        title: String,
        description: String?,
        startDate: LocalDate
    ): Result<Task> {
        return runCatching {
            // We create a "request body" - the object that we will send to the API
            val requestBody = TaskDto(
                id = "", // ID will be assigned by the server
                title = title,
                description = description,
                status = TaskStatus.IN_PROGRESS.name,
                priority = 0, // Default priority,
                startDate = startDate.toString(),
            )

            client.post("tasks") {
                setBody(requestBody)
            }.body<TaskDto>().toDomain()
        }
    }

    override suspend fun updateTask(task: Task): Result<Task> {
        return try {
            api.updateTask(task.toDto())
            Result.success(task)
        } catch (exception: Exception) {
            Result.failure(exception)
        }

//        return runCatching {
//            val requestBody = TaskDto(
//                id = task.id,
//                title = task.title,
//                description = task.description,
//                status = task.status.name,
//                priority = task.priority,
//                startDate = task.startDate.toString(),
//                endDate = task.endDate?.toString()
//            )
//            client.put("tasks/${task.id}") { // Assuming endpoint PUT /tasks/{id}
//                setBody(requestBody)
//            }.body<TaskDto>().toDomain()
//        }
    }

    override suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            api.deleteTask(taskId)
            Result.success(Unit)
        } catch(exception: Exception) {
            Result.failure(exception)
        }
//        return runCatching {
//            client.delete("tasks/$taskId") // Assuming endpoint DELETE /tasks/{id}
//            // We don't expect a body in the response, so we return Unit
//        }
    }
}