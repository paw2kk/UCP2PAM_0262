package com.example.ucp2pam_0262.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class User(
    val id: String,
    val username: String,
    val email: String? = null
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: User
)

data class RegisterResponse(
    val message: String,
    val data: User? = null
)

data class ValidationErrorItem(
    val msg: String? = null,
    val path: String? = null
)

data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)
