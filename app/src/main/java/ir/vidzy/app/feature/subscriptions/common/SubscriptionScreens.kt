package ir.vidzy.app.feature.subscriptions.common

sealed class SubscriptionScreens(val route: String) {

    companion object {
        const val SUBSCRIPTION_FLOW = "SUBSCRIPTION_FLOW"
        const val SUBSCRIPTION_PLANS = "SUBSCRIPTION_PLANS"
    }

    data object StartSubscriptionFlow : SubscriptionScreens(SUBSCRIPTION_FLOW)
    data object SubscriptionPlane : SubscriptionScreens(SUBSCRIPTION_PLANS)

}