package com.example.api.ui.screens.trainers

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.api.PokeTrainerApp
import com.example.api.UiState
import com.example.api.data.ApiResult
import com.example.api.data.local.TokenManager
import com.example.api.data.remote.dto.TrainerDto
import com.example.api.data.repository.TrainerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TrainersViewModel(
    private val repository: TrainerRepository,
    private val tokenManager: TokenManager
): ViewModel(){

    private val _uiState = MutableStateFlow<UiState<List<TrainerDto>>>(UiState.Loading)
    val uiState : StateFlow<UiState<List<TrainerDto>>> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _myId = MutableStateFlow<Int?>(null)
    val myId: StateFlow<Int?> = _myId.asStateFlow()

    init {
        viewModelScope.launch { _myId.value = tokenManager.getTrainerId() }
        load()
    }

    fun load() = fetch(refresh = false)
    fun refresh() = fetch(refresh = true)

    private fun fetch(refresh: Boolean){
        viewModelScope.launch {
            android.util.Log.d("TRAINERS", "fetch inicia")// prueba
            if (refresh) _isRefreshing.value = true else _uiState.value = UiState.Loading

            val todos = mutableListOf<TrainerDto>()
            var page = 1
            var error : ApiResult.Error? = null
            while (page <= 5){
                android.util.Log.d("TRAINERS", "pidiendo pagina $page")
                when(val result = repository.getTrainers(page)){
                    is ApiResult.Success -> {
                        android.util.Log.d("TRAINERS", "ok: ${result.data.data.size} entrenadores")

                        todos += result.data.data
                        if (page >= result.data.meta.las_page) break
                        page++
                    }
                    is ApiResult.Error -> {android.util.Log.d("TRAINERS", "error: ${result.message}")
                        error = result; break}
                }
            }

            android.util.Log.d("TRAINERS", "termina")
            _uiState.value = if (error != null) UiState.Error(error.message, error.code)
            else UiState.Succes(todos)
            _isRefreshing.value = false
        }
    }

    companion object{
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                as PokeTrainerApp
                TrainersViewModel(app.container.trainerRepository, app.container.tokenManager)
            }
        }
    }
}