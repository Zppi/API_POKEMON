package com.example.api.ui.screens.auth

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.api.data.ApiResult
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.api.PokeTrainerApp
import com.example.api.data.local.TokenManager
import com.example.api.data.remote.NetworkModule
import com.example.api.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val cargando: Boolean = false,
    val logueando: Boolean = false,
    val mensaje: String? = null
)

class AuthViewModel(private val repo: AuthRepository, private val sesion: TokenManager): ViewModel(){
    private val _uiState = MutableStateFlow(AuthUiState(cargando = true))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = AuthUiState(logueando = sesion.getToken() != null)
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
        accion: suspend () -> ApiResult<*>
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensaje = null) }
            when (val result = accion()){
                is ApiResult.Success ->
                    _uiState.value = AuthUiState(logueando = logueadoExito, mensaje = mensajeExito)
                is ApiResult.Error ->
                    _uiState.update { it.copy(cargando = false, mensaje = result.message) }
            }
        }
    }

    companion object{
        val factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                as PokeTrainerApp
                AuthViewModel(app.container.authRepository, app.container.tokenManager)
            }
        }
    }
}