package com.lazareer.ai.dailytasks.domain.error

/**
 * A sealed interface representing all possible domain-specific errors in the application.
 * This allows the presentation layer to handle errors in a type-safe manner.
 * It extends Throwable to be compatible with Kotlin's Result class.
 */
sealed class TaskError() : Throwable() {
    data object NetworkError : TaskError()
    data object TaskNotFound : TaskError()
    data class ValidationError(override val message: String) : TaskError()
    data class DatabaseError(override val message: String?) : TaskError()
    data class UnknownError(override val message: String?) : TaskError()
}