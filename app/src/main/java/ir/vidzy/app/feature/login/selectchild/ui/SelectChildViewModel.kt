package ir.vidzy.app.feature.login.selectchild.ui

import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.feature.login.selectchild.ui.SelectChildContract.AuthorizedChildUiModel
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserType
import ir.vidzy.domain.usecase.authentication.LoginAuthorizedChildUseCase
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class SelectChildViewModel
@Inject
constructor(
    private val loginAuthorizedChildUseCase: LoginAuthorizedChildUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) :
    MviViewModel<SelectChildContract.State, SelectChildContract.Action, SelectChildContract.Effect>(
        initialUiState = SelectChildContract.State()
    ) {

    private var deviceId: String? = null

    init {
        loadFirebaseToken()
    }

    override fun onAction(action: SelectChildContract.Action) {
        when (action) {
            is SelectChildContract.Action.Initialize ->
                showAuthorizedChildren(action.authorizedChildren)

            is SelectChildContract.Action.ChildClicked -> selectChild(action.authorizedChildUiModel)

            SelectChildContract.Action.SubmitClicked -> submitSelectedChild()

            SelectChildContract.Action.BackClicked ->
                emitSideEffect(SelectChildContract.Effect.NavigateBack)
        }
    }

    private fun loadFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                deviceId = task.result
            }
        }
    }

    private fun showAuthorizedChildren(children: List<User>) {
        if (uiState.value.isLoading) return

        updateUiState {
            copy(authorizedChildUiModels = children.toChildUiModels(), selectedChildSsoId = null)
        }
    }

    private fun selectChild(authorizedChildUiModel: AuthorizedChildUiModel) {
        if (uiState.value.isLoading) return

        sendEventUseCase(AppAnalyticsEvents.SelectChild(AppAnalyticsEvents.SourceScreens.LOGIN))
        updateUiState { copy(selectedChildSsoId = authorizedChildUiModel.ssoId) }
    }

    private fun submitSelectedChild() {
        val currentState = uiState.value
        if (currentState.isLoading) return

        val selectedChild =
            currentState.authorizedChildUiModels.firstOrNull {
                it.ssoId == currentState.selectedChildSsoId
            } ?: return

        loginWithChild(selectedChild)
    }

    private fun loginWithChild(authorizedChildUiModel: AuthorizedChildUiModel) {
        updateUiState { copy(isLoading = true) }

        viewModelScope.launch {
            when (
                val result = loginAuthorizedChildUseCase(authorizedChildUiModel.ssoId, deviceId)
            ) {
                is Result.Success -> {
                    sendLoginResultEvent(userType = UserType.CHILD, isSuccess = true)
                    finishLoginSuccessfully()
                }

                is Result.Error -> {
                    sendLoginResultEvent(
                        userType = UserType.CHILD,
                        isSuccess = false,
                        errorMessage = result.error.message ?: "",
                    )
                    showError(result.error)
                }
            }
        }
    }

    private fun List<User>.toChildUiModels(): List<AuthorizedChildUiModel> = map { child ->
        AuthorizedChildUiModel(
            ssoId = child.ssoId,
            name = child.name?.takeIf { it.isNotBlank() } ?: child.username,
            avatar = child.avatar,
        )
    }

    private fun showError(error: Error) {
        updateUiState { copy(isLoading = false, selectedChildSsoId = null) }
        emitSideEffect(SelectChildContract.Effect.ShowMessage(error.toUiText()))
    }

    private fun finishLoginSuccessfully() {
        updateUiState { copy(isLoading = false) }
        emitSideEffect(SelectChildContract.Effect.FinishLogin)
    }

    private fun sendLoginResultEvent(
        userType: UserType,
        isSuccess: Boolean,
        errorMessage: String = "",
    ) {
        sendEventUseCase(
            AppAnalyticsEvents.LoginResult(
                userType = userType.name.lowercase(),
                isSuccess = isSuccess,
                errorMessage = errorMessage,
            )
        )
    }
}
