package ir.vidzy.app.market

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.MutableLiveData
import ir.cafebazaar.poolakey.Connection
import ir.cafebazaar.poolakey.Payment
import ir.cafebazaar.poolakey.config.PaymentConfiguration
import ir.cafebazaar.poolakey.config.SecurityCheck
import ir.cafebazaar.poolakey.request.PurchaseRequest
import ir.kidzy.logger.Logger
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.subscription.IBuySubscription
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
    private val marketConsumptionCompleted: MutableLiveData<Boolean?> = MutableLiveData()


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
        payment = Payment(context = context, config = paymentConfiguration)
    }


    fun getMarketPurchaseToken(): MutableLiveData<String?> {
        return purchaseToken
    }

    override fun getMarketConsumptionCompleted(): MutableLiveData<Boolean?> {
        return marketConsumptionCompleted
    }


    override fun consumeProduct(context: Context, purchaseBazaarToken: String) {
        if (payment == null)
            initializeBazaarPayment(context)

        payment?.consumeProduct(purchaseBazaarToken) {
            consumeSucceed {
                Logger.d("bazaar consume is succeed !")
                marketConsumptionCompleted.setValue(true)
            }
            consumeFailed { throwable ->
                Logger.d("bazaar consume is failed , message is : ${throwable.message} !")
                marketConsumptionCompleted.setValue(false)
            }
        }
    }


}