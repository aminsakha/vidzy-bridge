package ir.vidzy.app.market

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.MutableLiveData
import ir.kidzy.logger.Logger
import ir.myket.billingclient.IabHelper
import ir.myket.billingclient.util.Purchase
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.subscription.IBuySubscription
import ir.vidzy.app.subscription.MarketPurchaseState
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import javax.inject.Inject


//myket
class BuySubscription @Inject constructor(
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase
) : IBuySubscription {


    private val purchaseToken: MutableLiveData<String?> = MutableLiveData()
    private val checkMarketPurchase: MutableLiveData<MarketPurchaseState?> = MutableLiveData()

    private var selectedPlan: SubscriptionModel? = null
    private val errorMassage: MutableLiveData<String?> = MutableLiveData()

    private var mHelper: IabHelper? = null

    private var iabHelperIsStarted: Boolean = false


    override suspend fun activeSubscriptionPlan(
        selectedPlan: SubscriptionModel,
        voucher: String,
        createRedirectUrl: String,
        sendLikToParent: Boolean,
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?
    ): Result<SubscriptionRequest> {

        if (iabHelperIsStarted) {
            if (mHelper == null)
                Result.Error(Error.Unknown)
            try {
                mHelper?.launchPurchaseFlow(
                    context as Activity,
                    selectedPlan.myketProductId
                ) { purchaseResult, purchase ->
                    if (purchaseResult.isSuccess) {
                        Log.d(
                            "myketinitialization",
                            "purchase : ${purchase.originalJson.toString()}"
                        )
                        purchaseToken.postValue(purchase.token)
                    } else {
                        Log.d(
                            "myketinitialization",
                            "launchPurchaseFlow failed : message : ${purchaseResult.message}: "
                        )
                        errorMassage.postValue(purchaseResult.message)
                    }
                }
            } catch (e: Exception) {
                Log.d(
                    "myketinitialization",
                    " successful failed , message is :  ${e.message}  "
                )
            }
        } else {
            Logger.d(" activeSubscriptionPlan  :   iabHelperIsStarted is false ")
        }
        return Result.Error(Error.Unknown)

    }

    private fun initializeMyket(context: Context?) {
        if (mHelper == null) {
            mHelper = IabHelper(context, BuildConfig.IAB_PUBLIC_KEY)
            if (BuildConfig.DEBUG)
                mHelper!!.enableDebugLogging(true);
        }
    }

    fun getMarketPurchaseToken(): MutableLiveData<String?> {
        return purchaseToken
    }

    override fun consumeProduct(context: Context, purchaseBazaarToken: String) {

        if (iabHelperIsStarted) {
            mHelper?.queryInventoryAsync(
                true
            ) { result, inv ->
                if (result.isSuccess) {
                    val purchase =
                        inv.allPurchases?.find { item -> item.token == purchaseBazaarToken }
                    purchase?.let {
                        mHelper?.consumeAsync(it) { purchase, iabResult ->
                            if (iabResult.isSuccess)
                                checkMarketPurchase.postValue(MarketPurchaseState.CONSUMED)
                            else
                                checkMarketPurchase.postValue(MarketPurchaseState.FAILED_CONSUMED)
                        }
                    } ?: kotlin.run {
                        Logger.d(" purchase is not found !   ")
                        checkMarketPurchase.postValue(MarketPurchaseState.FAILED_CONSUMED)
                    }
                } else {
                    Logger.d(" queryInventoryAsync  ")
                    checkMarketPurchase.postValue(MarketPurchaseState.FAILED_CONSUMED)
                }
            }
        } else {
            Logger.d(" consumeProduct  :   iabHelperIsStarted is false ")
        }
    }

    override suspend fun checkMarketPurchase(context: Context, plans: List<SubscriptionModel>) {
        checkMarketPurchase.value = MarketPurchaseState.LOADING
        initializeMyket(context)
        if (!iabHelperIsStarted) {
            mHelper!!.startSetup { iabResult ->
                if (iabResult.isSuccess) {
                    iabHelperIsStarted = true
                    mHelper?.queryInventoryAsync { result, inv ->
                        if (!inv?.allPurchases.isNullOrEmpty()) {
                            val subscription = calculateSelectedPlan(plans, inv.allPurchases[0])
                            subscription?.let {
                                selectedPlan = subscription
                                purchaseToken.value = inv.allPurchases[0].token
                            } ?: kotlin.run {
                                checkMarketPurchase.setValue(MarketPurchaseState.NOT_LOADING)
                            }
                        } else {
                            checkMarketPurchase.setValue(MarketPurchaseState.NOT_LOADING)
                        }
                    }
                } else {
                    errorMassage.postValue(iabResult.response.toString())
                    //                checkMarketPurchase.setValue(MarketPurchaseState.NOT_LOADING)
                    iabHelperIsStarted = false
                }
            }
        } else {
            mHelper?.queryInventoryAsync { result, inv ->
                if (!inv.allPurchases.isNullOrEmpty()) {
                    val subscription = calculateSelectedPlan(plans, inv.allPurchases[0])
                    subscription?.let {
                        selectedPlan = subscription
                        purchaseToken.value = inv.allPurchases[0].token
                    } ?: kotlin.run {
                        checkMarketPurchase.setValue(MarketPurchaseState.NOT_LOADING)
                    }
                } else {
                    checkMarketPurchase.setValue(MarketPurchaseState.NOT_LOADING)
                }
            }
        }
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

    private fun calculateSelectedPlan(
        plans: List<SubscriptionModel>,
        purchase: Purchase
    ): SubscriptionModel? {
        for (plan in plans)
            if (plan.cafeBazarProductId == purchase.sku)
                return plan

        return null
    }
}