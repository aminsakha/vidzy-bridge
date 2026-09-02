package ir.vidzy.app.feature.subscriptions.successpayment

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import javax.inject.Inject

@HiltViewModel
class SuccessPaymentViewModel @Inject constructor() :
    MviViewModel<SuccessPaymentContract.State, SuccessPaymentContract.Action, SuccessPaymentContract.Effect>(
        initialUiState = SuccessPaymentContract.State()
    ) {

    override fun onAction(action: SuccessPaymentContract.Action) {
        when (action) {
            is SuccessPaymentContract.Action.SetReceipt -> {
                updateUiState { copy(subscriptionPayment = action.receipt) }
            }

            SuccessPaymentContract.Action.BackClicked -> {
                emitSideEffect(SuccessPaymentContract.Effect.NavigateBack)
            }
        }
    }
}
