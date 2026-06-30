package ir.vidzy.app.feature.subscriptions.successpayment

import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel

object SuccessPaymentContract {
    data class State(
        val isLoading: Boolean = false,
        val subscriptionPayment: SubscriptionPaymentReceiptModel? = null
    )

    sealed interface Action {
        data class SetReceipt(val receipt: SubscriptionPaymentReceiptModel) : Action
        data object BackClicked : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
    }
}