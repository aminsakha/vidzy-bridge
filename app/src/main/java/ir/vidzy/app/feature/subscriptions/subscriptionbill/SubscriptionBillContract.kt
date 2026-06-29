package ir.vidzy.app.feature.subscriptions.subscriptionbill

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionBillModel

object SubscriptionBillContract {
    data class State(
        val isLoading: Boolean = false,
        val bill: SubscriptionBillModel? = null,
        val voucher: String = "",
        val showMarketNotInstalledDialog: Boolean = false,
        val marketName: String = ""
    )

    sealed interface Action {
        data class BuySubscription(
            val context: Context,
            val registry: ActivityResultRegistry
        ) : Action

        data class SetBillData(val bill: SubscriptionBillModel) : Action
        data object DismissMarketDialog : Action
    }

    sealed interface Effect {
        data class ShowErrorMessage(val message: UiText) : Effect
        data class ShowMessage(val message: UiText) : Effect
        data object ShowLogin : Effect
        data object NavigateToSuccess : Effect
    }
}
