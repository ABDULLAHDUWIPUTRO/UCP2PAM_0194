package com.example.ternakku.data.model

// ===== Request =====

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

// ===== Response =====

data class UserData(
    val id: String,
    val username: String,
    val email: String? = null   // respons login tidak mengirim email
)

data class RegisterResponse(
    val message: String,
    val data: UserData? = null
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserData
)