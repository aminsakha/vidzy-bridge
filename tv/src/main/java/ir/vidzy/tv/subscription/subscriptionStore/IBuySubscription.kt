package ir.vidzy.tv.subscription.subscriptionStore

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.MutableLiveData
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.tv.common.model.SubscriptionModel

interface IBuySubscription {

    suspend fun activeSubscriptionPlan(
        selectedPlan: SubscriptionModel,
        voucher: String,
        createRedirectUrl: String,
        sendLikToParent: Boolean,
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?,
    ): Result<SubscriptionRequest>

    fun consumeProduct(context: Context, purchaseBazaarToken: String)

    suspend fun checkMarketPurchase(context: Context, plans: List<SubscriptionModel>)

    fun getCheckMarketPurchaseState(): MutableLiveData<MarketPurchaseState?>

    fun setCheckMarketPurchase(state: MarketPurchaseState)

    fun getSelectedPlan(): SubscriptionModel?

    fun setMarketModelToNull()

    fun getPurchaseErrorMassage(): MutableLiveData<String?>

    fun dispose()
}
