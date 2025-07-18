package com.lazareer.ai.dailytasks.data.remote

import com.lazareer.ai.dailytasks.data.remote.dto.CreateTaskRequest
import com.lazareer.ai.dailytasks.data.remote.dto.TaskDto
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import io.ktor.utils.io.*
import kotlinx.datetime.*
import kotlinx.serialization.json.Json
import com.benasher44.uuid.uuid4 // We need this for mocking

// This is our in-memory "database"
private val mockTasks = mutableListOf<TaskDto>().apply {
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    // ... add your initial data here ...
//    add(
//        TaskDto(
//            "1",
//            "Design database schema",
//            null,
//            "COMPLETED",
//            2,
//            today.minus(2, DateTimeUnit.DAY).toString(),
//            today.minus(1, DateTimeUnit.DAY).toString(),
//            Clock.System.now().toString()
//        )
//    )
//    add(
//        TaskDto(
//            "2",
//            "Implement login feature",
//            "Use OAuth2.",
//            "IN_PROGRESS",
//            2,
//            today.minus(1, DateTimeUnit.DAY).toString(),
//            null,
//            Clock.System.now().toString()
//        )
//    )
}

// This function CREATES and RETURNS the mock engine
fun createMockEngine(): MockEngine {
    val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    return MockEngine { request ->
        when (request.url.encodedPath) {
            "/v1/tasks" -> { // Note: Path now includes the base path part
                when (request.method) {
                    HttpMethod.Get -> respond(
                        content = json.encodeToString(mockTasks),
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                    HttpMethod.Post -> {
                        // 1. Decode the incoming request (which has no ID).
                        val requestDto = json.decodeFromString<CreateTaskRequest>(request.body.toByteArray().decodeToString())

                        // 2. Simulate server behavior: generate ID, set status, create full DTO.
                        val newFullTaskDto = TaskDto(
                            id = uuid4().toString(), // Server generates the ID
                            title = requestDto.title,
                            description = requestDto.description,
                            status = "IN_PROGRESS", // Server sets the default status
                            priority = requestDto.priority,
                            startDate = requestDto.startDate,
                            endDate = null,
                            lastModified = Clock.System.now().toString()
                        )

                        // 3. Add the new task to our in-memory list.
                        mockTasks.add(newFullTaskDto)

                        // 4. Respond with the full, newly created object.
                        respond(
                            content = json.encodeToString(newFullTaskDto),
                            status = HttpStatusCode.Created,
                            headers = headersOf(HttpHeaders.ContentType, "application/json")
                        )
                    }
                    else -> error("Unhandled method ${request.method} for /tasks")
                }
            }
            else -> {
                if (request.url.encodedPath.startsWith("/v1/tasks/")) {
                    val id = request.url.encodedPath.substringAfterLast('/')
                    when (request.method) {
                        HttpMethod.Put -> {
                            val taskDto = json.decodeFromString<TaskDto>(request.body.toByteArray().decodeToString())
                            val index = mockTasks.indexOfFirst { it.id == taskDto.id }
                            if (index != -1) {
                                mockTasks[index] = taskDto
                                respond(
                                    content = json.encodeToString(mockTasks[index]),
                                    status = HttpStatusCode.OK,
                                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                                )
                            } else {
                                respondError(HttpStatusCode.NotFound)
                            }
                        }
                        HttpMethod.Delete -> {
                            val removed = mockTasks.removeAll { it.id == id }
                            if (removed) {
                                respond(ByteReadChannel.Empty, status = HttpStatusCode.NoContent)
                            } else {
                                respondError(HttpStatusCode.NotFound)
                            }
                        }
                        else -> error("Unhandled method ${request.method} for /tasks/$id")
                    }
                } else {
                    error("Unhandled request: ${request.url.encodedPath}")
                }
            }
        }
    }
}