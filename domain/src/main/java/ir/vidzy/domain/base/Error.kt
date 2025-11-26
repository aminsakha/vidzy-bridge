package ir.vidzy.domain.base

sealed class Error : Throwable() {

    // server
    object Internet : Error() // retrofit timeout

    data class ServerError(override val message: String?) : Error() // 4xx

    object Unknown : Error() // 5xx

    object TokenExpired : Error() // 401

    object NotFound : Error() // 404

    object NotLoggedIn : Error() // refresh token is empty

    object AccessDenied : Error() // 403

    object FinishedMovieFreemium : Error() // 427

    object FinishedEpisodeFreemium : Error() // 428

    object EmptyResult : Error() // 200 but without and data

    // local
    object NoCache : Error()

    object TestUser : Error()

    object CheckedOnce : Error()

    // voucher
    object AlreadyUsed : Error()

    // upgrade need
    object UpgradeNeed : Error()

    // create child error
    object CreateChild : Error()

    // finish foreground service
    object FinishDownload :Error()
}