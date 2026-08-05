package ir.vidzy.app.mapper

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.other.EmptyStateType
import ir.vidzy.app.R
import ir.vidzy.core.domain.DataError
import ir.vidzy.domain.base.Error

fun Error.toUiText(): UiText =
    when (this) {
        is Error.ServerError ->
            message?.takeIf { it.isNotBlank() }?.let { UiText.DynamicString(it) }
                ?: UiText.StringResource(R.string.error_server_unknown)

        Error.Internet -> UiText.StringResource(R.string.error_no_network)
        Error.TokenExpired -> UiText.StringResource(R.string.error_token_expired)
        Error.NotLoggedIn -> UiText.StringResource(R.string.error_not_login)
        Error.AccessDenied -> UiText.StringResource(R.string.error_access_denied)
        else -> UiText.StringResource(R.string.error_server_unknown)
    }

fun Error.toEmptyStateType(): EmptyStateType =
    if (this == Error.Internet) EmptyStateType.INTERNET else EmptyStateType.SERVER

fun DataError.Network.toUiText(): UiText =
    when (this) {
        DataError.Network.NO_INTERNET -> UiText.StringResource(R.string.error_no_network)
        DataError.Network.REQUEST_TIMEOUT -> UiText.StringResource(R.string.error_server_timeout)
        DataError.Network.UNAUTHORIZED -> UiText.StringResource(R.string.error_token_expired)
        DataError.Network.FORBIDDEN -> UiText.StringResource(R.string.error_access_denied)
        else -> UiText.StringResource(R.string.error_server_unknown)
    }
