package ir.vidzy.app.market

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import ir.cafebazaar.poolakey.Connection
import ir.cafebazaar.poolakey.Payment
import ir.cafebazaar.poolakey.config.PaymentConfiguration
import ir.cafebazaar.poolakey.config.SecurityCheck
import ir.cafebazaar.poolakey.request.PurchaseRequest
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.feature.subscriptions.common.IBuySubscription
import ir.vidzy.app.feature.subscriptions.common.model.MarketOptions
import ir.vidzy.app.feature.subscriptions.common.MarketStatus
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionDuration
import ir.vidzy.domain.usecase.subscription.GetBazaarJWTUseCase
import ir.vidzy.domain.usecase.subscription.ValidateBazaarPaymentUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BuySubscription @Inject constructor(
    private val getBazaarJWTUseCase: GetBazaarJWTUseCase,
    private val validateBazaarPaymentUseCase: ValidateBazaarPaymentUseCase
) : IBuySubscription {

    private val bazaarRSAKey = BuildConfig.BAZAAR_RSA_KEY
    private var payment: Payment? = null
    private var paymentConnection: Connection? = null
    private var job: Job = Job()

    private val _purchaseStatus = MutableStateFlow<MarketStatus>(MarketStatus.Idle)
    override val purchaseStatus = _purchaseStatus.asStateFlow()

    private fun getOrInitPayment(context: Context) = payment ?: Payment(
        context = context,
        config = PaymentConfiguration(SecurityCheck.Enable(bazaarRSAKey))
    ).also { payment = it }

    override suspend fun launchPurchaseFlow(
        context: Context,
        registry: ActivityResultRegistry,
        plan: Subscription,
        voucher: String,
        options: MarketOptions
    ) {

        _purchaseStatus.value = MarketStatus.Loading
        val paymentApi = getOrInitPayment(context)

        val dynamicPriceToken = voucher.takeIf { it.isNotEmpty() }?.let {
            getBazaarJWTUseCase(plan.id, plan.cafeBazarProductId ?: "", it)?.getOrNull(0)
        }

        paymentConnection = paymentApi.connect {
            connectionSucceed {
                val purchaseRequest = dynamicPriceToken?.let {
                    PurchaseRequest(
                        productId = plan.cafeBazarProductId ?: "",
                        payload = "kidzy_vidzy",
                        dynamicPriceToken = dynamicPriceToken.toString()
                    )
                } ?: PurchaseRequest(
                    productId = plan.cafeBazarProductId ?: "",
                    payload = "kidzy_vidzy",
                )


                paymentApi.purchaseProduct(registry, purchaseRequest) {
                    purchaseSucceed {
                        job = CoroutineScope(Dispatchers.IO).launch {
                            verifyMarketPurchase(context, it.purchaseToken, plan)
                        }
                    }
                    failedToBeginFlow { _purchaseStatus.value = MarketStatus.Error(it.message) }
                    purchaseFailed { _purchaseStatus.value = MarketStatus.Error(it.message) }
                    purchaseCanceled { _purchaseStatus.value = MarketStatus.Idle }
                }
            }
            connectionFailed { _purchaseStatus.value = MarketStatus.Error(it.message) }
        }
    }

    override suspend fun checkExistingPurchases(context: Context, plans: List<Subscription>) {
        val paymentApi = getOrInitPayment(context)
        paymentConnection = paymentApi.connect {
            connectionSucceed {
                paymentApi.getPurchasedProducts {
                    querySucceed { purchases ->
                        purchases.firstOrNull { purchase ->
                            plans.any { it.cafeBazarProductId == purchase.productId }
                        }?.let { matchedPurchase ->
                            plans.find { it.cafeBazarProductId == matchedPurchase.productId }
                                ?.let { plan ->
                                    job = CoroutineScope(Dispatchers.IO).launch {
                                        verifyMarketPurchase(
                                            context,
                                            matchedPurchase.purchaseToken,
                                            plan
                                        )
                                    }
                                }
                        } ?: run { _purchaseStatus.value = MarketStatus.NotPurchased(context) }
                    }
                    queryFailed { _purchaseStatus.value = MarketStatus.NotPurchased(context) }
                }
            }
            connectionFailed { _purchaseStatus.value = MarketStatus.NotPurchased(context) }
        }
    }

    override fun consumeProduct(context: Context, token: String) {
        getOrInitPayment(context).consumeProduct(token) {
            consumeSucceed { _purchaseStatus.value = MarketStatus.Consumed }
            consumeFailed { _purchaseStatus.value = MarketStatus.Error(it.message) }
        }
    }

    override fun resetStatus() {
        _purchaseStatus.value = MarketStatus.Idle
    }

    override fun dispose() {
        paymentConnection?.disconnect()
        payment = null
        job.cancel()
    }

    private suspend fun verifyMarketPurchase(context: Context, token: String, plan: Subscription) {
        _purchaseStatus.value = MarketStatus.Loading
        when (
            val result = validateBazaarPaymentUseCase(
                plan.id,
                plan.cafeBazarProductId.orEmpty(),
                token,
                plan.calculateDuration(),
                plan.voucher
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
