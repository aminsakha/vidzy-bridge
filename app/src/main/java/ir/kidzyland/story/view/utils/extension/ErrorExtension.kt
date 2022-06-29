package ir.kidzyland.story.view.utils.extension

import ir.kidzyland.domain.base.Error
import ir.kidzyland.story.R
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.util.messageHandler.MessageEvent

fun Error.toEvent(): ErrorEvent {
    return when (this) {
        is Error.ServerError -> {
            message?.let { ErrorEvent(text = it) }
                ?: kotlin.run { ErrorEvent(textRes = R.string.error_server_unknown) }
        }
        is Error.UpgradeRequiredClient -> {
            message?.let { ErrorEvent(text = it) }
                ?: kotlin.run { ErrorEvent(textRes = R.string.error_server_upgrade_required_client) }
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