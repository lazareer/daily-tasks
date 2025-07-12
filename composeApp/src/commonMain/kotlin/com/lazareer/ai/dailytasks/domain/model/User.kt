package com.lazareer.ai.dailytasks.domain.model

/**
 * Represents an application user.
 *
 * @property id Unique user identifier.
 * @property email Email address used for login.
 * @property displayName Name displayed in the application.
 */
data class User(
    val id: String,
    val email: String,
    val displayName: String?
)
