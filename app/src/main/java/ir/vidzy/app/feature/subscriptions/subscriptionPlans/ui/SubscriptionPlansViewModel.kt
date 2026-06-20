package ir.vidzy.app.feature.subscriptions.subscriptionPlans.ui

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import javax.inject.Inject

@HiltViewModel
class SubscriptionPlansViewModel @Inject constructor(

) : MviViewModel<SubscriptionPlansContract.State, SubscriptionPlansContract.Action, SubscriptionPlansContract.Effect>(
    initialUiState = SubscriptionPlansContract.State()
) {

    override fun onAction(action: SubscriptionPlansContract.Action) {
        TODO("Not yet implemented")
    }

}