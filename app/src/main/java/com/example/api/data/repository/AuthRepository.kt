package com.example.api.data.repository

import com.example.api.data.ApiResult
import com.example.api.data.local.TokenManager
import com.example.api.data.remote.PokeApiService
import com.example.api.data.remote.dto.AuthResponse
import com.example.api.data.remote.dto.LoginRequest
import com.example.api.data.remote.dto.RegisterRequest
import com.example.api.data.remote.dto.TrainerDto
import com.example.api.data.safeApiCall
import org.json.JSONObject
import retrofit2.Response

class AuthRepository(private val api: PokeApiService, private val session: TokenManager) {

    suspend fun register(
        name: String,
        email: String,
        password: String,
        confirmacion: String,
        region: String
    ) : ApiResult<TrainerDto> {
        val result = safeApiCall {
            api.register(RegisterRequest(name,email, password, confirmacion, region.ifBlank { null }))
        }
        return when (result){
            is ApiResult.Success -> {
                session.saveSession(result.data.access_token, result.data.trainer.id)
                ApiResult.Success(result.data.trainer)
            }
            is ApiResult.Error -> result
        }
    }

    suspend fun login(email: String, password: String): ApiResult<TrainerDto> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        return when (result) {
            is ApiResult.Success -> {
                session.saveSession(result.data.access_token,result.data.trainer.id)
                ApiResult.Success(result.data.trainer)
            }
            is ApiResult.Error -> result
        }
    }

    suspend fun logout(): ApiResult<Unit> {
        safeApiCall { api.logout() }
        session.clear()
        return ApiResult.Success(Unit)
    }


    private fun mensajeError(r: Response<*>): String {
        val texto = r.errorBody()?.string().orEmpty()
        return runCatching { JSONObject(texto).getString("message") }
            .getOrDefault("Error ${r.code()}")
    }
}