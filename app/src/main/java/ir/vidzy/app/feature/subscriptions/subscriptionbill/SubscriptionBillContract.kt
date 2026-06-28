package ir.vidzy.app.feature.subscriptions.subscriptionbill

import ir.kidzyland.core.ui.common.UiText

object SubscriptionBillContract {
    data class State(
        val isLoading: Boolean = false
    )

    sealed interface Action {
        data object BuySubscription : Action
    }

    sealed interface Effect {
        data class ShowErrorMessage(val message: UiText) : Effect
        data class ShowMessage(val message: UiText) : Effect
        data object ShowLogin : Effect
    }
}