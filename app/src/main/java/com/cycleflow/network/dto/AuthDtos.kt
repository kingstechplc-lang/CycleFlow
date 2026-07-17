package com.cycleflow.network.dto

data class AuthRequest(val email: String, val password: String)

data class AuthResponse(
    val user: UserData,
    val token: String
)

data class UserData(val id: Int, val email: String)

data class UserResponse(
    val id: Int,
    val email: String,
    val created_at: String?
)

data class MessageResponse(val message: String)
