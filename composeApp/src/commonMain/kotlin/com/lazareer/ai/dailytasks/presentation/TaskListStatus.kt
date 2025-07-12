package com.lazareer.ai.dailytasks.presentation

import com.lazareer.ai.dailytasks.domain.model.Task

data class TaskListState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)