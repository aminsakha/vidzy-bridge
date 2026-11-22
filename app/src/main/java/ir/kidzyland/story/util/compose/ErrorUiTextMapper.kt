package ir.kidzyland.story.util.compose

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.base.Error
import ir.kidzyland.story.R

fun Error.toUiText(): UiText =
    when (this) {
        is Error.ServerError ->
            errorMessage?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                ?: UiText.StringResource(R.string.error_server_unknown)

        Error.Internet -> UiText.StringResource(R.string.error_no_network)
        Error.TokenExpired -> UiText.StringResource(R.string.error_token_expired)
        Error.NotLoggedIn -> UiText.StringResource(R.string.error_not_login)
        Error.AccessDenied -> UiText.StringResource(R.string.error_access_denied)
        else -> UiText.StringResource(R.string.error_server_unknown)
    }
