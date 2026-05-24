package ir.vidzy.tv.appInfo.aboutUs

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.usecase.general.GetAboutUsUseCase
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import javax.inject.Inject

@HiltViewModel
class AboutUsViewModel @Inject constructor(
    private val getAboutUsUseCase: GetAboutUsUseCase
) : BaseViewModel<AboutUsViewModel.State, AboutUsViewModel.Event>(State()) {

    data class State(
        val aboutUsState: UiState<String> = UiState.NotLoaded,
    )

    sealed interface Event {
        data class Toast(val message: KidzyToastModel) : Event
    }

    fun onLaunch() {
        getAboutUsText()
    }

    private fun getAboutUsText() {
        loadResult(
            state = currentState.aboutUsState,
            call = { getAboutUsUseCase() },
            result = {
                setState { copy(aboutUsState = it) }
                it.onData { data ->
                    setState { copy(aboutUsState = UiState.Data(data)) }
                }
                it.onError { e ->
                    sendEvent(Event.Toast(KidzyToastModel(e.error.message)))
                }
            }
        )
    }

}