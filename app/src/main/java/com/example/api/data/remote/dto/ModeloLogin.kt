package com.example.api.data.remote.dto

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val password_confirmation: String,
    val region: String? = null,
    val device_name: String = "android"
)

data class LoginRequest(
    val email: String,
    val password: String,
    val device_name: String = "android"
)

data class TrainerDto(
    val id: Int,
    val name: String,
    val email: String,
    val region: String
)

data class AuthResponse(
    val trainer: TrainerDto,
    val access_token: String,
    val token_type: String
)



data class MessageResponse(val message: String)