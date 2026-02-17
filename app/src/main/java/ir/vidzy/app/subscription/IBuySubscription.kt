package ir.vidzy.app.subscription

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.MutableLiveData
import ir.vidzy.app.model.SubscriptionUiModel
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SubscriptionRequest

interface IBuySubscription {

    suspend fun activeSubscriptionPlan(
        selectedPlan: SubscriptionUiModel,
        voucher: String,
        createRedirectUrl: String,
        sendLikToParent: Boolean,
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?,
    ): Result<SubscriptionRequest>

    fun consumeProduct(context: Context, purchaseBazaarToken: String)

    suspend fun checkMarketPurchase(context: Context, plans: List<SubscriptionUiModel>)

    fun getCheckMarketPurchaseState(): MutableLiveData<MarketPurchaseState?>

    fun setCheckMarketPurchase(state: MarketPurchaseState)

    fun getSelectedPlan(): SubscriptionUiModel?

    fun setMarketModelToNull()

    fun getPurchaseErrorMassage(): MutableLiveData<String?>

    fun dispose()

}