package ir.vidzy.core.domain

inline fun <D, E : CoreError, R> Result<D, E>.map(transform: (D) -> R): Result<R, E> =
    when (this) {
        is Result.Failure -> this
        is Result.Success -> Result.Success(transform(data))
    }

inline fun <D, E : CoreError> Result<D, E>.onSuccess(action: (D) -> Unit): Result<D, E> =
    apply {
        if (this is Result.Success) {
            action(data)
        }
    }

inline fun <D, E : CoreError> Result<D, E>.onFailure(action: (E) -> Unit): Result<D, E> =
    apply {
        if (this is Result.Failure) {
            action(error)
        }
    }
