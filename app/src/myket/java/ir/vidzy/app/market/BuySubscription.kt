package ir.vidzy.app.market

import android.app.Activity
import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import ir.myket.billingclient.IabHelper
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.feature.subscriptions.common.IBuySubscription
import ir.vidzy.app.feature.subscriptions.common.MarketStatus
import ir.vidzy.app.feature.subscriptions.common.model.MarketOptions
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionDuration
import ir.vidzy.domain.usecase.subscription.ValidateMyketPaymentUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BuySubscription @Inject constructor(
    private val validateMyketPaymentUseCase: ValidateMyketPaymentUseCase
) : IBuySubscription {

    private var mHelper: IabHelper? = null

    private val _purchaseStatus = MutableStateFlow<MarketStatus>(MarketStatus.Idle)
    override val purchaseStatus = _purchaseStatus.asStateFlow()
    private var job: Job = Job()

    private fun getOrInitMyket(context: Context) =
        mHelper ?: IabHelper(context, BuildConfig.IAB_PUBLIC_KEY).also {
            if (BuildConfig.DEBUG) it.enableDebugLogging(true)
            mHelper = it
        }

    private fun startSetup(onSuccess: () -> Unit, onFailure: (String?) -> Unit) {
        runCatching {
            mHelper?.startSetup { iabResult ->
                if (iabResult.isSuccess) onSuccess() else onFailure(iabResult.message)
            }
        }.onFailure { e ->
            if (e is IllegalStateException) onSuccess() else onFailure(e.message)
        }
    }

    override suspend fun launchPurchaseFlow(
        context: Context,
        registry: ActivityResultRegistry,
        plan: Subscription,
        voucher: String,
        options: MarketOptions
    ) {
        _purchaseStatus.value = MarketStatus.Loading
        getOrInitMyket(context)

        startSetup(
            onSuccess = {
                runCatching {
                    mHelper?.launchPurchaseFlow(
                        context as Activity,
                        plan.myketProductId
                    ) { result, purchase ->
                        _purchaseStatus.value = if (result.isSuccess && purchase != null) {
                            job = CoroutineScope(Dispatchers.IO).launch {
                                verifyMarketPurchase(context, purchase.token, plan)
                            }
                            MarketStatus.Success(context, purchase.token, plan)
                        } else {
                            MarketStatus.Error(result.message)
                        }
                    }
                }.onFailure { _purchaseStatus.value = MarketStatus.Error(it.message) }
            },
            onFailure = { _purchaseStatus.value = MarketStatus.Error(it) }
        )
    }

    override suspend fun checkExistingPurchases(context: Context, plans: List<Subscription>) {
        _purchaseStatus.value = MarketStatus.Loading
        getOrInitMyket(context)

        startSetup(
            onSuccess = {
                runCatching {
                    mHelper?.queryInventoryAsync { result, inv ->
                        _purchaseStatus.value = if (result.isSuccess && inv != null) {
                            val activePurchase = inv.allPurchases?.firstOrNull { p ->
                                plans.any { it.myketProductId == p.sku }
                            }
                            activePurchase?.let { p ->
                                plans.find { it.myketProductId == p.sku }?.let { plan ->
                                    job = CoroutineScope(Dispatchers.IO).launch {
                                        verifyMarketPurchase(context, p.token, plan)
                                    }
                                    MarketStatus.Success(context, p.token, plan)
                                }
                            } ?: MarketStatus.NotPurchased(context)
                        } else {
                            MarketStatus.NotPurchased(context)
                        }
                    }
                }.onFailure { _purchaseStatus.value = MarketStatus.NotPurchased(context) }
            },
            onFailure = { _purchaseStatus.value = MarketStatus.NotPurchased(context) }
        )
    }

    override fun consumeProduct(context: Context, token: String) {
        getOrInitMyket(context).queryInventoryAsync(true) { result, inv ->
            if (result.isSuccess && inv != null) {
                inv.allPurchases?.find { it.token == token }?.let { purchase ->
                    mHelper?.consumeAsync(purchase) { _, consumeResult ->
                        _purchaseStatus.value = if (consumeResult.isSuccess) MarketStatus.Consumed
                        else MarketStatus.Error(consumeResult.message)
                    }
                } ?: run { _purchaseStatus.value = MarketStatus.Error("Purchase not found") }
            } else {
                _purchaseStatus.value = MarketStatus.Error("Failed to query inventory")
            }
        }
    }

    override fun resetStatus() {
        _purchaseStatus.value = MarketStatus.Idle
    }

    override fun dispose() {
        mHelper?.dispose()
        mHelper = null
        job.cancel()
    }

    private suspend fun verifyMarketPurchase(context: Context, token: String, plan: Subscription) {
        _purchaseStatus.value = MarketStatus.Loading
        when (
            val result = validateMyketPaymentUseCase(
                plan.id,
                plan.cafeBazarProductId.orEmpty(),
                token,
                plan.calculateDuration()
            )
        ) {
            is Result.Success -> {
                withContext(Dispatchers.Main) {
                    consumeProduct(context, token)
                }
            }

            is Result.Error -> {
                _purchaseStatus.value = MarketStatus.Error(result.error.message)
            }
        }
        _purchaseStatus.value = MarketStatus.Idle
    }

    private fun Subscription.calculateDuration(): Long {
        val weight = when (periodType) {
            SubscriptionDuration.DAILY -> 24 * 60 * 60 * 1000L
            SubscriptionDuration.MONTHLY -> 30 * 24 * 60 * 60 * 1000L
            SubscriptionDuration.YEARLY -> 365 * 24 * 60 * 60 * 1000L
        }
        return periodCount * weight
    }
}
