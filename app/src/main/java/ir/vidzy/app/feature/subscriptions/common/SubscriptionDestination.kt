package ir.vidzy.app.feature.subscriptions.common

import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionBillModel
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionPlanItemModel
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel

sealed interface SubscriptionDestination {
    data object SubscriptionsPlan : SubscriptionDestination
    data class PaymentSuccess(val data: SubscriptionPaymentReceiptModel) : SubscriptionDestination
    data class PaymentFailed(
        val plans: List<SubscriptionPlanItemModel>,
        val bill: SubscriptionBillModel?
    ) : SubscriptionDestination
}
