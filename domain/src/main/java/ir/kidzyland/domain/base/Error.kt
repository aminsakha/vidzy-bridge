package ir.kidzyland.domain.base

sealed class Error {

    //FIXME : define validation error and only show error message for 4xx response codes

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