package ir.vidzy.app.market

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import ir.vidzy.app.feature.subscriptions.common.IBuySubscription
import ir.vidzy.app.feature.subscriptions.common.MarketStatus
import ir.vidzy.app.feature.subscriptions.common.model.MarketOptions
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.usecase.subscription.ActiveSubscriptionPlanUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class BuySubscription @Inject constructor(
    private val activeSubscriptionPlanUseCase: ActiveSubscriptionPlanUseCase
) : IBuySubscription {

    private val _purchaseStatus = MutableStateFlow<MarketStatus>(MarketStatus.Idle)
    override val purchaseStatus = _purchaseStatus.asStateFlow()

    override suspend fun launchPurchaseFlow(
        context: Context,
        registry: ActivityResultRegistry,
        plan: Subscription,
        voucher: String,
        options: MarketOptions
    ) {
        _purchaseStatus.value = MarketStatus.Loading

        val result = activeSubscriptionPlanUseCase(
            selectedPlan = plan,
            voucher = voucher,
            redirectUri = options.redirectUrl.orEmpty(),
            sendLinkToParent = options.sendLinkToParent
        )

        _purchaseStatus.value = when (result) {
            is Result.Success -> {
                MarketStatus.Success(
                    context = context,
                    purchaseToken = result.data.paymentURL.orEmpty(),
                    plan = plan
                )
            }
            is Result.Error -> MarketStatus.Error(result.error.message)
        }
    }

    override suspend fun checkExistingPurchases(context: Context, plans: List<Subscription>) {
        _purchaseStatus.value = MarketStatus.NotPurchased(context)
    }

    override fun consumeProduct(context: Context, token: String) {
        _purchaseStatus.value = MarketStatus.Consumed
    }

    override fun resetStatus() {
        _purchaseStatus.value = MarketStatus.Idle
    }

    override fun dispose() = Unit
}
