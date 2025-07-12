package com.lazareer.ai.dailytasks.data.remote.dto

import com.lazareer.ai.dailytasks.domain.model.Task
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class TaskDto(
    val id: String,
    val title: String,
    val description: String?,
    val isCompleted: Boolean,
    val priority: Int,
    val startDate: String, // e.g., "2023-12-20"
    val endDate: String? = null // e.g., "2023-12-22" or null
)

// The mapping function now handles the new date fields.
fun TaskDto.toDomain(): Task {
    return Task(
        id = this.id,
        title = this.title,
        description = this.description,
        isCompleted = this.isCompleted,
        priority = this.priority,
        startDate = LocalDate.parse(this.startDate),
        endDate = this.endDate?.let { LocalDate.parse(it) } // Parse only if not null
    )
}
