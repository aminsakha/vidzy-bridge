package ir.vidzy.app.feature.subscriptions.subscriptionPlans

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.feature.subscriptions.subscriptionPlans.model.toSubscriptionPlanItemModel
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.subscription.GetAllSubscriptionPlansUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionPlansViewModel @Inject constructor(
    private val getAllSubscriptionPlansUseCase: GetAllSubscriptionPlansUseCase,
) : MviViewModel<SubscriptionPlansContract.State, SubscriptionPlansContract.Action, SubscriptionPlansContract.Effect>(
    initialUiState = SubscriptionPlansContract.State()
) {

    override fun onAction(action: SubscriptionPlansContract.Action) {
        when (action) {
            SubscriptionPlansContract.Action.GetSubSubscriptionsList -> getSubSubscriptions()
            SubscriptionPlansContract.Action.BackClicked -> {}
        }
    }

    private fun getSubSubscriptions() {
        if (uiState.value.isLoading) return
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            when (val result = getAllSubscriptionPlansUseCase()) {
                is Result.Success -> {
                    updateUiState {
                        copy(plansList = result.data.map { it.toSubscriptionPlanItemModel(false) }
                            .toImmutableList())
                    }
                }

                is Result.Error -> {
                    showError(result.error)
                }
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    private fun showError(error: Error) {
        updateUiState { copy(isLoading = false) }
        emitSideEffect(
            SubscriptionPlansContract.Effect.ShowMessage(
                UiText.DynamicString(error.message ?: "")
            )
        )
    }
}