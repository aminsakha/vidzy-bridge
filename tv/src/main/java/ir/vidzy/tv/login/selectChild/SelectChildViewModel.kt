package ir.vidzy.tv.login.selectChild

import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.components.toast.VidzyToastState
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.User
import ir.vidzy.domain.usecase.authentication.LoginAuthorizedChildUseCase
import ir.vidzy.domain.usecase.profile.GetAuthorizedChildrenUseCase
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.ext.onData
import ir.vidzy.tv.common.ext.onError
import ir.vidzy.tv.common.viewModel.BaseViewModel
import ir.vidzy.tv.common.viewModel.UiState
import ir.vidzy.tv.common.viewModel.loadResult
import ir.vidzy.tv.login.selectChild.component.model.SelectChildModel
import ir.vidzy.tv.login.selectChild.component.model.toSelectChildModel
import javax.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

@HiltViewModel
class SelectChildViewModel
@Inject
constructor(
    private val loginAuthorizedChildUseCase: LoginAuthorizedChildUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
) : BaseViewModel<SelectChildViewModel.State, SelectChildViewModel.Event>(State()) {

    data class State(
        val parentChildrenState: UiState<List<User>> = UiState.NotLoaded,
        val authorizedChildState: UiState<List<User>> = UiState.NotLoaded,
        val dependentUsers: ImmutableList<SelectChildModel> = persistentListOf(),
        val deviceId: String? = null,
    ) {
        val loading = authorizedChildState.isLoading || parentChildrenState.isLoading
    }

    sealed interface Event {
        data class Toast(val message: VidzyToastModel) : Event

        data object NavigateToProfileScreen : Event
    }

    init {
        getParentChildren()
        getFirebaseToken()
    }

    /** Get children of parent in the new login flow */
    private fun getFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                task.result?.let { setState { copy(deviceId = it) } }
            }
        }
    }

    private fun getParentChildren() {
        loadResult(
            state = currentState.parentChildrenState,
            call = { getAuthorizedChildrenUseCase() },
            result = {
                it.onData { data -> handleAuthorizedChildrenBasedOnDataSize(data) }
                it.onError { e ->
                    when (e.error) {
                        is Error.EmptyResult -> sendEvent(Event.NavigateToProfileScreen)
                        is Error.TestUser -> sendEvent(Event.NavigateToProfileScreen)
                        else ->
                            sendEvent(
                                Event.Toast(
                                    VidzyToastModel(
                                        text = e.error.message,
                                        state = VidzyToastState.Error,
                                    )
                                )
                            )
                    }
                }
            },
        )
    }

    fun loginAuthorizedChild(ssoId: Long) {
        loadResult(
            state = currentState.authorizedChildState,
            call = { loginAuthorizedChildUseCase(ssoId, currentState.deviceId) },
            result = {
                it.onData { sendEvent(Event.NavigateToProfileScreen) }
                it.onError { e ->
                    sendEvent(
                        Event.Toast(
                            VidzyToastModel(text = e.error.message, state = VidzyToastState.Error)
                        )
                    )
                }
            },
        )
    }

    fun handleAuthorizedChildrenBasedOnDataSize(childrenList: List<User>) {
        when {
            // show children list to select one of them
            childrenList.size > 1 -> {
                setState {
                    copy(
                        dependentUsers =
                            childrenList
                                .map { dependentUser -> dependentUser.toSelectChildModel() }
                                .toImmutableList()
                    )
                }
            }

            // there is only one child, login with that child
            else -> {
                val child = childrenList[0]
                loginAuthorizedChild(child.ssoId)
            }
        }
    }
}
