package com.example.api.ui.screens.auth

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.data.local.SessionManager
import com.example.api.data.remote.RetrofitClient
import com.example.api.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class AuthUiState(
    val cargando: Boolean = false,
    val logueando: Boolean = false,
    val mensaje: String? = null
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val sesion = SessionManager(app)
    private val repo = AuthRepository(RetrofitClient.create(sesion), sesion)
    var uiState by mutableStateOf(AuthUiState(cargando = true))
        private set

    init {
        viewModelScope.launch {
            uiState = AuthUiState(logueando = sesion.getToken() != null)
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        confirmacion: String,
        region: String,
    ) = ejecutar(true, "Registro hecho") {
        repo.register(name, email, password, confirmacion, region)
    }

    fun login(email: String, password: String) =
        ejecutar(true, null) { repo.login(email, password) }

    fun logout() = ejecutar(false, "Sesion cerrada"){ repo.logout()}

    private fun ejecutar(
        logueadoExito: Boolean,
        mensajeExito: String?,
        accion: suspend () -> Result<Unit>
    ) {
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, mensaje = null)
            accion().onSuccess {
                uiState = AuthUiState(logueando = logueadoExito, mensaje = mensajeExito)
            }
                .onFailure {
                    uiState = uiState.copy(cargando = false, mensaje = it.message)
                }
        }
    }
}