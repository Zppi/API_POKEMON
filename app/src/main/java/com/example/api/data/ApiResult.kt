package com.example.api.data

import com.example.api.data.remote.dto.ApiErrorResponse
import com.google.gson.Gson
import okio.IOException
import retrofit2.HttpException

sealed interface ApiResult<out T>{
    data class Success<T>(val data:T): ApiResult<T>

    data class Error(
        val code: Int?,
        val message: String,
        val fieldError:Map<String, List<String>> = emptyMap(),
    ): ApiResult<Nothing>
}

suspend fun <T> safeApiCall(call:suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(call())
} catch (e: HttpException) {
    val body = e.response()?.errorBody()?.string()
    val parsed = runCatching { Gson().fromJson(body, ApiErrorResponse::class.java) }.getOrNull()
    val message = when (e.code()) {
        401 -> parsed?.message ?: "Sesion expirada inicia sesion de nuevo"
        403 -> "No tienes permiso para realizar esta accion"
        404 -> "Recurso no econtrado"
        422 -> parsed?.message ?: "Revisa los datos ingresados en el formulario"
        429 -> "Muchos intentos espera un minuto"
        else -> "Error de servidor (" + e.code() + ")"
    }
    ApiResult.Error(e.code(), message, parsed?.errors.orEmpty())
 }catch (e: IOException){
    ApiResult.Error(null, "No hay conexion revisa tu internet")
}