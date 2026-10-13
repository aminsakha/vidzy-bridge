package ir.kidzyland.story.debug.developertools

import androidx.annotation.StringRes
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.R
import ir.kidzyland.story.debug.developertools.model.ApiLogUiModel

object DeveloperToolsContract {
    data class State(
        val isProduction: Boolean = true,
        val accessToken: String = "",
        val refreshToken: String = "",
        val info: String = "",
        val savedTokens: List<SavedTokenUiModel> = emptyList(),
        val isApplying: Boolean = false,
        val isChangingEnvironment: Boolean = false,
        val query: String = "",
        val searchType: SearchType = SearchType.Url,
        val logs: List<ApiLogUiModel> = emptyList(),
        val selectedLog: ApiLogUiModel? = null,
        val highlight: String = "",
    )

    data class SavedTokenUiModel(val name: String?, val token: String)

    enum class SearchType(@param:StringRes val label: Int) {
        Url(R.string.dev_url),
        Method(R.string.dev_method),
        StatusCode(R.string.dev_status),
        RequestBody(R.string.dev_request_body),
        ResponseBody(R.string.dev_response_body),
        RequestHeader(R.string.dev_request_headers),
        ResponseHeader(R.string.dev_response_headers),
    }

    sealed interface Action {
        data object BackClicked : Action
        data object LogsClicked : Action
        data class ChangeEnvironment(val isProduction: Boolean) : Action
        data class AccessTokenChanged(val token: String) : Action
        data class RefreshTokenChanged(val token: String) : Action
        data object ApplyClicked : Action
        data class CopyClicked(val text: String) : Action
        data object PasteClicked : Action
        data object SaveClicked : Action
        data class RemoveClicked(val token: String) : Action
        data class ImportConfirmed(val text: String) : Action
        data object ExportClicked : Action
        data object ClearClicked : Action
        data class QueryChanged(val query: String) : Action
        data class SearchTypeSelected(val type: SearchType) : Action
        data class LogClicked(val id: String) : Action
        data class DetailsOpened(val id: String) : Action
        data class HighlightChanged(val text: String) : Action
    }

    sealed interface Effect {
        data object Back : Effect
        data object OpenLogs : Effect
        data class OpenLog(val id: String) : Effect
        data object Restart : Effect
        data object Paste : Effect
        data class Copy(val text: String) : Effect
        data class Message(val text: UiText, val isError: Boolean = false) : Effect
    }
}
