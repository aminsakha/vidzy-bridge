package ir.vidzy.app.feature.subscriptions.subscriptionPlans

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.feature.subscriptions.subscriptionPlans.model.SubscriptionPlanItemModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object SubscriptionPlansContract {

    data class State(
        val isLoading: Boolean = false,
        val plansList: ImmutableList<SubscriptionPlanItemModel> = persistentListOf(),
        val voucher: String = ""
    )

    sealed interface Action {
        data class OnVoucherChanged(val voucher: String) : Action
        data class OnPlanCLicked(val planId: Long) : Action
        data object GetSubSubscriptionsList : Action
        data object SubmitVoucher : Action
        data object BackClicked : Action
    }

    sealed interface Effect {
        data class ShowErrorMessage(val message: UiText) : Effect
        data class ShowMessage(val message: UiText) : Effect
        data object ShowLogin : Effect
        data object NavigateBack : Effect
        data class NavigateToBill(val planId: Long) : Effect
    }

}