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

data class UpdateTrainerRequest(
    val name: String? = null,
    val email: String? = null,
    val region: String? = null
)

data class StorePokemonRequest(
    val nombre: String,
    val tipo: String,
    val nivel: Int = 1
)

data class UpdatePokemonRequest(
    val nombre: String? = null,
    val tipo: String? = null,
    val nivel : Int? = null
)