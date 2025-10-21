package ir.kidzyland.data.models.response.adapter


sealed class NetworkResponse<out T : Any, out U : Any> {
    /**
     * Success response with body
     */
    data class Success<T : Any>(val body: T) : NetworkResponse<T, Nothing>()

    /**
     * Failure response with body, non 2xx response
     */
    data class ApiError<U : Any>(val body: U, val code: Int) : NetworkResponse<Nothing, U>()

    /**
     * Success response without body, 2xx response
     */
    object SuccessWithOutBody : NetworkResponse<Nothing, Nothing>()

    /**
     * Failure response with body, non 2xx response
     */
    data class AuthenticationError<U : Any>(val body: U?, val code: Int) : NetworkResponse<Nothing, U>()

    /**
     * Network error, such no internet connection
     */
    data class NetworkError(val error: Throwable?) : NetworkResponse<Nothing, Nothing>()

    /**
     * For example, json parsing error
     */
    data class UnknownError(val error: Throwable?) : NetworkResponse<Nothing, Nothing>()
}

data class Response<T : Any>(
    val result: MutableList<T>?,
    val singleResult: T?,
    val message: String?
)


typealias GenericResponse<S> = NetworkResponse<Response<S>, ResponseError>