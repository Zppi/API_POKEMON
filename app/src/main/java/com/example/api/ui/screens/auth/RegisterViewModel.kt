package com.example.api.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.api.PokeTrainerApp
import com.example.api.data.ApiResult
import com.example.api.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.Call

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fielErros: Map<String, String> = emptyMap(),
    val isRegistered: Boolean = false
)

class RegisterViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _uistate = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uistate.asStateFlow()

    fun onNameChange(v: String) = _uistate.update { it.copy(v, fielErros = it.fielErros - "name") }

    fun onEmailChange(v: String) =
        _uistate.update { it.copy(email = v, fielErros = it.fielErros - "email") }

    fun onPasswordChange(v: String) =
        _uistate.update { it.copy(password = v, fielErros = it.fielErros - "password") }

    fun onConfirmatioChange(v: String) =
        _uistate.update { it.copy(passwordConfirmation = v, fielErros = it.fielErros - "password") }

    fun onRegionChange(v: String) = _uistate.update { it.copy(region = v) }

    fun register() {
        val s = _uistate.value
        if (s.isLoading) return
        val errores = validate(s)
        if (errores.isNotEmpty()) {
            _uistate.update { it.copy(fielErros = errores, errorMessage = null) }
            return
        }
        viewModelScope.launch {
            _uistate.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    fielErros = emptyMap()
                )
            }
            val result = repo.register(
                s.name, s.email, s.password, s.passwordConfirmation, s.region
            )
            when (result) {
                is ApiResult.Success<*> ->
                    _uistate.update { it.copy(isLoading = false, isRegistered = true) }

                is ApiResult.Error ->
                    _uistate.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = if (result.fieldError.isEmpty()) result.message else null,
                            fielErros = result.fieldError.mapValues { e ->
                                e.value.firstOrNull().orEmpty()
                            }
                        )
                    }
            }
        }
    }
    private fun validate(s: RegisterUiState): Map<String, String> {
        val e = mutableMapOf<String, String>()
        if (s.name.isBlank()) e["name"] = "Elnombre es requerido que se llene"
        else if (s.name.length > 255) e["name"] = "Maximo 255 caracteres"
        if (!Patterns.EMAIL_ADDRESS.matcher(s.email).matches()) e["email"] = "Correo no valido"
        if (s.password.isBlank()) e["password"] = "La contra es requerida"
        if (s.password != s.passwordConfirmation)
            e["password_confirmation"] = "Las contras no coinciden"
        return e
    }

    companion object{
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                as PokeTrainerApp
                RegisterViewModel(app.container.authRepository)
            }
        }
    }

}


