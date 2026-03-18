package com.common

// Base UI State For Screens
sealed class UiState<out T> {
    data object Idle : UiState<Nothing>()
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String, val throwable: Throwable? = null) : UiState<Nothing>()
}

// Extension to check if state is Loading
fun <T> UiState<T>.isLoading(): Boolean = this is UiState.Loading

// Extension to check if state is Success
fun <T> UiState<T>.isSuccess(): Boolean = this is UiState.Success<T>

// Extension to check if state is Error
fun <T> UiState<T>.isError(): Boolean = this is UiState.Error

// Extension to get data or null
fun <T> UiState<T>.dataOrNull(): T? = when (this)  {
    is UiState.Success -> data
    else -> null
}