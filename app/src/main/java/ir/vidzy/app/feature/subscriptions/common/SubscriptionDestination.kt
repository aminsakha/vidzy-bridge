package ir.vidzy.app.feature.subscriptions.common

interface SubscriptionDestination {
    data object SubscriptionsPlan : SubscriptionDestination
    data class SubscriptionBill(val planId: Long) : SubscriptionDestination
    data object PaymentSuccess : SubscriptionDestination
    data object PaymentFailed : SubscriptionDestination
}