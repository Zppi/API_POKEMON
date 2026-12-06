package com.example.api

sealed interface UiState<out T>{
    data object Loading: UiState<Nothing>
    data class Succes<T> (val data: T): UiState<T>
    data class Error(val message: String, val code: Int? = null): UiState<Nothing>
}