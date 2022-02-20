package ir.vidzy.domain.base

sealed class Error {

    data class ServerError(val message: String) : Error()

    object Network : Error()

    object NotFound : Error()

    object TokenExpired : Error()

    object NotLoggedIn : Error()

    object AccessDenied : Error()

    object ServiceUnavailable : Error()

    object NoCache : Error()

    object Unknown : Error()

    object TestUser : Error()

    // voucher
    object AlreadyUsed : Error()
}