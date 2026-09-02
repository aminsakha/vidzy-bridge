package ir.vidzy.tv.subscription.qrCode

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.components.toast.VidzyToastState
import ir.vidzy.app.tv.R
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.usecase.subscription.GetActiveSubscriptionOfUserInfoUseCase
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.ext.onData
import ir.vidzy.tv.common.ext.onError
import ir.vidzy.tv.common.viewModel.BaseViewModel
import ir.vidzy.tv.common.viewModel.UiState
import ir.vidzy.tv.common.viewModel.loadResult
import jakarta.inject.Inject

@HiltViewModel
class SubscriptionQrCodeViewModel
@Inject
constructor(
    private val getActiveSubscriptionOfUserInfoUseCase: GetActiveSubscriptionOfUserInfoUseCase
) : BaseViewModel<SubscriptionQrCodeViewModel.State, SubscriptionQrCodeViewModel.Event>(State()) {

    data class State(
        val activeSubscriptionState: UiState<PurchasedSubscription> = UiState.NotLoaded
    )

    sealed interface Event {
        data class Toast(val message: VidzyToastModel) : Event

        data object NavigateToSubscriptionProfile : Event
    }

    fun getLastActiveSubscriptionOfUserRemainedTime() {
        loadResult(
            state = currentState.activeSubscriptionState,
            call = { getActiveSubscriptionOfUserInfoUseCase() },
            result = {
                setState { copy(activeSubscriptionState = it) }
                it.onData { sendEvent(Event.NavigateToSubscriptionProfile) }
                it.onError { e ->
                    if (e.error is Error.Unknown)
                        sendEvent(
                            Event.Toast(
                                VidzyToastModel(textRes = R.string.subscription_not_active_text)
                            )
                        )
                    else
                        e.error.message?.let {
                            sendEvent(
                                Event.Toast(
                                    VidzyToastModel(text = it, state = VidzyToastState.Error)
                                )
                            )
                        }
                }
            },
        )
    }
}
