package ir.vidzy.app.feature.subscriptions.failedpayment

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.feature.subscriptions.common.FLAVOR_DIRECT
import ir.vidzy.app.feature.subscriptions.common.FLAVOR_PLAY_STORE
import ir.vidzy.app.feature.subscriptions.common.IBuySubscription
import ir.vidzy.app.feature.subscriptions.common.MarketStatus
import ir.vidzy.app.feature.subscriptions.common.createReceipt
import ir.vidzy.app.feature.subscriptions.common.createRedirectUrl
import ir.vidzy.app.feature.subscriptions.common.model.MarketOptions
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.toDomain
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.toSubscription
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FailedPaymentViewModel @Inject constructor(
    private val buySubscription: IBuySubscription,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<FailedPaymentContract.State, FailedPaymentContract.Action, FailedPaymentContract.Effect>(
    initialUiState = FailedPaymentContract.State()
) {
    override fun onAction(action: FailedPaymentContract.Action) {
        when (action) {
            FailedPaymentContract.Action.BackClicked ->
                emitSideEffect(FailedPaymentContract.Effect.NavigateBack)

            is FailedPaymentContract.Action.RetryClicked -> {
                updateUiState { copy(registry = action.registry) }
                checkExistingPurchases(action.context)
            }

            is FailedPaymentContract.Action.SetInitialData -> {
                updateUiState {
                    copy(
                        bill = action.bill,
                        planList = action.plans.toImmutableList(),
                        voucher = action.voucher,
                        entityId = action.entityId,
                        customRedirectUrl = action.redirectUrl
                    )
                }
            }
        }
    }

    init {
        observeMarketStatus()
    }

    private fun observeMarketStatus() = viewModelScope.launch {
        buySubscription.purchaseStatus.collectLatest { status ->
            when (status) {
                is MarketStatus.Loading -> updateUiState { copy(isLoading = true) }
                is MarketStatus.Success -> {
                    updateUiState { copy(isLoading = false) }
                    if (BuildConfig.FLAVOR == FLAVOR_DIRECT || BuildConfig.FLAVOR == FLAVOR_PLAY_STORE) {
                        emitSideEffect(FailedPaymentContract.Effect.OpenBrowser(status.purchaseToken))
                    }
                }

                is MarketStatus.Error -> {
                    updateUiState { copy(isLoading = false) }
                    sendEventUseCase(
                        AppAnalyticsEvents.SubscriptionPurchaseResult(
                            planName = uiState.value.bill?.name ?: "Retry-Unknown",
                            marketType = BuildConfig.FLAVOR,
                            isSuccess = false,
                            errorMessage = status.message ?: "Retry Error"
                        )
                    )
                }

                is MarketStatus.Consumed -> {
                    updateUiState { copy(isLoading = false) }
                    sendEventUseCase(
                        AppAnalyticsEvents.SubscriptionPurchaseResult(
                            planName = uiState.value.bill?.name ?: "Retry-Unknown",
                            marketType = BuildConfig.FLAVOR,
                            isSuccess = true,
                            errorMessage = ""
                        )
                    )
                    val receipt = createReceipt(uiState.value.bill)
                    emitSideEffect(FailedPaymentContract.Effect.NavigateToSuccess(receipt))
                }

                is MarketStatus.NotPurchased ->
                    uiState.value.registry?.let { retryPayment(status.context, it) }

                else -> updateUiState { copy(isLoading = false) }
            }
        }
    }

    private fun checkExistingPurchases(context: Context) {
        viewModelScope.launch {
            buySubscription.checkExistingPurchases(
                context,
                uiState.value.planList.map { it.toSubscription(uiState.value.voucher) }
            )
        }
    }

    private fun retryPayment(context: Context, registry: ActivityResultRegistry) {
        if (uiState.value.isLoading) return

        val bill = uiState.value.bill ?: return

        sendEventUseCase(
            AppAnalyticsEvents.SubscriptionPurchaseSelect(
                planName = bill.name,
                marketType = BuildConfig.FLAVOR
            )
        )

        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            val redirectUrl =
                createRedirectUrl(bill, uiState.value.customRedirectUrl, uiState.value.entityId)

            buySubscription.launchPurchaseFlow(
                context = context,
                registry = registry,
                plan = bill.toDomain(uiState.value.voucher),
                voucher = uiState.value.voucher,
                options = MarketOptions(
                    redirectUrl = redirectUrl,
                    sendLinkToParent = uiState.value.sendLinkToParent,
                    entityId = uiState.value.entityId
                )
            )
        }
    }
}