package com.lazareer.ai.dailytasks.presentation

/**
 * Represents all possible actions a user can perform on a single task item.
 * Using a sealed class/enum makes the event handling in the ViewModel clean and type-safe.
 */
enum class TaskAction {
    MARK_COMPLETED,
    MARK_ABANDONED,
    RESTORE, // Restore to IN_PROGRESS state
    EDIT,
    DELETE
}