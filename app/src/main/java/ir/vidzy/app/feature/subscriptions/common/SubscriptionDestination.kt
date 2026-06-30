package ir.vidzy.app.feature.subscriptions.common

import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel

sealed interface SubscriptionDestination {
    data object SubscriptionsPlan : SubscriptionDestination
    data class PaymentSuccess(val data: SubscriptionPaymentReceiptModel) : SubscriptionDestination
    data object PaymentFailed : SubscriptionDestination
}
