package ir.vidzy.app.market

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.MutableLiveData
import ir.cafebazaar.poolakey.Connection
import ir.cafebazaar.poolakey.Payment
import ir.cafebazaar.poolakey.config.PaymentConfiguration
import ir.cafebazaar.poolakey.config.SecurityCheck
import ir.cafebazaar.poolakey.entity.PurchaseInfo
import ir.cafebazaar.poolakey.request.PurchaseRequest
import ir.kidzy.logger.Logger
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.subscription.IBuySubscription
import ir.vidzy.app.subscription.MarketPurchaseState
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import javax.inject.Inject


//bazaar
class BuySubscription @Inject constructor(
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase
) : IBuySubscription {

    private val bazaarRSAKey = ir.vidzy.app.BuildConfig.BAZAAR_RSA_KEY
    private var paymentConnection: Connection? = null
    var payment: Payment? = null

    private val purchaseToken: MutableLiveData<String?> = MutableLiveData()
    private val checkMarketPurchase: MutableLiveData<MarketPurchaseState?> = MutableLiveData()

    private var selectedPlan: SubscriptionModel? = null
    private val errorMassage: MutableLiveData<String?> = MutableLiveData()


    override suspend fun activeSubscriptionPlan(
        selectedPlan: SubscriptionModel,
        voucher: String,
        createRedirectUrl: String,
        sendLikToParent: Boolean,
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?,
    ): Result<SubscriptionRequest> {

        initializeBazaarPayment(context!!)

        // get dynamicPriceToken if voucher is inserted
        var dynamicPriceToken: String? = null
        if (voucher.isNotEmpty()) {
            dynamicPriceToken = subscriptionRepositoryUseCase.getBazaarJWT(
                selectedPlan.id,
                selectedPlan.cafeBazarProductId,
                voucher
            )
        }

        Logger.d("dynamicPriceToken is :  $dynamicPriceToken")

        paymentConnection = payment?.connect {
            connectionSucceed {
                Logger.d("bazaar connection successful")
                val purchaseRequest = dynamicPriceToken?.let {
                    PurchaseRequest(
                        productId = selectedPlan.cafeBazarProductId,
                        payload = "kidzy_vidzy",
                        dynamicPriceToken = it
                    )
                } ?: kotlin.run {
                    PurchaseRequest(
                        productId = selectedPlan.cafeBazarProductId,
                        payload = "kidzy_vidzy"
                    )
                }

                payment?.purchaseProduct(activityResultRegistry!!, purchaseRequest) {
                    purchaseFlowBegan {
                        Logger.d("purchaseFlowBegan")
                    }
                    failedToBeginFlow { throwable ->
                        Logger.d("throwable is : ${throwable.message}")
                        errorMassage.postValue(throwable.message)
                        Result.Error(Error.Unknown)
                    }
                    purchaseSucceed { purchaseEntity ->
                        Logger.d("token : ${purchaseEntity.purchaseToken}")
                        purchaseToken.value = purchaseEntity.purchaseToken
                    }
                    purchaseCanceled {
                        Result.Error(Error.Unknown)
                    }
                    purchaseFailed { throwable ->
                        Result.Error(Error.Unknown)
                    }
                }
            }
            connectionFailed { throwable ->
                Logger.d("token : throwable is : ${throwable.message}")
            }
            disconnected {
                Logger.d("bazaar disconnected ! ")
            }
        }
        return Result.Error(Error.Unknown)
    }

    private fun initializeBazaarPayment(context: Context) {
        val localSecurityCheck = SecurityCheck.Enable(rsaPublicKey = bazaarRSAKey)
        val paymentConfiguration = PaymentConfiguration(localSecurityCheck = localSecurityCheck)
        if (payment == null)
            payment = Payment(context = context, config = paymentConfiguration)
    }


    fun getMarketPurchaseToken(): MutableLiveData<String?> {
        return purchaseToken
    }


    override fun consumeProduct(context: Context, purchaseBazaarToken: String) {
        initializeBazaarPayment(context)

        payment?.consumeProduct(purchaseBazaarToken) {
            consumeSucceed {
                Logger.d("bazaar consume is succeed !")
                checkMarketPurchase.setValue(MarketPurchaseState.CONSUMED)
            }
            consumeFailed { throwable ->
                Logger.d("bazaar consume is failed , message is : ${throwable.message} !")
                checkMarketPurchase.setValue(MarketPurchaseState.FAILED_CONSUMED)
            }
        }
    }

    override suspend fun checkMarketPurchase(context: Context, plans: List<SubscriptionModel>) {
        initializeBazaarPayment(context)
        checkMarketPurchase.setValue(MarketPurchaseState.LOADING)
        paymentConnection = payment?.connect {
            connectionSucceed {
                Logger.d("bazaar connection successful")
                payment?.getPurchasedProducts {
                    querySucceed { purchases ->
                        if (!purchases.isNullOrEmpty()) {
                            val subscription = calculateSelectedPlan(plans, purchases[0])
                            subscription?.let {
                                selectedPlan = subscription
                                purchaseToken.value = purchases[0].purchaseToken
                            } ?: kotlin.run {
                                checkMarketPurchase.setValue(MarketPurchaseState.NOT_LOADING)
                            }
                        } else {
                            checkMarketPurchase.setValue(MarketPurchaseState.NOT_LOADING)
                        }
                    }
                    queryFailed { throwable ->
                        Logger.d(" queryFailed : throwable is : ${throwable.message}")
                        checkMarketPurchase.setValue(MarketPurchaseState.NOT_LOADING)
                    }
                }
            }
            connectionFailed { throwable ->
                Logger.d("token : throwable is : ${throwable.message}")
                checkMarketPurchase.setValue(MarketPurchaseState.NOT_LOADING)
            }
            disconnected {
                Logger.d("bazaar disconnected ! ")
                checkMarketPurchase.setValue(MarketPurchaseState.NOT_LOADING)
            }
        }

    }

    private fun calculateSelectedPlan(
        plans: List<SubscriptionModel>,
        purchase: PurchaseInfo
    ): SubscriptionModel? {
        for (plan in plans)
            if (plan.cafeBazarProductId == purchase.productId)
                return plan

        return null
    }

    override fun getCheckMarketPurchaseState(): MutableLiveData<MarketPurchaseState?> {
        return checkMarketPurchase
    }

    override fun setCheckMarketPurchase(state: MarketPurchaseState) {
        checkMarketPurchase.value = state
    }

    override fun getSelectedPlan(): SubscriptionModel? {
        return selectedPlan
    }

    override fun setMarketModelToNull() {
        selectedPlan = null
    }

    override fun getPurchaseErrorMassage(): MutableLiveData<String?> {
        return errorMassage
    }


}