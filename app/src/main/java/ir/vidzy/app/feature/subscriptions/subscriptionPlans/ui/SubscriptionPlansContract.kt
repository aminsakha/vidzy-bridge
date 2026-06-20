package ir.vidzy.app.feature.subscriptions.subscriptionPlans.ui

object SubscriptionPlansContract {

    data class State(val loading: Boolean = false)

    sealed interface Action {}

    sealed interface Effect {}

}