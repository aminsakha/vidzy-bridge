package ir.vidzy.app.util.extension

import android.os.Message
import ir.vidzy.app.R
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.app.util.messageHandler.PopupEvent
import ir.vidzy.domain.base.Error

fun Error.toEvent(): ErrorEvent {
    return when (this) {
        is Error.ServerError -> {
            message?.let { ErrorEvent(text = it) }
                ?: kotlin.run { ErrorEvent(textRes = R.string.error_server_unknown) }
        }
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

fun Int.toMessageEvent(): MessageEvent {
    return MessageEvent(textRes = this)
}