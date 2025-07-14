package com.lazareer.ai.dailytasks.domain.model

/**
 * Represents the status of a task.
 * This is a core part of our domain model.
 */
enum class TaskStatus {
    IN_PROGRESS,
    COMPLETED,
    ABANDONED;

    // Helper function to check if the task is in a terminal state
    fun isTerminal(): Boolean {
        return this == COMPLETED || this == ABANDONED
    }
}