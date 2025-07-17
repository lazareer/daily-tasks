package com.lazareer.ai.dailytasks.presentation

import com.lazareer.ai.dailytasks.domain.model.Task
import kotlinx.datetime.LocalDate

data class TaskBoardState(
    // The data is now a map of Date -> List of Tasks
    val groupedTasks: Map<LocalDate, List<Task>> = emptyMap(),
    val isLoading: Boolean = false,
    val userMessages: List<UserMessage> = emptyList(),

    val taskInEditor: Task? = null,
    val isEditorDialogVisible: Boolean = false,
    // We can add more state info later, e.g., selectedDate
)