package com.example.api.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.api.PokeTrainerApp
import com.example.api.data.ApiResult
import com.example.api.data.remote.dto.StorePokemonRequest
import com.example.api.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonFormUiState(
    val nombre: String = "",
    val tipo: String = "",
    val nivel: Int = 1,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val savedPokemonId: Int? = null
)

class PokemonFormViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PokemonFormUiState())
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    fun onNombreChange(v: String) = _uiState.update {
        it.copy(nombre = v, fieldErrors = it.fieldErrors - "nombre")
    }

    fun onTipoChange(v: String) = _uiState.update {
        it.copy(tipo = v, fieldErrors = it.fieldErrors - "tipo")
    }

    fun onNivelChange(v: Int) = _uiState.update {
        it.copy(nivel = v, fieldErrors = it.fieldErrors - "nivel")
    }

    fun save() {
        val s = _uiState.value
        if (s.isLoading) return

        val errors = buildMap {
            if (s.nombre.isBlank()) put("nombre", "El nombre es obligatorio")
            else if (s.nombre.length > 255) put("nombre", "Maximo 255 caracteres")
            if (s.tipo.isBlank()) put("tipo", "el tipo es obligatorio")
            if (s.nivel !in 1..100) put("nivel", "el nivel debe estar entre el 1 al 100")
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    fieldErrors = emptyMap()
                )
            }
            val body = StorePokemonRequest(s.nombre, s.tipo.lowercase(), s.nivel)
            when (val result = repository.create(body)) {
                is ApiResult.Success ->
                    _uiState.update { it.copy(isLoading = false, savedPokemonId = result.data.id) }

                is ApiResult.Error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            fieldErrors = result.fieldError.mapValues { e -> e.value.first() })
                    }
            }
        }
    }
    companion object{
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as PokeTrainerApp
                PokemonFormViewModel(app.container.pokemonRepository)
            }
        }
    }
}