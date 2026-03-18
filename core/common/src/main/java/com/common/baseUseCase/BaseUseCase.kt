package com.common.baseUseCase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import  com.common.Result

/**
 * Base class for use cases that return a single value
 */
abstract class UseCase<in P, out R>(
    private val dispatcher: CoroutineDispatcher
) {
    /**
     * Execute the use case
     */
    suspend operator fun invoke(parameters: P): Result<R> {
        return try {
            withContext(dispatcher) {
                Result.Success(execute(parameters))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    /**
     * Implementation of the use case logic
     */
    protected abstract suspend fun execute(parameters: P): R
}

/**
 * Base class for use cases that don't require parameters
 */
abstract class NoParamsUseCase<out R>(
    private val dispatcher: CoroutineDispatcher
) {
    /**
     * Execute the use case
     */
    suspend operator fun invoke(): Result<R> {
        return try {
            withContext(dispatcher) {
                Result.Success(execute())
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }


    //  Implementation of the use case logic

    protected abstract suspend fun execute(): R
}
