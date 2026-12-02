package com.example.api.data.remote.dto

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