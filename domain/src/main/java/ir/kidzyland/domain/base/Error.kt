package ir.kidzyland.domain.base

sealed class Error {

    data class ServerError(val message: String) : Error()

    object Network : Error()

    object NotFound : Error()

    object TokenExpired : Error()

    object NotLoggedIn : Error()

    object AccessDenied : Error()

    object ServiceUnavailable : Error()

    object ChatDisconnected : Error()

    object NoCache : Error()

    object CheckedOnce : Error()

    object Unknown : Error()

    object TestUser : Error()

    data class ValidationError(val message: String) : Error() // fields validation error

}