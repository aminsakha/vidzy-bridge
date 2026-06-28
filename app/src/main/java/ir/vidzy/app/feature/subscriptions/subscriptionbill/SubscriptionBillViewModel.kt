package ir.vidzy.app.feature.subscriptions.subscriptionbill

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.domain.usecase.profile.IsUserLogInUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionBillViewModel @Inject constructor(
    private val isUserLogInUseCase: IsUserLogInUseCase,
) : MviViewModel<SubscriptionBillContract.State, SubscriptionBillContract.Action, SubscriptionBillContract.Effect>(
    initialUiState = SubscriptionBillContract.State()
) {

    override fun onAction(action: SubscriptionBillContract.Action) {
        when (action) {
            SubscriptionBillContract.Action.BuySubscription -> buySubscription()
        }
    }

    private fun buySubscription() {
        if (uiState.value.isLoading) return
        if (isUserLogInUseCase()) {
            emitSideEffect(SubscriptionBillContract.Effect.ShowLogin)
            return
        }

        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }

            updateUiState { copy(isLoading = false) }
        }
    }

    private fun showErrorToast(message: UiText) {
        emitSideEffect(SubscriptionBillContract.Effect.ShowErrorMessage(message))
    }

    private fun showToast(message: UiText) {
        emitSideEffect(SubscriptionBillContract.Effect.ShowMessage(message))
    }

}