package com.lazareer.ai.dailytasks.data.remote.dto

import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Serializable
data class TaskDto(
    val id: String,
    val title: String,
    val description: String?,
    val status: String,
    val priority: Int,
    val startDate: String, // e.g., "2023-12-20"
    val endDate: String? = null, // e.g., "2023-12-22" or null
    val lastModified: String,
)

// The mapping function now handles the new date fields.
@OptIn(ExperimentalTime::class)
fun TaskDto.toDomain(): Task {
    return Task(
        id = this.id,
        title = this.title,
        description = this.description,
        status = TaskStatus.valueOf(this.status),
        priority = this.priority,
        startDate = LocalDate.parse(this.startDate),
        endDate = this.endDate?.let { LocalDate.parse(it) }, // Parse only if not null
        lastModified = this.lastModified,
    )
}

@OptIn(ExperimentalTime::class)
fun Task.toDto(): TaskDto {
    return TaskDto(
        id = this.id,
        title = this.title,
        description = this.description,
        status = this.status.name,
        priority = this.priority,
        startDate = this.startDate.toString(),
        endDate = this.endDate?.toString(),
        lastModified = this.lastModified.toString()
    )
}
