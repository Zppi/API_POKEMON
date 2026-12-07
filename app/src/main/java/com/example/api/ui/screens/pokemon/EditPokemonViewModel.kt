package com.example.api.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.api.PokeTrainerApp
import com.example.api.data.ApiResult
import com.example.api.data.remote.dto.PokemonDto
import com.example.api.data.remote.dto.UpdatePokemonRequest
import com.example.api.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditPokemonUiState(
    val original: PokemonDto? = null,
    val nombre: String ="",
    val tipo: String ="",
    val nivel : Int = 1,
    val isLoading: Boolean = true,
    val loadError : String? = null,
    val isSaving : Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val done: Boolean = false,
    val toast : String? = null
){
    val nombreChanged get() = original != null && nombre.trim() != original.nombre
    val tipoChanged get() = original != null && tipo.lowercase() != original.tipo
    val nivelChanged get() = original != null && nivel != original.nivel
    val changesCount get() = listOf(nombreChanged, tipoChanged, nivelChanged).count {it}
    val hasChanges get() = changesCount>0
}

class EditPokemonViewModel(
    private val id: Int,
    private val repository: PokemonRepository
): ViewModel(){
    private val _uiState = MutableStateFlow(EditPokemonUiState())
    val uiState : StateFlow<EditPokemonUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load(){
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            when(val result = repository.getPokemon(id)){
                is ApiResult.Success -> {
                    val p = result.data
                    _uiState.update {
                        it.copy(original = p, nombre = p.nombre, tipo = p.tipo, nivel = p.nivel, isLoading = false)
                    }
                }
                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, loadError = result.message) }
            }
        }
    }

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, fieldErrors = it.fieldErrors - " nombre") }
    fun onTipoChange(v: String) = _uiState.update { it.copy(tipo = v, fieldErrors = it.fieldErrors - "tipo") }
    fun onNivelChange(v: Int) = _uiState.update { it.copy(nivel = v.coerceIn(1,100), fieldErrors = it.fieldErrors - "nivel") }
    fun addNivel(delta: Int) = onNivelChange(_uiState.value.nivel + delta)

    fun save(){
        val s = _uiState.value
        if (s.isSaving || !s.hasChanges) return

        val errors = buildMap {
            if (s.nombre.isBlank()) put("nombre", "el nombre es obligatorio")
            else if (s.nombre.length > 255) put("nombre", "Máximo 255 caracteres")
            if (s.tipo.isBlank()) put("tipo", "El tipo es obligatorio")
            if (s.nivel !in 1..100) put("nivel", "El nivel debe estar entre 1 y 100")
        }
        if (errors.isNotEmpty()){
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = null) }
            return
        }
        val body = UpdatePokemonRequest(
            nombre = if(s.nombreChanged) s.nombre else null,
            tipo = if (s.tipoChanged) s.tipo.lowercase() else null,
            nivel = if (s.nivelChanged) s.nivel else null
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, fieldErrors = emptyMap()) }
            when(val result = repository.update(id, body)){
                is ApiResult.Success -> _uiState.update { it.copy(isSaving = false, done = true) }
                is ApiResult.Error ->
                    if (result.code == 403){
                        _uiState.update {
                            it.copy(
                                isSaving = false, done = true ,
                                toast = "No se puedes editar un pokemon de otro entrenador "
                            )
                        }
                    }else{
                        _uiState.update {
                            it.copy(isSaving = false, errorMessage = result.message, fieldErrors = result.fieldError.mapValues { e-> e.value.first() })
                        }
                    }
            }
        }

    }

    companion object{
        fun factory(id: Int) = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as PokeTrainerApp
                EditPokemonViewModel(id, app.container.pokemonRepository)
            }
        }
    }
}
