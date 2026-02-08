package ir.vidzy.tv.subscription

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.usecase.subscription.GetActiveSubscriptionOfUserInfoUseCase
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.subscription.UpdateSubscriptionStatusUseCase
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.model.FormattedTimeModel
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class SubscriptionProfileViewModel @Inject constructor(
    private val getActiveSubscriptionOfUserInfoUseCase: GetActiveSubscriptionOfUserInfoUseCase,
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val updateSubscriptionStatusUseCase: UpdateSubscriptionStatusUseCase
) : BaseViewModel<SubscriptionProfileViewModel.State, SubscriptionProfileViewModel.Event>(State()) {

    data class State(
        val purchasedSubscriptionName: String? = null,
        val subscriptionTimeEnds: Long = 0,
        val remainTimer: FormattedTimeModel? = null,
        val activeSubscriptionState: UiState<PurchasedSubscription> = UiState.NotLoaded
    )

    sealed interface Event {
        data class Toast(val message: KidzyToastModel) : Event
    }

    fun onLaunch() {
        updateActiveSubscriptionStatus()
    }

    /**
     * get subscription time ends onCreate
     */
    private fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            getLastActiveSubscriptionOfUserRemainedTime()
            getSubscriptionTimeEnds()
            updateSubscriptionStatusUseCase()
            getSubscriptionTimeEnds()
        }
    }

    private fun getLastActiveSubscriptionOfUserRemainedTime() {
        loadResult(
            state = currentState.activeSubscriptionState,
            call = { getActiveSubscriptionOfUserInfoUseCase() },
            result = {
                setState { copy(activeSubscriptionState = it) }
                it.onData { data ->
                    calculateSubscriptionTimer(data.remained / 1000)
                    setState { copy(purchasedSubscriptionName = data.name) }
                }
                it.onError { e ->
                    e.error.message?.let { error ->
                        sendEvent(
                            Event.Toast(
                                KidzyToastModel(
                                    text = error,
                                    state = KidzyToastState.Error
                                )
                            )
                        )
                    }
                }
            }
        )
    }

    private fun getSubscriptionTimeEnds() {
        setState { copy(subscriptionTimeEnds = getSubscriptionTimeEndsUseCase()) }
    }

    private fun calculateSubscriptionTimer(seconds: Long) {
        val day = TimeUnit.SECONDS.toDays(seconds).toInt()
        val hours = TimeUnit.SECONDS.toHours(seconds) - day * 24
        val minute =
            TimeUnit.SECONDS.toMinutes(seconds) - TimeUnit.SECONDS.toHours(seconds) * 60
        val second =
            TimeUnit.SECONDS.toSeconds(seconds) - TimeUnit.SECONDS.toMinutes(seconds) * 60
        setState { copy(remainTimer = FormattedTimeModel(day, hours, minute, second)) }
    }
}