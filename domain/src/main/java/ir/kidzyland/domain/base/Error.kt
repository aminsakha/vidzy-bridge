package ir.kidzyland.domain.base

sealed class Error {

    // server
    object Internet : Error() // no connection

    data class ServerError(val message: String) : Error() // 500

    object TokenExpired : Error() // 401

    object NotFound : Error() // 404

    object NotLoggedIn : Error() // refresh token is empty

    object AccessDenied : Error() // 403

    // local

    object NoCache : Error()

    data class ValidationError(val message: String) : Error() // fields validation error

}