package ir.vidzy.data.extension

import ir.vidzy.domain.base.Result

fun <T : Any> Result<T>.mapResultOrError(): Result<T> =
    when (val response = this) {
        is Result.Success -> Result.Success(response.data)

        is Result.Error -> Result.Error(response.error)
    }

suspend fun <T : Any, U : Any> Result<T>.mapResultOrError(
    call: suspend (T) -> U
): Result<U> =
    when (val response = this) {
        is Result.Success -> Result.Success(call(response.data))

        is Result.Error -> Result.Error(response.error)
    }

fun <T : Any> Result<List<T>>.mapResultsOrError(): Result<List<T>> =
    when (val response = this) {
        is Result.Success -> Result.Success(response.data)

        is Result.Error -> Result.Error(response.error)
    }

fun <T : Any> Result<T>.mapSuccessResultOrError(): Result<Unit> =
    when (val response = this) {
        is Result.Success -> Result.Success(Unit)

        is Result.Error -> Result.Error(response.error)
    }

suspend fun <T : Any> Result<T>.mapSuccessResultOrError(
    success: suspend (T) -> Unit
): Result<Unit> =
    when (val response = this) {
        is Result.Success -> {
            success(response.data)
            Result.Success(Unit)
        }

        is Result.Error -> Result.Error(response.error)
    }