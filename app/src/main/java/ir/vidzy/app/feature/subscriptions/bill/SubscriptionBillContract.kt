package ir.vidzy.app.feature.subscriptions.bill

object SubscriptionBillContract {

    data class State(
        val loading: Boolean = false
    )

    sealed interface Action {
        data object OnDismissRequest : Action
    }

    sealed interface Effect {
        data object DismissDialog : Effect
    }
}