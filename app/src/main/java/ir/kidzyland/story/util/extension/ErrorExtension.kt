package ir.kidzyland.story.util.extension

import ir.kidzyland.story.R
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.domain.base.Error

fun Error.toEvent(): ErrorEvent {
    return when (this) {
        is Error.ServerError -> ErrorEvent(text = this.message)
        is Error.Internet -> ErrorEvent(textRes = R.string.error_no_network)
        is Error.TokenExpired -> ErrorEvent(textRes = R.string.error_token_expired)
        is Error.NotLoggedIn -> ErrorEvent(textRes = R.string.error_not_login)
        is Error.AccessDenied -> ErrorEvent(textRes = R.string.error_access_denied)
        else -> ErrorEvent(textRes = R.string.error_server_unknown)
    }
}


fun Int.toErrorEvent(): ErrorEvent {
    return ErrorEvent(textRes = this)
}