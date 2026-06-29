package ir.vidzy.app.feature.subscriptions.subscriptionbill

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.toSubscription
import ir.vidzy.app.subscription.IBuySubscription
import ir.vidzy.app.subscription.MarketStatus
import ir.vidzy.app.util.extension.isPackageInstalled
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionDuration
import ir.vidzy.domain.usecase.profile.IsUserLogInUseCase
import ir.vidzy.domain.usecase.subscription.ValidateBazaarPaymentUseCase
import ir.vidzy.domain.usecase.subscription.ValidateMyketPaymentUseCase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionBillViewModel @Inject constructor(
    private val isUserLogInUseCase: IsUserLogInUseCase,
    private val buySubscription: IBuySubscription,
    private val validateBazaarPaymentUseCase: ValidateBazaarPaymentUseCase,
    private val validateMyketPaymentUseCase: ValidateMyketPaymentUseCase
) : MviViewModel<SubscriptionBillContract.State, SubscriptionBillContract.Action, SubscriptionBillContract.Effect>(
    initialUiState = SubscriptionBillContract.State()
) {

    companion object {
        const val FLAVOR_BAZAAR = "bazaar"
        const val FLAVOR_MYKET = "myket"
        const val PACKAGE_BAZAAR = "com.farsitel.bazaar"
        const val PACKAGE_MYKET = "ir.mservices.market"
    }

    init {
        observeMarketStatus()
    }

    override fun onAction(action: SubscriptionBillContract.Action) {
        when (action) {
            is SubscriptionBillContract.Action.BuySubscription -> initiatePayment(
                action.context,
                action.registry
            )

            is SubscriptionBillContract.Action.SetBillData -> updateUiState { copy(bill = action.bill) }
            SubscriptionBillContract.Action.DismissMarketDialog -> updateUiState {
                copy(
                    showMarketNotInstalledDialog = false
                )
            }
        }
    }

    private fun observeMarketStatus() = viewModelScope.launch {
        buySubscription.purchaseStatus.collectLatest { status ->
            when (status) {
                is MarketStatus.Loading -> updateUiState { copy(isLoading = true) }
                is MarketStatus.Success -> {
                    updateUiState { copy(isLoading = false) }
                    verifyMarketPurchase(status.context, status.purchaseToken, status.plan)
                }

                is MarketStatus.Error -> {
                    updateUiState { copy(isLoading = false) }
                    showErrorToast(UiText.DynamicString(status.message.orEmpty()))
                }

                is MarketStatus.Consumed -> {
                    updateUiState { copy(isLoading = false) }
                    emitSideEffect(SubscriptionBillContract.Effect.NavigateToSuccess)
                }

                is MarketStatus.Idle, is MarketStatus.NotPurchased -> {
                    updateUiState { copy(isLoading = false) }
                }
            }
        }
    }

    private fun initiatePayment(context: Context, registry: ActivityResultRegistry) {
        if (uiState.value.isLoading) return

        if (!isUserLogInUseCase()) {
            emitSideEffect(SubscriptionBillContract.Effect.ShowLogin)
            return
        }

        if (!checkMarketInstallation(context)) return

        uiState.value.bill?.let { bill ->
            viewModelScope.launch {
                buySubscription.launchPurchaseFlow(
                    context = context,
                    registry = registry,
                    plan = bill.toSubscription(uiState.value.voucher),
                    voucher = uiState.value.voucher
                )
            }
        }
    }

    private fun checkMarketInstallation(context: Context): Boolean {
        val (packageName, marketName) = when (BuildConfig.FLAVOR) {
            FLAVOR_BAZAAR -> PACKAGE_BAZAAR to "بازار"
            FLAVOR_MYKET -> PACKAGE_MYKET to "مایکت"
            else -> return true
        }

        return context.isPackageInstalled(packageName).also { isInstalled ->
            if (!isInstalled) {
                updateUiState {
                    copy(
                        showMarketNotInstalledDialog = true,
                        marketName = marketName
                    )
                }
            }
        }
    }

    private fun verifyMarketPurchase(context: Context, token: String, plan: Subscription) {
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            val result = when (BuildConfig.FLAVOR) {
                FLAVOR_BAZAAR -> validateBazaarPaymentUseCase(
                    plan.id,
                    plan.cafeBazarProductId.orEmpty(),
                    token,
                    plan.calculateDuration(),
                    plan.voucher.orEmpty()
                )

                FLAVOR_MYKET -> validateMyketPaymentUseCase(
                    plan.id, plan.myketProductId.orEmpty(), token, plan.calculateDuration()
                )

                else -> Result.Error(Error.Unknown)
            }

            if (result is Result.Success && result.data) {
                buySubscription.consumeProduct(context, token)
            } else {
                // error handling
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    private fun Subscription.calculateDuration(): Long {
        val weight = when (periodType) {
            SubscriptionDuration.DAILY -> 24 * 60 * 60 * 1000L
            SubscriptionDuration.MONTHLY -> 30 * 24 * 60 * 60 * 1000L
            SubscriptionDuration.YEARLY -> 365 * 24 * 60 * 60 * 1000L
        }
        return periodCount * weight
    }

    private fun showErrorToast(message: UiText) {
        emitSideEffect(SubscriptionBillContract.Effect.ShowErrorMessage(message))
    }

    override fun onCleared() {
        buySubscription.dispose()
        super.onCleared()
    }
}
