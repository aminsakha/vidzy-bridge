package ir.kidzyland.domain.base

sealed class Error {

    // server
    object Internet : Error() // retrofit timeout

    data class ServerError(val message: String?) : Error() // 4xx

    data class UpgradeRequiredClient(val message: String?) : Error() //426

    object Unknown : Error() // 5xx

    object TokenExpired : Error() // 401

    object NotFound : Error() // 404

    object NotLoggedIn : Error() // refresh token is empty

    object AccessDenied : Error() // 403

    object EmptyResult : Error() // 200 but without and data

    object CheckedOnce : Error()

    object TestUser : Error()


    // local

    object NoCache : Error()

    // fields validation error

    object Empty : Error()

    object WrongFormat : Error()

    object NotEnough : Error()

    object NumberOnly : Error()

}