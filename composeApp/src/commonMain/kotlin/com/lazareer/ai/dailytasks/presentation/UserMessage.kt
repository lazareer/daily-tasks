package com.lazareer.ai.dailytasks.presentation

import org.jetbrains.compose.resources.StringResource

/**
 * Represents a one-time message to be shown to the user (e.g., in a SnackBar).
 * @param id A unique identifier to help manage the message's lifecycle.
 * @param message The StringResource to be displayed.
 */
data class UserMessage(
    val id: String,
    val message: StringResource
)
