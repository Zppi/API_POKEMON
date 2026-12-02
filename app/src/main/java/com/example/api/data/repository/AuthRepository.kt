package com.example.api.data.repository

import com.example.api.data.local.TokenManager
import com.example.api.data.remote.PokePokeApiService
import com.example.api.data.remote.dto.AuthResponse
import com.example.api.data.remote.dto.LoginRequest
import com.example.api.data.remote.dto.RegisterRequest
import org.json.JSONObject
import retrofit2.Response

class AuthRepository(private val api: PokePokeApiService, private val session: TokenManager) {

    suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmacion: String,
        region: String
    ) = runCatching {
        val r = api.register(
            RegisterRequest(name, email, password, confirmacion, region.ifBlank { null })
        )
        guardarToken(r)
    }

    suspend fun login(email: String, password: String) = runCatching {
        guardarToken(api.login(LoginRequest(email, password)))
    }

    suspend fun logout() = runCatching {
        val r = api.logout()
        if (!r.isSuccessful && r.code() != 401) error(mensajeError(r))
        session.clear()
    }

    private suspend fun guardarToken(r: Response<AuthResponse>) {
        if (!r.isSuccessful) error(mensajeError(r))
        val body = r.body() ?: error("Respuesta vacia")
        session.saveToken(body.access_token)
    }

    private fun mensajeError(r: Response<*>): String {
        val texto = r.errorBody()?.string().orEmpty()
        return runCatching { JSONObject(texto).getString("message") }
            .getOrDefault("Error ${r.code()}")
    }
}