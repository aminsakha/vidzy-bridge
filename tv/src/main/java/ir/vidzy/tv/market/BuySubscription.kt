package ir.vidzy.tv.market

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.MutableLiveData
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.tv.coreUi.model.SubscriptionModel
import ir.vidzy.tv.coreUi.model.toDomain
import ir.vidzy.tv.subscription.subscriptionStore.IBuySubscription
import ir.vidzy.tv.subscription.subscriptionStore.MarketPurchaseState
import javax.inject.Inject


//tv
class BuySubscription @Inject constructor(
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase
) : IBuySubscription {


    private var selectedPlan: SubscriptionModel? = null

    override suspend fun activeSubscriptionPlan(
        selectedPlan: SubscriptionModel,
        voucher: String,
        redirectUri: String,
        sendLinkToParent: Boolean,
        productId: String?,
        context: Context?,
        activityResultRegistry: ActivityResultRegistry?,
    ): Result<SubscriptionRequest> {
        return subscriptionRepositoryUseCase.activeSubscriptionPlan(
            selectedPlan.toDomain(),
            voucher,
            redirectUri,
            sendLinkToParent
        )
    }

    override fun consumeProduct(context: Context, purchaseBazaarToken: String) {
        // do nothing ...
    }


    fun getMarketPurchaseToken(): MutableLiveData<String?> {
        return MutableLiveData(null)
    }

    override suspend fun checkMarketPurchase(context: Context, plans: List<SubscriptionModel>) {
        //do nothing
    }

    override fun getCheckMarketPurchaseState(): MutableLiveData<MarketPurchaseState?> {
        return MutableLiveData(null)
    }

    override fun setCheckMarketPurchase(state: MarketPurchaseState) {
        // do nothing
    }

    override fun getSelectedPlan(): SubscriptionModel? {
        return null
    }

    override fun setMarketModelToNull() {
        selectedPlan = null
    }

    override fun getPurchaseErrorMassage(): MutableLiveData<String?> {
        return MutableLiveData(null)
    }

    override fun dispose() {}


}