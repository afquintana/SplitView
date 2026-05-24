package com.afquintana.splitview.domain.model

sealed interface OperationResult<out T, out E> {
    data class Success<T>(val value: T) : OperationResult<T, Nothing>
    data class Failure<E>(val error: E) : OperationResult<Nothing, E>
}
