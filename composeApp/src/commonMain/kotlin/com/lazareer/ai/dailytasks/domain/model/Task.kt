package com.lazareer.ai.dailytasks.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Represents a single task in the system. This model supports tasks that span multiple days.
 * This is our core domain model.
 *
 * @property id Unique identifier for the task.
 * @property title The title of the task.
 * @property description An optional, longer description.
 * @property status The status of the task.
 * @property priority The priority of the task.
 * @property startDate The date from which the task becomes active and visible.
 * @property endDate The date the task was completed. Null if the task is not yet completed.
 */
@OptIn(ExperimentalTime::class)
data class Task(
    val id: String,
    val title: String,
    val description: String?,
    val status: TaskStatus,
    val priority: Int,
    val startDate: LocalDate,
    val endDate: LocalDate?, // Nullable: a task is open-ended until completed
    val lastModified: String,
)
