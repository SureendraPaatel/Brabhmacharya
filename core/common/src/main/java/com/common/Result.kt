package com.common

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.security.cert.Extension


// A Generic wrapper for handling different states of data

sealed class Result<out T> {
    // Success state with data
    data class Success<T>(val data: T) : Result<T>()

    //Error state with exception and optional message
    data class Error(
        val exception: Throwable,
        val message: String? = exception.message
    ) : Result<Nothing>()

    //Loading State
    data object Loading: Result<Nothing>()
}

// Extension function to check if result is success
fun <T> Result<T>.isSuccess(): Boolean = this is Result.Success

// Extension function to check if Result is Error
fun <T> Result<T>.isError(): Boolean = this is Result.Error

// Extension function to check if Result is Loading
fun <T> Result<T>.isLoading(): Boolean = this is Result.Loading

// Extension function to get data or null
fun <T> Result<T>.errorOrNull(): Throwable? = when (this) {
    is Result.Error -> exception
    else -> null
}

/**
 * Convert Flow to Result Flow
 */
fun <T> Flow<T>.asResult(): Flow<Result<T>> {
    return this
        .map<T, Result<T>> { Result.Success(it) }
        .onStart { emit(Result.Loading) }
        .catch { emit(Result.Error(it)) }
}