package ir.vidzy.app.feature.subscriptions.subscriptionplans

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.common.FLAVOR_MYKET
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.toSubscription
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.toSubscriptionBill
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.toSubscriptionPlanItemModel
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.subscription.CheckVoucherUseCase
import ir.vidzy.domain.usecase.subscription.GetAllSubscriptionPlansUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionPlansViewModel @Inject constructor(
    private val getAllSubscriptionPlansUseCase: GetAllSubscriptionPlansUseCase,
    private val checkVoucherUseCase: CheckVoucherUseCase,
) : MviViewModel<SubscriptionPlansContract.State, SubscriptionPlansContract.Action, SubscriptionPlansContract.Effect>(
    initialUiState = SubscriptionPlansContract.State()
) {

    override fun onAction(action: SubscriptionPlansContract.Action) {
        when (action) {
            is SubscriptionPlansContract.Action.GetSubSubscriptionsList -> getSubSubscriptions()
            is SubscriptionPlansContract.Action.BackClicked ->
                emitSideEffect(SubscriptionPlansContract.Effect.NavigateBack)

            is SubscriptionPlansContract.Action.OnVoucherChanged ->
                updateUiState { copy(voucher = action.voucher) }

            is SubscriptionPlansContract.Action.SubmitVoucher -> submitVoucher()
            is SubscriptionPlansContract.Action.OnPlanCLicked -> {
                updateUiState {
                    copy(
                        showBillDialog = true,
                        bill = action.plan.toSubscriptionBill()
                    )
                }
            }

            SubscriptionPlansContract.Action.DismissBillDialog ->
                updateUiState { copy(showBillDialog = false) }

            is SubscriptionPlansContract.Action.ShowPaymentSuccessScreen -> {
                updateUiState { copy(showBillDialog = false) }
                emitSideEffect(SubscriptionPlansContract.Effect.NavigateToSuccess(action.receipt))
            }

            is SubscriptionPlansContract.Action.ShowPaymentErrorScreen ->
                emitSideEffect(SubscriptionPlansContract.Effect.NavigateToError(action.plans))
        }
    }

    private fun getSubSubscriptions() {
        if (uiState.value.isLoading) return
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            when (val result = getAllSubscriptionPlansUseCase()) {
                is Result.Success -> {
                    updateUiState {
                        copy(plansList = result.data.map { it.toSubscriptionPlanItemModel() }
                            .toImmutableList())
                    }
                }
                is Result.Error -> showError(result.error)
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    private fun submitVoucher() {
        if (uiState.value.isLoading) return

        if (BuildConfig.FLAVOR == FLAVOR_MYKET) {
            showErrorToast(UiText.StringResource(R.string.subscription_do_not_use_myket_market))
            return
        }

        val voucher = uiState.value.voucher
        if (voucher.isEmpty()) {
            showErrorToast(UiText.StringResource(R.string.subscription_voucher_not_set_error))
            return
        }

        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            when (val result = checkVoucherUseCase(
                    voucherHash = voucher,
                    subscriptionPlans = uiState.value.plansList.map { it.toSubscription(voucher) }
                )
            ) {
                is Result.Success -> {
                    updateUiState {
                        copy(plansList = result.data.map { it.toSubscriptionPlanItemModel() }
                            .toImmutableList())
                    }
                    showToast(UiText.StringResource(R.string.subscription_voucher_applied))
                }
                is Result.Error -> {
                    if (result.error == Error.AlreadyUsed) {
                        showErrorToast(UiText.StringResource(R.string.subscription_voucher_already_used_error))
                    } else {
                        showError(result.error)
                    }
                }
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    private fun showError(error: Error) {
        if (error == Error.NotLoggedIn) {
            emitSideEffect(SubscriptionPlansContract.Effect.ShowLogin)
            return
        }
        updateUiState { copy(isLoading = false) }
        showErrorToast(UiText.DynamicString(error.message ?: ""))
    }

    private fun showErrorToast(message: UiText) {
        emitSideEffect(SubscriptionPlansContract.Effect.ShowErrorMessage(message))
    }

    private fun showToast(message: UiText) {
        emitSideEffect(SubscriptionPlansContract.Effect.ShowMessage(message))
    }
}
