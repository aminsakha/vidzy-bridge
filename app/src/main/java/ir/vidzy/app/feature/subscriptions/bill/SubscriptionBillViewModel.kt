package ir.vidzy.app.feature.subscriptions.bill

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import javax.inject.Inject

@HiltViewModel
class SubscriptionBillViewModel @Inject constructor(

) : MviViewModel<SubscriptionBillContract.State, SubscriptionBillContract.Action, SubscriptionBillContract.Effect>(
    initialUiState = SubscriptionBillContract.State()
) {

    override fun onAction(action: SubscriptionBillContract.Action) {
        when (action) {
            SubscriptionBillContract.Action.OnDismissRequest ->
                emitSideEffect(SubscriptionBillContract.Effect.DismissDialog)
        }
    }

}