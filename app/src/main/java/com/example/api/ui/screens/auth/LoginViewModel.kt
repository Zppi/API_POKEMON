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

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fielErrors: Map<String, String> = emptyMap(),
    val isLoggedIn: Boolean = false
)

class LoginViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(v: String) = _uiState.update {
        it.copy(email = v, fielErrors = it.fielErrors - "email", errorMessage = null)
    }

    fun onPasswordChange(v: String) = _uiState.update {
        it.copy(password = v, fielErrors = it.fielErrors - "password", errorMessage = null)
    }

    fun login() {
        val s = _uiState.value
        if (s.isLoading) return

        val errors = mutableMapOf<String, String>()
        if (!Patterns.EMAIL_ADDRESS.matcher(s.email).matches())
            errors["email"] = "Correo no valido"
        if (s.password.isBlank()) errors["password"] = "La contra es requerida"
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fielErrors = errors, errorMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    fielErrors = emptyMap()
                )
            }
            when (val result = repo.login(s.email, s.password)) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }

                is ApiResult.Error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = if (result.fieldError.isEmpty()) result.message else null, fielErrors = result.fieldError.mapValues { e ->
                                e.value.firstOrNull().orEmpty()
                            }
                        )
                    }
            }
        }
    }

    companion object{
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                as PokeTrainerApp
                LoginViewModel(app.container.authRepository)
            }
        }
    }
}