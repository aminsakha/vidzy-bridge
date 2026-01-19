package ir.vidzy.tv.login

import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.User
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.GetAuthorizedChildrenUseCase
import ir.vidzy.tv.coreUi.component.model.SelectChildModel
import ir.vidzy.tv.coreUi.component.model.toSelectChildModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import javax.inject.Inject

@HiltViewModel
class SelectChildViewModel @Inject constructor(
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val eventManager: EventManager
) : BaseViewModel<SelectChildViewModel.State, SelectChildViewModel.Event>(State()) {

    data class State(
        val parentChildrenState: UiState<List<User>> = UiState.NotLoaded,
        val authorizedChildState: UiState<List<User>> = UiState.NotLoaded,
        val dependentUsers: ImmutableList<SelectChildModel> = persistentListOf(),
        val deviceId: String? = null
    )

    sealed interface Event {
        data class Toast(val message: KidzyToastModel) : Event
        data object NavigateToProfileScreen : Event
    }

    init {
        getParentChildren()
        getFirebaseToken()
    }

    /**
     * Get children of parent in the new login flow
     */

    private fun getFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                task.result?.let {
                    setState { copy(deviceId = it) }
                }
            }
        }
    }

    private fun getParentChildren() {
        loadResult(
            state = currentState.parentChildrenState,
            call = { getAuthorizedChildrenUseCase() },
            result = {
                it.onData { data ->
                    sendGetChildrenEvent()
                    handleAuthorizedChildrenBasedOnDataSize(data)
                }
                it.onError { e ->
                    if (e.error is Error.TestUser) {
                        // show successful login
                        sendEvent(Event.NavigateToProfileScreen)
                    } else {
                        sendEvent(
                            Event.Toast(
                                KidzyToastModel(
                                    text = e.error.message,
                                    state = KidzyToastState.Error
                                )
                            )
                        )
                    }
                }
            }
        )
    }


    fun loginAuthorizedChild(ssoId: Long) {
        loadResult(
            state = currentState.authorizedChildState,
            call = {
                authRepositoryUseCase.loginAuthorizedChild(ssoId, currentState.deviceId)
            },
            result = {
                it.onData {
                    sendEvent(Event.NavigateToProfileScreen)
                }
                it.onError { e ->
                    sendEvent(
                        Event.Toast(
                            KidzyToastModel(
                                text = e.error.message,
                                state = KidzyToastState.Error
                            )
                        )
                    )
                }
            }
        )
    }

    fun handleAuthorizedChildrenBasedOnDataSize(childrenList: List<User>) {
        when {
            //there is no children , login as parent
            childrenList.isEmpty() -> {
                sendEvent(Event.NavigateToProfileScreen)
            }

            // show children list to select one of them
            childrenList.size > 1 -> {
                setState {
                    copy(
                        dependentUsers = childrenList.map { dependentUser ->
                            dependentUser.toSelectChildModel()
                        }.toImmutableList()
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


    private fun sendGetChildrenEvent() {
        eventManager.sendGetChildren()
    }

}