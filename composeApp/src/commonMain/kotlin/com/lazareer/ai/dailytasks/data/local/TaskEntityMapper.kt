package com.lazareer.ai.dailytasks.data.local

import com.lazareer.ai.dailytasks.data.remote.dto.TaskDto
import com.lazareer.ai.dailytasks.database.TaskEntity
import com.lazareer.ai.dailytasks.domain.model.Task
import com.lazareer.ai.dailytasks.domain.model.TaskStatus
import kotlinx.datetime.LocalDate
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
fun TaskEntity.toDomain(): Task {
    return Task(
        id = this.id,
        title = this.title,
        description = this.description,
        status = this.status, // This is already a TaskStatus thanks to our adapter
        priority = this.priority.toInt(),
        startDate = LocalDate.parse(this.startDate),
        endDate = this.endDate?.let { LocalDate.parse(it) },
        lastModified = this.lastModified,
    )
}

fun TaskDto.toEntity(): TaskEntity {
    return TaskEntity(
        id = this.id,
        title = this.title,
        description = this.description,
        status = TaskStatus.valueOf(this.status),
        priority = this.priority.toLong(),
        startDate = this.startDate,
        endDate = this.endDate,
        lastModified = this.lastModified,
        isDirty = false,
        isDeleted = false
    )
}