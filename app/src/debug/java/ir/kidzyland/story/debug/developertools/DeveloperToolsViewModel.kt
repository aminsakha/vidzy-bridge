package ir.kidzyland.story.debug.developertools

import android.os.Build
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.data.util.ApiMonitorInterceptor
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.auth.AddSavedRefreshTokenUseCase
import ir.kidzyland.domain.usecases.auth.GetRefreshTokenUseCase
import ir.kidzyland.domain.usecases.auth.GetSavedRefreshTokensUseCase
import ir.kidzyland.domain.usecases.auth.GetTokenUseCase
import ir.kidzyland.domain.usecases.auth.LoginUserUseCase
import ir.kidzyland.domain.usecases.auth.RemoveSavedRefreshTokenUseCase
import ir.kidzyland.domain.usecases.auth.SetAccessTokenUseCase
import ir.kidzyland.domain.usecases.auth.SetRefreshTokenUseCase
import ir.kidzyland.domain.usecases.environment.GetEnvironmentApiBaseUrlUseCase
import ir.kidzyland.domain.usecases.environment.IsProductionEnvironmentUseCase
import ir.kidzyland.domain.usecases.environment.SetEnvironmentUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.debug.developertools.DeveloperToolsContract.Action
import ir.kidzyland.story.debug.developertools.DeveloperToolsContract.Effect
import ir.kidzyland.story.debug.developertools.DeveloperToolsContract.SearchType
import ir.kidzyland.story.debug.developertools.model.toPresentation
import ir.kidzyland.story.util.compose.toUiText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeveloperToolsViewModel @Inject constructor(
    private val monitor: ApiMonitorInterceptor,
    getToken: GetTokenUseCase,
    getRefreshToken: GetRefreshTokenUseCase,
    isProduction: IsProductionEnvironmentUseCase,
    private val getProfile: GetUserProfileUseCase,
    private val loginUser: LoginUserUseCase,
    private val setAccessToken: SetAccessTokenUseCase,
    private val setRefreshToken: SetRefreshTokenUseCase,
    private val setEnvironment: SetEnvironmentUseCase,
    private val getBaseUrl: GetEnvironmentApiBaseUrlUseCase,
    private val getSavedTokens: GetSavedRefreshTokensUseCase,
    private val addSavedToken: AddSavedRefreshTokenUseCase,
    private val removeSavedToken: RemoveSavedRefreshTokenUseCase,
) : MviViewModel<DeveloperToolsContract.State, Action, Effect>(
    DeveloperToolsContract.State(
        isProduction = isProduction(),
        accessToken = getToken().orEmpty(),
        refreshToken = getRefreshToken().orEmpty(),
    ),
) {
    private var currentUserName: String? = null
    private var selectedLogId: String? = null

    init {
        loadSavedTokens()
        updateLogs()
        viewModelScope.launch { monitor.requestsFlow.collect { updateLogs() } }
        viewModelScope.launch {
            getProfile().collect { user ->
                currentUserName = user?.name
                val info = buildString {
                    append("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                    append("\nOS Version: ${Build.VERSION.SDK_INT}")
                    append("\nApp Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                    append("\nEnvironment: ${if (uiState.value.isProduction) "PRODUCTION" else "SANDBOX"}")
                    append("\nBase URL: ${getBaseUrl()}")
                    user?.let {
                        append("\nName: ${it.name.orEmpty()}\nSSO ID: ${it.ssoId}")
                        it.phoneNumber?.let { phone -> append("\nPhone: $phone") }
                    }
                }
                updateUiState { copy(info = info) }
            }
        }
    }

    override fun onAction(action: Action) {
        when (action) {
            Action.BackClicked -> emitSideEffect(Effect.Back)
            Action.LogsClicked -> emitSideEffect(Effect.OpenLogs)
            is Action.ChangeEnvironment -> changeEnvironment(action.isProduction)
            is Action.AccessTokenChanged -> updateUiState { copy(accessToken = action.token) }
            is Action.RefreshTokenChanged -> if (!uiState.value.isApplying) {
                updateUiState { copy(refreshToken = action.token) }
            }
            Action.ApplyClicked -> applyRefreshToken()
            is Action.CopyClicked -> emitSideEffect(Effect.Copy(action.text))
            Action.PasteClicked -> emitSideEffect(Effect.Paste)
            Action.SaveClicked -> uiState.value.refreshToken.takeIf(String::isNotBlank)?.let {
                addSavedToken(it, currentUserName)
                loadSavedTokens()
                message(R.string.dev_done)
            }
            is Action.RemoveClicked -> {
                removeSavedToken(action.token)
                loadSavedTokens()
                message(R.string.dev_done)
            }
            is Action.ImportConfirmed -> {
                action.text.split(",").map(String::trim).filter(String::isNotBlank)
                    .reversed().forEach { addSavedToken(it, "Imported") }
                loadSavedTokens()
                message(R.string.dev_done)
            }
            Action.ClearClicked -> {
                monitor.clear()
                updateLogs()
            }
            is Action.QueryChanged -> {
                updateUiState { copy(query = action.query) }
                updateLogs()
            }
            is Action.SearchTypeSelected -> {
                updateUiState { copy(searchType = action.type) }
                updateLogs()
            }
            is Action.LogClicked -> emitSideEffect(Effect.OpenLog(action.id))
            is Action.DetailsOpened -> {
                if (selectedLogId != action.id) updateUiState { copy(highlight = "") }
                selectedLogId = action.id
                updateLogs()
            }
            is Action.HighlightChanged -> updateUiState { copy(highlight = action.text) }
            Action.ExportClicked -> {
                val tokens = uiState.value.savedTokens
                if (tokens.isEmpty()) message(R.string.dev_no_tokens)
                else emitSideEffect(Effect.Copy(tokens.joinToString(",") { it.token }))
            }
        }
    }

    private fun updateLogs() {
        val state = uiState.value
        val logs = monitor.requests.map { it.toPresentation() }
        val filtered = logs.filter { log ->
            val value = when (state.searchType) {
                SearchType.Url -> log.url
                SearchType.Method -> log.method
                SearchType.StatusCode -> log.statusCode?.toString().orEmpty()
                SearchType.RequestBody -> log.requestBody
                SearchType.ResponseBody -> log.responseBody
                SearchType.RequestHeader -> log.requestHeaders
                SearchType.ResponseHeader -> log.responseHeaders
            }
            value.contains(state.query, ignoreCase = true)
        }
        updateUiState { copy(logs = filtered, selectedLog = logs.find { it.id == selectedLogId }) }
    }

    private fun loadSavedTokens() {
        updateUiState {
            copy(savedTokens = getSavedTokens().map {
                DeveloperToolsContract.SavedTokenUiModel(it.name, it.token)
            })
        }
    }

    private fun changeEnvironment(production: Boolean) {
        val state = uiState.value
        if (state.isChangingEnvironment || state.isApplying || production == state.isProduction) return
        updateUiState { copy(isChangingEnvironment = true) }
        viewModelScope.launch {
            try {
                setEnvironment(production)
                updateUiState { copy(isProduction = production, accessToken = "", refreshToken = "") }
                delay(500)
                emitSideEffect(Effect.Restart)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                message(R.string.dev_login_failed, isError = true)
                updateUiState { copy(isChangingEnvironment = false) }
            }
        }
    }

    private fun applyRefreshToken() {
        val state = uiState.value
        if (state.isApplying || state.isChangingEnvironment) return
        val token = state.refreshToken
        if (token.isBlank()) {
            // Match the original utility: clearing the editor does not log the user out.
            updateUiState { copy(accessToken = "", refreshToken = "") }
            return
        }
        setRefreshToken(token)
        updateUiState { copy(isApplying = true) }
        viewModelScope.launch {
            try {
                when (val result = loginUser(token)) {
                    is Result.Success -> {
                        if (result.data.isNotBlank()) {
                            setAccessToken(result.data)
                            updateUiState { copy(accessToken = result.data) }
                            message(R.string.dev_done)
                            delay(3000)
                            emitSideEffect(Effect.Restart)
                        } else {
                            updateUiState { copy(accessToken = "") }
                        }
                    }
                    is Result.Error -> {
                        updateUiState { copy(accessToken = "") }
                        emitSideEffect(Effect.Message(result.error.toUiText(), isError = true))
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                updateUiState { copy(accessToken = "") }
                message(R.string.dev_login_failed, isError = true)
            } finally {
                updateUiState { copy(isApplying = false) }
            }
        }
    }

    private fun message(resource: Int, isError: Boolean = false) {
        emitSideEffect(Effect.Message(UiText.StringResource(resource), isError))
    }
}
