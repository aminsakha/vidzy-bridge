package ir.vidzy.app.feature.subscriptions.successpayment

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SuccessPaymentViewModel @Inject constructor(

) : MviViewModel<SuccessPaymentContract.State, SuccessPaymentContract.Action, SuccessPaymentContract.Effect>(
    initialUiState = SuccessPaymentContract.State()
) {
    override fun onAction(action: SuccessPaymentContract.Action) {
        when (action) {
            SuccessPaymentContract.Action.BackClicked ->
                emitSideEffect(SuccessPaymentContract.Effect.NavigateBack)
        }
    }

    init {
        setData()
    }

    private fun setData() {
        viewModelScope.launch {
            updateUiState {
                copy(
                    subscriptionPayment = SubscriptionPaymentReceiptModel(
                        trackingCode = "237453453",
                        amountPaid = "27500 تومان",
                        productName = "اشتراک یک ماهه"
                    )
                )
            }
        }
    }
}