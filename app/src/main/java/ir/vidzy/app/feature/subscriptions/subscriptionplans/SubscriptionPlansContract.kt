package ir.vidzy.app.feature.subscriptions.subscriptionplans

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionBillModel
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.SubscriptionPlanItemModel
import ir.vidzy.app.feature.subscriptions.successpayment.model.SubscriptionPaymentReceiptModel
import ir.vidzy.app.model.FormattedTimeUiModel
import ir.vidzy.domain.model.PurchasedSubscription
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object SubscriptionPlansContract {

    data class State(
        val isSubscriptionEnabled: Boolean? = null,
        val isLoading: Boolean = false,
        val plansList: ImmutableList<SubscriptionPlanItemModel> = persistentListOf(),
        val voucher: String = "",
        val showBillDialog: Boolean = false,
        val bill: SubscriptionBillModel? = null,
        val activeSubscription: PurchasedSubscription? = null,
        val remainTimer: FormattedTimeUiModel? = null,
        val showActiveSubscriptionDialog: Boolean = false,
        val showZipadDialog: Boolean = false,
        val showLoginDialog: Boolean = false
    ) {
        val isBlur = isLoading || showActiveSubscriptionDialog || showZipadDialog || showLoginDialog
    }

    sealed interface Action {
        data class OnVoucherChanged(val voucher: String) : Action
        data class OnPlanCLicked(val plan: SubscriptionPlanItemModel) : Action
        data object DismissBillDialog : Action
        data object SubmitVoucher : Action
        data object BackClicked : Action
        data class ShowPaymentSuccessScreen(val receipt: SubscriptionPaymentReceiptModel) : Action
        data class ShowPaymentErrorScreen(
            val plans: List<SubscriptionPlanItemModel>,
            val bill: SubscriptionBillModel?
        ) : Action
        data object DismissLoginDialog : Action
        data object OnLoginClicked : Action
    }

    sealed interface Effect {
        data object ShowSubscriptionDisabledDialog : Effect
        data class ShowErrorMessage(val message: UiText) : Effect
        data class ShowMessage(val message: UiText) : Effect
        data object ShowLogin : Effect
        data object NavigateBack : Effect
        data class NavigateToSuccess(val receipt: SubscriptionPaymentReceiptModel) : Effect
        data class NavigateToError(
            val plans: List<SubscriptionPlanItemModel>,
            val bill: SubscriptionBillModel?
        ) : Effect
    }

}
