package Modelos

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
    val region: String? = null,
    @SerializedName("device_name") val deviceName: String = "android"
)

data class LoginRequest(
    val email: String,
    val password: String,
    @SerializedName("device_name") val deviceName: String = "android"
)

data class Trainer(
    val id: Int,
    val name: String,
    val email: String,
    val region: String
)

data class AuthResponse(
    val trainer: Trainer,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String
)

data class MessageResponse(val message: String)