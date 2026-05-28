package com.example.tripsense.model

data class User(
    val email: String,
    val role: UserRole? = null
)

enum class UserRole {
    ADMIN, USER
}