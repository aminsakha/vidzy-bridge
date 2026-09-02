package ir.vidzy.tv.subscription.profile

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.components.toast.VidzyToastState
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.usecase.profile.GetUserProfileUseCase
import ir.vidzy.domain.usecase.subscription.GetActiveSubscriptionOfUserInfoUseCase
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.subscription.UpdateSubscriptionStatusUseCase
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.ext.onData
import ir.vidzy.tv.common.ext.onError
import ir.vidzy.tv.common.model.FormattedTimeModel
import ir.vidzy.tv.common.viewModel.BaseViewModel
import ir.vidzy.tv.common.viewModel.UiState
import ir.vidzy.tv.common.viewModel.loadResult
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class SubscriptionProfileViewModel
@Inject
constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getActiveSubscriptionOfUserInfoUseCase: GetActiveSubscriptionOfUserInfoUseCase,
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val updateSubscriptionStatusUseCase: UpdateSubscriptionStatusUseCase,
) : BaseViewModel<SubscriptionProfileViewModel.State, SubscriptionProfileViewModel.Event>(State()) {

    data class State(
        val purchasedSubscriptionName: String? = null,
        val subscriptionTimeEnds: Long = 0,
        val remainTimer: FormattedTimeModel? = null,
        val activeSubscriptionState: UiState<PurchasedSubscription> = UiState.NotLoaded,
        val isLogoutState: Boolean = false,
        val isAuthorized: Boolean = false,
    )

    sealed interface Event {
        data class Toast(val message: VidzyToastModel) : Event

        data object NotLoggedIn : Event
    }

    fun onLaunch() {
        getChildProfile()
    }

    private fun getChildProfile() {
        // no need to update from remote because updated in home page
        getUserProfileUseCase()
            .onEach { result ->
                if (result == null) {
                    if (!currentState.isLogoutState) handleError(Error.NotLoggedIn)
                    return@onEach
                }
                setState { copy(isAuthorized = result.isAuthorized) }
                updateActiveSubscriptionStatus()
            }
            .launchIn(viewModelScope)
    }

    /** get subscription time ends onCreate */
    private fun updateActiveSubscriptionStatus() {
        if (currentState.isAuthorized) return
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
                                VidzyToastModel(text = error, state = VidzyToastState.Error)
                            )
                        )
                    }
                }
            },
        )
    }

    private fun getSubscriptionTimeEnds() {
        setState { copy(subscriptionTimeEnds = getSubscriptionTimeEndsUseCase()) }
    }

    private fun calculateSubscriptionTimer(seconds: Long) {
        val day = TimeUnit.SECONDS.toDays(seconds).toInt()
        val hours = TimeUnit.SECONDS.toHours(seconds) - day * 24
        val minute = TimeUnit.SECONDS.toMinutes(seconds) - TimeUnit.SECONDS.toHours(seconds) * 60
        val second = TimeUnit.SECONDS.toSeconds(seconds) - TimeUnit.SECONDS.toMinutes(seconds) * 60
        setState { copy(remainTimer = FormattedTimeModel(day, hours, minute, second)) }
    }

    private fun handleError(error: Error) {
        if (error is Error.NotLoggedIn || error is Error.TokenExpired) sendEvent(Event.NotLoggedIn)
        else sendEvent(Event.Toast(VidzyToastModel(text = error.message)))
    }
}
