package ir.vidzy.app.feature.subscriptions.subscriptionPlans

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.feature.subscriptions.subscriptionPlans.model.SubscriptionPlanItemModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object SubscriptionPlansContract {

    data class State(
        val isLoading: Boolean = false,
        val plansList: ImmutableList<SubscriptionPlanItemModel> = persistentListOf()
    )

    sealed interface Action {
        data object GetSubSubscriptionsList : Action
        data object BackClicked : Action
    }

    sealed interface Effect {
        data class ShowMessage(val message: UiText) : Effect
    }

}