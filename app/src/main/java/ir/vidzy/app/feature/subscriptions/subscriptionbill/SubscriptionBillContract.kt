package ir.vidzy.app.feature.subscriptions.subscriptionbill

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionBillModel
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel

object SubscriptionBillContract {
    data class State(
        val isLoading: Boolean = false,
        val bill: SubscriptionBillModel? = null,
        val voucher: String = "",
        val showMarketNotInstalledDialog: Boolean = false,
        val marketName: Int? = null,
        val sendLinkToParent: Boolean = false,
        val entityId: String? = null,
        val customRedirectUrl: String? = null,
        val showLoginDialog: Boolean = false
    )

    sealed interface Action {
        data class BuySubscription(
            val context: Context,
            val registry: ActivityResultRegistry
        ) : Action

        data class SetBillData(val bill: SubscriptionBillModel) : Action

        data class SetInitialData(
            val entityId: String?,
            val redirectUrl: String?,
            val voucher: String? = null
        ) : Action

        data class OnSendLinkToParentChanged(val send: Boolean) : Action

        data class CheckMarketInstallation(val context: Context) : Action
        
        data object DismissMarketDialog : Action
        data object DismissLoginDialog : Action
        data object OnLoginClicked : Action
    }

    sealed interface Effect {
        data class ShowErrorMessage(val message: UiText) : Effect
        data class ShowMessage(val message: UiText) : Effect
        data object ShowLogin : Effect
        data class NavigateToSuccess(val receipt: SubscriptionPaymentReceiptModel) : Effect
        data object NavigateToError : Effect
        data class OpenBrowser(val url: String) : Effect
    }
}
