package ir.vidzy.tv.subscription

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.tv.R
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.usecase.subscription.GetActiveSubscriptionOfUserInfoUseCase
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import jakarta.inject.Inject

@HiltViewModel
class SubscriptionQrCodeViewModel @Inject constructor(
    private val getActiveSubscriptionOfUserInfoUseCase: GetActiveSubscriptionOfUserInfoUseCase
) : BaseViewModel<SubscriptionQrCodeViewModel.State, SubscriptionQrCodeViewModel.Event>(State()) {

    data class State(
        val activeSubscriptionState: UiState<PurchasedSubscription> = UiState.NotLoaded
    )

    sealed interface Event {
        data class Toast(val message: KidzyToastModel) : Event
        data object NavigateToSubscriptionProfile : Event
    }

    fun getLastActiveSubscriptionOfUserRemainedTime() {
        loadResult(
            state = currentState.activeSubscriptionState,
            call = { getActiveSubscriptionOfUserInfoUseCase() },
            result = {
                setState { copy(activeSubscriptionState = it) }
                it.onData {
                    sendEvent(Event.NavigateToSubscriptionProfile)
                }
                it.onError { e ->
                    if (e.error is Error.Unknown)
                        sendEvent(
                            Event.Toast(
                                KidzyToastModel(
                                    textRes = R.string.subscription_not_active_text
                                )
                            )
                        )
                    else
                        e.error.message?.let {
                            sendEvent(
                                Event.Toast(
                                    KidzyToastModel(
                                        text = it,
                                        state = KidzyToastState.Error
                                    )
                                )
                            )
                        }
                }
            }
        )
    }

}