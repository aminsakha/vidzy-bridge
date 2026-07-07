package ir.vidzy.app.feature.subscriptions.subscriptionbill

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.feature.subscriptions.common.IBuySubscription
import ir.vidzy.app.feature.subscriptions.common.MarketStatus
import ir.vidzy.app.feature.subscriptions.common.checkMarketInstallation
import ir.vidzy.app.feature.subscriptions.common.createReceipt
import ir.vidzy.app.feature.subscriptions.common.createRedirectUrl
import ir.vidzy.app.feature.subscriptions.common.model.MarketOptions
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.toDomain
import ir.vidzy.domain.usecase.profile.IsUserLogInUseCase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionBillViewModel @Inject constructor(
    private val isUserLogInUseCase: IsUserLogInUseCase,
    private val buySubscription: IBuySubscription,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<SubscriptionBillContract.State, SubscriptionBillContract.Action, SubscriptionBillContract.Effect>(
    initialUiState = SubscriptionBillContract.State()
) {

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
            is SubscriptionBillContract.Action.SetInitialData -> updateUiState {
                copy(
                    entityId = action.entityId,
                    customRedirectUrl = action.redirectUrl,
                    voucher = action.voucher ?: ""
                )
            }

            is SubscriptionBillContract.Action.OnSendLinkToParentChanged -> updateUiState {
                copy(
                    sendLinkToParent = action.send
                )
            }

            is SubscriptionBillContract.Action.CheckMarketInstallation -> checkMarketInstallation(
                action.context,
                onAction = { showMarketNotInstalledDialog, marketName ->
                    updateUiState {
                        copy(
                            showMarketNotInstalledDialog = showMarketNotInstalledDialog,
                            marketName = marketName
                        )
                    }
                }
            )

            SubscriptionBillContract.Action.DismissMarketDialog -> updateUiState {
                copy(
                    showMarketNotInstalledDialog = false
                )
            }

            SubscriptionBillContract.Action.DismissLoginDialog -> updateUiState {
                copy(
                    showLoginDialog = false
                )
            }

            SubscriptionBillContract.Action.OnLoginClicked -> {
                updateUiState { copy(showLoginDialog = false) }
                emitSideEffect(SubscriptionBillContract.Effect.ShowLogin)
            }
        }
    }

    private fun observeMarketStatus() = viewModelScope.launch {
        buySubscription.purchaseStatus.collectLatest { status ->
            when (status) {
                is MarketStatus.Loading -> updateUiState { copy(isLoading = true) }
                is MarketStatus.Success -> {
                    updateUiState { copy(isLoading = false) }
                    if (BuildConfig.FLAVOR == "direct" || BuildConfig.FLAVOR == "playstore") {
                        emitSideEffect(SubscriptionBillContract.Effect.OpenBrowser(status.purchaseToken))
                    }
                }
                is MarketStatus.Error -> {
                    updateUiState { copy(isLoading = false) }
                    sendEventUseCase(
                        AppAnalyticsEvents.SubscriptionPurchaseResult(
                            planName = uiState.value.bill?.name ?: "Unknown",
                            marketType = BuildConfig.FLAVOR,
                            isSuccess = false,
                            errorMessage = status.message ?: "Market Error"
                        )
                    )
//                    emitSideEffect(SubscriptionBillContract.Effect.NavigateToError)
                }

                is MarketStatus.Consumed -> {
                    updateUiState { copy(isLoading = false) }
                    sendEventUseCase(
                        AppAnalyticsEvents.SubscriptionPurchaseResult(
                            planName = uiState.value.bill?.name ?: "Unknown",
                            marketType = BuildConfig.FLAVOR,
                            isSuccess = true,
                            errorMessage = ""
                        )
                    )
                    val receipt = createReceipt(uiState.value.bill)
                    emitSideEffect(SubscriptionBillContract.Effect.NavigateToSuccess(receipt))
                }

                else -> updateUiState { copy(isLoading = false) }
            }
        }
    }

    private fun initiatePayment(context: Context, registry: ActivityResultRegistry) {
        if (uiState.value.isLoading) return

        if (!isUserLogInUseCase()) {
            updateUiState { copy(showLoginDialog = true) }
            return
        }

        val isInstalled =
            checkMarketInstallation(context) { showMarketNotInstalledDialog, marketName ->
                updateUiState {
                    copy(
                        showMarketNotInstalledDialog = showMarketNotInstalledDialog,
                        marketName = marketName
                    )
                }
            }

        if (!isInstalled) return

        val bill = uiState.value.bill ?: return

        sendEventUseCase(
            AppAnalyticsEvents.SubscriptionPurchaseSelect(
                planName = bill.name,
                marketType = BuildConfig.FLAVOR
            )
        )

        viewModelScope.launch {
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
