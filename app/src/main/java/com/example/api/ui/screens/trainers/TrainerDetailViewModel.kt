package com.example.api.ui.screens.trainers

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

class TrainerDetailViewModel(
    private val id: Int,
    private val repository: TrainerRepository,
    private val tokenManager: TokenManager
): ViewModel(){
    private val _uiState = MutableStateFlow<UiState<TrainerDto>>(UiState.Loading)
    val uiState : StateFlow<UiState<TrainerDto>> = _uiState.asStateFlow()

    private val _isMe = MutableStateFlow(false)
    val isMe: StateFlow<Boolean> = _isMe.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _isMe.value = tokenManager.getTrainerId() == id
            when (val result = repository.getTrainer(id)) {
                is ApiResult.Success -> _uiState.value = UiState.Succes(result.data)
                is ApiResult.Error -> _uiState.value = UiState.Error(result.message, result.code)
            }
        }
    }

    companion object{
        fun factory(id: Int) = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as PokeTrainerApp
                TrainerDetailViewModel(id, app.container.trainerRepository, app.container.tokenManager)
            }
        }
    }
}
