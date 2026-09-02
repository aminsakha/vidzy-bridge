package ir.vidzy.tv.appInfo.privacyPolicy

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.usecase.general.GetPrivacyUseCase
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.ext.onData
import ir.vidzy.tv.common.ext.onError
import ir.vidzy.tv.common.viewModel.BaseViewModel
import ir.vidzy.tv.common.viewModel.UiState
import ir.vidzy.tv.common.viewModel.loadResult
import javax.inject.Inject

@HiltViewModel
class PrivacyPolicyViewModel @Inject constructor(private val getPrivacyUseCase: GetPrivacyUseCase) :
    BaseViewModel<PrivacyPolicyViewModel.State, PrivacyPolicyViewModel.Event>(State()) {

    data class State(val privacyPolicy: UiState<String> = UiState.NotLoaded)

    sealed interface Event {
        data class Toast(val message: VidzyToastModel) : Event
    }

    fun onLaunch() {
        getPrivacyPolicyText()
    }

    private fun getPrivacyPolicyText() {
        loadResult(
            state = currentState.privacyPolicy,
            call = { getPrivacyUseCase() },
            result = {
                setState { copy(privacyPolicy = it) }
                it.onData { data -> setState { copy(privacyPolicy = UiState.Data(data)) } }
                it.onError { e -> sendEvent(Event.Toast(VidzyToastModel(e.error.message))) }
            },
        )
    }
}
