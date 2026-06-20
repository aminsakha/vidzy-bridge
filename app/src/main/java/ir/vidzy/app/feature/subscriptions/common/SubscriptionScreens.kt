package ir.vidzy.app.feature.subscriptions.common

sealed class SubscriptionScreens(val route: String) {

    companion object {
        const val SUBSCRIPTION_PLANS = "SUBSCRIPTION_PLANS"
    }

    data object SubscriptionPlane : SubscriptionScreens(SUBSCRIPTION_PLANS)

}