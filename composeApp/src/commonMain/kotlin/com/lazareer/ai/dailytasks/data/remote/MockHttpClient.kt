//package com.lazareer.ai.dailytasks.data.remote
//
//import com.lazareer.ai.dailytasks.data.remote.dto.TaskDto
//import io.ktor.client.*
//import io.ktor.client.engine.mock.*
//import io.ktor.client.plugins.contentnegotiation.*
//import io.ktor.http.*
//import io.ktor.serialization.kotlinx.json.*
//import kotlinx.datetime.*
//import kotlinx.serialization.encodeToString
//import kotlinx.serialization.json.Json
//
//// This is our in-memory "database" that the mock client will operate on.
//private val mockTasks = mutableListOf<TaskDto>().apply {
//    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
//    val yesterday = today.minus(1, DateTimeUnit.DAY)
//    val twoDaysAgo = today.minus(2, DateTimeUnit.DAY)
//    val tomorrow = today.plus(1, DateTimeUnit.DAY)
//
//    // Initial data
//    add(TaskDto("1", "Design database schema", null, "COMPLETED", 2, twoDaysAgo.toString(), yesterday.toString()))
//    add(TaskDto("2", "Implement login feature", "Use OAuth2.", "IN_PROGRESS", 2, yesterday.toString(), null))
//    add(TaskDto("3", "Weekly team meeting", null, "IN_PROGRESS", 1, today.toString(), null))
//    // Add other tasks if you want...
//}
//
//fun createMockHttpClient(): HttpClient {
//    val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
//
//    val mockEngine = MockEngine { request ->
//        when {
//            // GET /tasks
//            request.method == HttpMethod.Get && request.url.encodedPath == "/tasks" -> {
//                respond(
//                    content = json.encodeToString(mockTasks),
//                    status = HttpStatusCode.OK,
//                    headers = headersOf(HttpHeaders.ContentType, "application/json")
//                )
//            }
//            // POST /tasks
//            request.method == HttpMethod.Post && request.url.encodedPath == "/tasks" -> {
//                val taskDto = json.decodeFromString<TaskDto>(request.body.toByteArray().decodeToString())
//                mockTasks.add(taskDto)
//                respond(content = "", status = HttpStatusCode.Created)
//            }
//            // PUT /tasks/{id}
//            request.method == HttpMethod.Put && request.url.encodedPath.startsWith("/tasks/") -> {
//                val taskDto = json.decodeFromString<TaskDto>(request.body.toByteArray().decodeToString())
//                val index = mockTasks.indexOfFirst { it.id == taskDto.id }
//                if (index != -1) {
//                    mockTasks[index] = taskDto
//                    respond(content = "", status = HttpStatusCode.OK)
//                } else {
//                    respond(content = "Task not found", status = HttpStatusCode.NotFound)
//                }
//            }
//            // DELETE /tasks/{id}
//            request.method == HttpMethod.Delete && request.url.encodedPath.startsWith("/tasks/") -> {
//                val id = request.url.encodedPath.substringAfterLast('/')
//                val removed = mockTasks.removeAll { it.id == id }
//                if (removed) {
//                    respond(content = "", status = HttpStatusCode.NoContent)
//                } else {
//                    respond(content = "Task not found", status = HttpStatusCode.NotFound)
//                }
//            }
//            else -> {
//                error("Unhandled request: ${request.url.encodedPath}")
//            }
//        }
//    }
//
//    return HttpClient(mockEngine) {
//        // We still need ContentNegotiation to automatically serialize/deserialize our DTOs.
//        install(ContentNegotiation) {
//            json(json)
//        }
//    }
//}