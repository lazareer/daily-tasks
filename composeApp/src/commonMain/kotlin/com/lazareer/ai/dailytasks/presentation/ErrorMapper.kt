package com.lazareer.ai.dailytasks.presentation

import com.lazareer.ai.dailytasks.domain.error.TaskError
import daily_tasks_ai.composeapp.generated.resources.Res
import daily_tasks_ai.composeapp.generated.resources.error_database
import daily_tasks_ai.composeapp.generated.resources.error_network
import daily_tasks_ai.composeapp.generated.resources.error_task_not_found
import daily_tasks_ai.composeapp.generated.resources.error_unknown
import daily_tasks_ai.composeapp.generated.resources.error_validation
import org.jetbrains.compose.resources.StringResource

/**
 * Maps a domain-specific TaskError to a user-facing, translatable StringResource.
 * This is a presentation-layer concern.
 */
fun TaskError.toStringResource(): StringResource {
    return when (this) {
        is TaskError.NetworkError -> Res.string.error_network
        is TaskError.TaskNotFound -> Res.string.error_task_not_found
        is TaskError.ValidationError -> Res.string.error_validation
        is TaskError.DatabaseError -> Res.string.error_database
        is TaskError.UnknownError -> Res.string.error_unknown
    }
}