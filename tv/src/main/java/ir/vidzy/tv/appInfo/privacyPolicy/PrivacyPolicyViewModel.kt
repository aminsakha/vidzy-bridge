package ir.vidzy.tv.appInfo.privacyPolicy

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import javax.inject.Inject

@HiltViewModel
class PrivacyPolicyViewModel @Inject constructor(
    private val baseRepositoryUseCase: BaseRepositoryUseCase,
) : BaseViewModel<PrivacyPolicyViewModel.State, PrivacyPolicyViewModel.Event>(State()) {

    data class State(
        val privacyPolicy: UiState<String> = UiState.NotLoaded,
    )

    sealed interface Event {
        data class Toast(val message: KidzyToastModel) : Event
    }

    fun onLaunch() {
        getPrivacyPolicyText()
    }

    private fun getPrivacyPolicyText() {
        loadResult(
            state = currentState.privacyPolicy,
            call = { baseRepositoryUseCase.getPrivacyText() },
            result = {
                setState { copy(privacyPolicy = it) }
                it.onData { data ->
                    setState { copy(privacyPolicy = UiState.Data(data)) }
                }
                it.onError { e ->
                    sendEvent(Event.Toast(KidzyToastModel(e.error.message)))
                }
            }
        )
    }

}