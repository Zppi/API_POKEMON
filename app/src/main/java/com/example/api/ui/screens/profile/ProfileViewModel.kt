package com.example.api.ui.screens.profile

import android.R.attr.name
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.api.PokeTrainerApp
import com.example.api.data.ApiResult
import com.example.api.data.local.TokenManager
import com.example.api.data.remote.dto.TrainerDto
import com.example.api.data.remote.dto.UpdateTrainerRequest
import com.example.api.data.repository.AuthRepository
import com.example.api.data.repository.TrainerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.Call

data class ProfileUiState(
    val trainer: TrainerDto? = null,
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val isSaving: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
    val message: String? = null,
    val sessionClosed: Boolean = false,
    val toast: String? = null
) {
    val nameChanged get() = trainer != null && name.trim() != trainer.name
    val emailChanged get() = trainer != null && email.trim() != trainer.email
    val regionChanged get() = trainer != null && region != trainer.region
    val hasChanges get() = nameChanged || emailChanged || regionChanged
}

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val trainerRepository: TrainerRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var myId: Int? = null

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            val id = tokenManager.getTrainerId()
            if (id == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = "Vuelve a iniciar sesion para ver tu perfil"
                    )
                }
                return@launch
            }
            myId = id
            when (val result = trainerRepository.getTrainer(id)) {
                is ApiResult.Success -> {
                    val t = result.data
                    _uiState.update {
                        it.copy(
                            trainer = t,
                            name = t.name,
                            email = t.email,
                            region = t.region,
                            isLoading = false
                        )
                    }
                }

                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, loadError = result.message) }
            }
        }
    }

    fun onNameChange(v: String) =
        _uiState.update { it.copy(name = v, fieldErrors = it.fieldErrors - "name") }

    fun onEmailChange(v: String) =
        _uiState.update { it.copy(email = v, fieldErrors = it.fieldErrors - "email") }

    fun onRegionChange(v: String) = _uiState.update { it.copy(region = v) }
    fun messageShown() = _uiState.update { it.copy(message = null) }

    fun save() {
        val s = _uiState.value
        val id = myId ?: return
        if (s.isSaving || !s.hasChanges) return

        val errors = buildMap {
            if (s.name.isBlank()) put("name", "El nombre es obligatorio")
            else if (s.name.length > 255) put("name", "Maximo 255 caracteres")
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(s.email.trim()).matches())
                put("email", "Correo no valido")
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = null) }
            return
        }

        val body = UpdateTrainerRequest(
            name = if (s.nameChanged) s.name.trim() else null,
            email = if (s.emailChanged) s.email.trim() else null,
            region = if (s.regionChanged) s.region else null
        )
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    errorMessage = null,
                    fieldErrors = emptyMap()
                )
            }
            when (val result = trainerRepository.update(id, body)) {
                is ApiResult.Success -> {
                    val t = result.data
                    _uiState.update {
                        it.copy(
                            trainer = t.copy(
                                pokemon = it.trainer?.pokemon,
                                pokemon_count = it.trainer?.pokemon_count
                            ),
                            name = t.name,
                            email = t.email,
                            region = t.region,
                            isSaving = false,
                            message = "Perfil actualizado"
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isSaving =  false, errorMessage = result.message, fieldErrors = result.fieldError.mapValues { e -> e.value.first() }
                    )
                }
            }
        }
    }

    fun logout(){
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(sessionClosed = true) }
        }
    }

    fun deleteAccount(){
        val id = myId ?: return
        viewModelScope.launch {
            when(val result = trainerRepository.delete(id)){
                is ApiResult.Success ->{
                    tokenManager.clear()
                    _uiState.update {
                        it.copy(sessionClosed = true, toast = "Tu cuenta y tus pokemones fueron eliminados")
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(message = result.message) }
            }
        }
    }

    companion object{
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as PokeTrainerApp
                ProfileViewModel(
                    app.container.authRepository,
                    app.container.trainerRepository,
                    app.container.tokenManager
                )
            }
        }
    }


}