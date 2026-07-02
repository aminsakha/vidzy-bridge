package ir.vidzy.app.feature.subscriptions.failedpayment

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionBillModel
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionPlanItemModel
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object FailedPaymentContract {
    data class State(
        val isLoading: Boolean = false,
        val bill: SubscriptionBillModel? = null,
        val customRedirectUrl: String? = null,
        val voucher: String = "",
        val sendLinkToParent: Boolean = false,
        val entityId: String? = null,
        val registry: ActivityResultRegistry? = null,
        val planList: ImmutableList<SubscriptionPlanItemModel> = persistentListOf()
    )

    sealed interface Action {
        data object BackClicked : Action
        data class RetryClicked(val context: Context, val registry: ActivityResultRegistry) : Action
        data class SetInitialData(
            val bill: SubscriptionBillModel?,
            val plans: List<SubscriptionPlanItemModel>,
            val voucher: String,
            val entityId: String?,
            val redirectUrl: String?
        ) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data object NavigateToError : Effect
        data class NavigateToSuccess(val receipt: SubscriptionPaymentReceiptModel) : Effect
        data class OpenBrowser(val url: String) : Effect
    }
}
