package ir.vidzy.core.domain

sealed interface Result<out D, out E : CoreError> {
    data class Success<out D>(val data: D) : Result<D, Nothing>

    data class Failure<out E : CoreError>(val error: E) : Result<Nothing, E>
}
