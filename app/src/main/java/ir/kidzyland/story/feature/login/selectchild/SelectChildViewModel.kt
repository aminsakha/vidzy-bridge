package ir.kidzyland.story.feature.login.selectchild

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.models.profile.UserType
import ir.kidzyland.domain.usecases.auth.LoginAuthorizedChildUseCase
import ir.kidzyland.story.feature.login.device.LoginDeviceTokenProvider
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SelectChildViewModel
@Inject
constructor(
    private val loginAuthorizedChildUseCase: LoginAuthorizedChildUseCase,
    private val loginDeviceTokenProvider: LoginDeviceTokenProvider,
    private val sendEventUseCase: ISendEventUseCase,
) :
    MviViewModel<
        SelectChildContract.State,
        SelectChildContract.Action,
        SelectChildContract.Effect,
    >(initialUiState = SelectChildContract.State()) {
    private var deviceId: String? = null
    private var hasRequestedDeviceId = false

    override fun onAction(action: SelectChildContract.Action) {
        when (action) {
            is SelectChildContract.Action.Initialize -> initialize(action.authorizedChildren)
            is SelectChildContract.Action.ChildClicked -> selectChild(action.ssoId)
            SelectChildContract.Action.SubmitClicked -> submitSelectedChild()
            SelectChildContract.Action.BackClicked ->
                emitSideEffect(SelectChildContract.Effect.NavigateToPhoneNumber)
        }
    }

    private fun initialize(children: List<User>) {
        if (uiState.value.isLoading) return
        loadDeviceId()
        updateUiState {
            copy(
                authorizedChildren = children.map { child -> child.toUiModel() },
                selectedChildSsoId = selectedChildSsoId?.takeIf { selectedId ->
                    children.any { it.ssoId == selectedId }
                },
                errorMessage = null,
            )
        }
    }

    private fun loadDeviceId() {
        if (hasRequestedDeviceId) return
        hasRequestedDeviceId = true
        viewModelScope.launch { deviceId = loginDeviceTokenProvider.getToken() }
    }

    private fun selectChild(ssoId: Long) {
        val currentState = uiState.value
        if (currentState.isLoading || currentState.selectedChildSsoId == ssoId) return
        if (currentState.authorizedChildren.none { it.ssoId == ssoId }) return

        sendEventUseCase(AppAnalyticsEvents.SelectChild(AppAnalyticsEvents.SourceScreens.LOGIN))
        updateUiState { copy(selectedChildSsoId = ssoId, errorMessage = null) }
    }

    private fun submitSelectedChild() {
        val currentState = uiState.value
        if (currentState.isLoading) return
        val selectedChild =
            currentState.authorizedChildren.firstOrNull {
                it.ssoId == currentState.selectedChildSsoId
            } ?: return

        updateUiState { copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (
                val result =
                    loginAuthorizedChildUseCase(selectedChild.ssoId, deviceId.orEmpty())
            ) {
                is Result.Success -> {
                    sendLoginResultEvent(isSuccess = true)
                    updateUiState { copy(isLoading = false) }
                    emitSideEffect(SelectChildContract.Effect.FinishLogin(selectedChild.name))
                }
                is Result.Error -> {
                    sendLoginResultEvent(
                        isSuccess = false,
                        errorMessage = result.error.analyticsName(),
                    )
                    val message = result.error.toUiText()
                    updateUiState { copy(isLoading = false, errorMessage = message) }
                    emitSideEffect(SelectChildContract.Effect.ShowMessage(message))
                }
            }
        }
    }

    private fun sendLoginResultEvent(isSuccess: Boolean, errorMessage: String = "") {
        sendEventUseCase(
            AppAnalyticsEvents.LoginResult(
                userType = UserType.CHILD.name.lowercase(),
                isSuccess = isSuccess,
                errorMessage = errorMessage,
            )
        )
    }

    private fun User.toUiModel(): SelectChildContract.AuthorizedChildUiModel =
        SelectChildContract.AuthorizedChildUiModel(
            ssoId = ssoId,
            name = name?.takeIf(String::isNotBlank) ?: username,
            avatar = avatar,
        )

    private fun Error.analyticsName(): String =
        (this as? Error.ServerError)?.errorMessage.orEmpty().ifBlank {
            javaClass.simpleName
        }
}
