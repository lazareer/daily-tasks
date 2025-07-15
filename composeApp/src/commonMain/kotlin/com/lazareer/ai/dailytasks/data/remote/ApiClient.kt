package com.lazareer.ai.dailytasks.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class ApiClient(engine: HttpClientEngine) {

    private val BASE_URL = "https://your.api.backend.com/v1/" // TODO: Change to the real URL of your backend

    val client: HttpClient = HttpClient(engine) {
        // Plugin configuration for automatic JSON serialization/deserialization
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true // Important when the API returns more fields than we have in the DTO
            })
        }

        // Default configuration for each request
        defaultRequest {
            url(BASE_URL)
            contentType(ContentType.Application.Json)
            // In the future, we will add an authorization token here, for example
            // header("Authorization", "Bearer $token")
        }
    }
}