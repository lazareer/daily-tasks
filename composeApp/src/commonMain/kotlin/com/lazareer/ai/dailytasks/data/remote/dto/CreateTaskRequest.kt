package com.lazareer.ai.dailytasks.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for creating a new task.
 * It does not contain an `id` or a `status`, as these are set by the server.
 */
@Serializable
data class CreateTaskRequest(
    val title: String,
    val description: String?,
    val priority: Int,
    val startDate: String // ISO date string, e.g., "2023-12-25"
)